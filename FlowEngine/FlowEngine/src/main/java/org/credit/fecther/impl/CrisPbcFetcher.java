package org.credit.fecther.impl;

import org.credit.dto.report.CrisPbcReport;
import org.credit.fecther.Fetcher;
import org.credit.flow.Flow;
import org.credit.flow.QuotaReqFlow;

public class CrisPbcFetcher implements Fetcher<QuotaReqFlow, CrisPbcReport> {

    @Override
    public CrisPbcReport fetch(QuotaReqFlow flow) {
        return new CrisPbcReport("人行报告");
    }
}
