package org.credit.fecther.impl;

import org.credit.dto.report.CrisPbcReport;
import org.credit.dto.report.ModelReport;
import org.credit.fecther.Fetcher;
import org.credit.flow.Flow;
import org.credit.flow.QuotaReqFlow;

public class ModelFetcher implements Fetcher<QuotaReqFlow
        , ModelReport> {

    @Override
    public ModelReport fetch(QuotaReqFlow flow) {
        return new ModelReport("模型入参");
    }
}
