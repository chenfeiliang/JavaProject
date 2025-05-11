package org.credit.interceptor;

import org.credit.dto.report.CrisPbcReport;
import org.credit.flow.Flow;

public class CrisPbcInterceptor implements PluginInterceptor<Flow, CrisPbcReport>{

    @Override
    public void afterFetch(Flow flow, CrisPbcReport data) {
        System.out.printf("解析人行报告,并保存,报告内容为%s\n",
                data.toString());
    }
}
