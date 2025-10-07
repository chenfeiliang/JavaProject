package org.credit;


import org.credit.engine.impl.QuotaReqFlowCreditEngine;
import org.credit.flow.QuotaReqFlow;
import org.credit.plugin.impl.CrisPbcPlugin;

import java.util.UUID;

public class Main {
    public static void main(String[] args) {
        QuotaReqFlowCreditEngine quotaReqFlowCreditEngine = new QuotaReqFlowCreditEngine();
        QuotaReqFlow quotaReqFlow = new QuotaReqFlow();
        quotaReqFlow.setBusiSno(UUID.randomUUID().toString());
        quotaReqFlow.setStep("");
        quotaReqFlow.setRoute("crisPbc,model,notify");
        quotaReqFlowCreditEngine.doFlow(quotaReqFlow);
    }
}