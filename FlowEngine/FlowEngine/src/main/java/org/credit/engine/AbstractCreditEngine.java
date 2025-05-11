package org.credit.engine;

import org.apache.commons.lang3.StringUtils;
import org.credit.excetion.FlowAsyncInterrupterException;
import org.credit.excetion.FlowInterrupterException;
import org.credit.flow.Flow;
import org.credit.flow.ModelParamCacheable;
import org.credit.plugin.impl.NotifyPlugin;
import org.credit.service.FlowService;
import org.credit.helper.ParamKeysInitHelper;
import org.credit.lock.MethodLock;
import org.credit.plugin.Plugin;
import org.credit.plugin.impl.CrisPbcPlugin;
import org.credit.plugin.impl.ModelPlugin;
import org.credit.runner.ContextRunner;

import java.util.*;

public abstract class AbstractCreditEngine <S extends FlowService<F>,F extends Flow> implements CreditEngine<F>{

    public static final String END_STEP = "07";

    private static List<Plugin> plugins = new ArrayList<>();

    static {
        plugins.add(new CrisPbcPlugin());
        plugins.add(new ModelPlugin());
        plugins.add(new NotifyPlugin());
    }

    protected ParamKeysInitHelper paramKeysInitHelper;

    protected S flowService ;

    @MethodLock(key = "#flow.busiSno")
    @Override
    public void doFlow(F flow) {
        Runnable runnable = new Runnable() {
            @Override
            public void run() {
                Runnable finalRunner = null;
                if(flow instanceof ModelParamCacheable){
                    paramKeysInitHelper.setParamKeysCache((ModelParamCacheable & Flow)flow);
                }
                String curStep = getStep(flow);
                try {
                    check(flow);
                    while(StringUtils.isNotEmpty(curStep)&&
                            (!StringUtils.equals(curStep,END_STEP))){
                        Plugin plugin = getPlugin(curStep);
                        plugin.run(flow);
                        curStep =
                                flowService.updateStepToNext(flow);
                    }
                }catch (FlowAsyncInterrupterException e){
                    finalRunner = e.getRunnable();
                    System.out.println("异步请求并中断等待");
                }catch (Exception ex){
                    ex.printStackTrace();
                }finally {
                    flowService.saveOrUpdateFlow(flow);
                    if(Objects.nonNull(finalRunner)){
                        finalRunner.run();
                    }
                }

            }
        };
        runByContext(runnable,flow);
    }

    private void check(F flow){
        List<String> routes =
                Arrays.asList(flow.getRoute().split(","));
        if(routes.size()!=new HashSet<>(routes).size()){
            //重复路由
            throw new FlowInterrupterException("重复路由");
        }
    }

    private Plugin getPlugin(String pluginName){
        for(Plugin plugin :plugins){
            if(StringUtils.equals(plugin.getName(),
                    pluginName)){
                return plugin;
            }
        }
        throw new FlowInterrupterException("未知step");
    }

    private void runByContext(Runnable runnable,Flow flow){
        new ContextRunner(runnable,flow.getBusiSno()).run();
    }

    private String getStep(Flow flow){
        String curStep = flow.getStep();
        if(StringUtils.isEmpty(curStep)){
            List<String> routes =
                    Arrays.asList(flow.getRoute().split(","));
            if(!routes.isEmpty()){
                curStep = routes.get(0);
                flow.setTransTime(new Date());
                flow.setStep(curStep);
            }
        }
        return curStep;
    }
}
