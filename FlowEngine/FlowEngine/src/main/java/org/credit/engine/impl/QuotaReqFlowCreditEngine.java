package org.credit.engine.impl;

import org.credit.engine.AbstractCreditEngine;
import org.credit.flow.QuotaReqFlow;
import org.credit.helper.ParamKeysInitHelper;
import org.credit.service.impl.QuotaReqFlowServiceImpl;

public class QuotaReqFlowCreditEngine extends AbstractCreditEngine<QuotaReqFlowServiceImpl,QuotaReqFlow> {
    public QuotaReqFlowCreditEngine() {
        this.paramKeysInitHelper =
                new ParamKeysInitHelper();
        this.flowService = new QuotaReqFlowServiceImpl();
    }
}
