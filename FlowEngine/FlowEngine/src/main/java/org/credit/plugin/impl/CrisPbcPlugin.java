package org.credit.plugin.impl;

import org.credit.dto.report.CrisPbcReport;
import org.credit.fecther.Fetcher;
import org.credit.fecther.FetcherChain;
import org.credit.fecther.impl.CrisPbcFetcher;
import org.credit.flow.QuotaReqFlow;
import org.credit.interceptor.CrisPbcInterceptor;
import org.credit.plugin.AbstractPlugin;

public  class CrisPbcPlugin extends AbstractPlugin<QuotaReqFlow, CrisPbcReport> {
    @Override
    public Fetcher getFetcher() {
        return new FetcherChain<QuotaReqFlow,CrisPbcReport>().add(new CrisPbcFetcher());
    }

    public CrisPbcPlugin() {
        this.addInterceptor(new CrisPbcInterceptor());
    }

    @Override
    public String getName() {
        return "crisPbc";
    }
}
