package org.credit.plugin.impl;

import org.credit.dto.report.NotifyReport;
import org.credit.fecther.Fetcher;
import org.credit.fecther.FetcherChain;
import org.credit.fecther.impl.NotifyFetcher;
import org.credit.flow.QuotaReqFlow;
import org.credit.interceptor.NotifyInterceptor;
import org.credit.plugin.AbstractPlugin;

public  class NotifyPlugin extends AbstractPlugin<QuotaReqFlow, NotifyReport> {

    @Override
    public Fetcher getFetcher() {
        return new FetcherChain<QuotaReqFlow, NotifyReport>().add(new NotifyFetcher());
    }

    public NotifyPlugin() {
        addInterceptor(new NotifyInterceptor());
    }

    @Override
    public String getName() {
        return "notify";
    }
}
