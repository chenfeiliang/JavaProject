package org.credit.plugin.impl;

import org.credit.dto.report.ModelReport;
import org.credit.fecther.Fetcher;
import org.credit.fecther.FetcherChain;
import org.credit.fecther.impl.ModelFetcher;
import org.credit.flow.QuotaReqFlow;
import org.credit.interceptor.ModelInterceptor;
import org.credit.plugin.AbstractPlugin;

public  class ModelPlugin extends AbstractPlugin<QuotaReqFlow, ModelReport> {
    @Override
    public Fetcher getFetcher() {
        return new FetcherChain<QuotaReqFlow, ModelReport>().add(new ModelFetcher());
    }

    public ModelPlugin() {
        this.addInterceptor(new ModelInterceptor());
    }

    @Override
    public String getName() {
        return "model";
    }
}
