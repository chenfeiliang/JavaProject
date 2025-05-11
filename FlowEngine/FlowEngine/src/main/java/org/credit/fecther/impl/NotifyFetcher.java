package org.credit.fecther.impl;

import org.credit.dto.report.NotifyReport;
import org.credit.fecther.Fetcher;
import org.credit.flow.Flow;
import org.credit.flow.QuotaReqFlow;

public class NotifyFetcher implements Fetcher<QuotaReqFlow, NotifyReport> {

    @Override
    public NotifyReport fetch(QuotaReqFlow flow) {
        return new NotifyReport("下发的额度报文");
    }
}
