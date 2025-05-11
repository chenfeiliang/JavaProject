package org.credit.interceptor;

import org.credit.flow.Flow;

public class NotifyInterceptor implements PluginInterceptor<Flow,Object>{

    @Override
    public void afterFetch(Flow flow, Object data) {
        System.out.printf("下发额度结果\n",flow.getStep());
    }
}
