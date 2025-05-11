package org.credit.service.impl;

import org.credit.flow.QuotaReqFlow;
import org.credit.service.FlowService;

public class QuotaReqFlowServiceImpl implements FlowService<QuotaReqFlow> {
    @Override
    public void saveOrUpdateFlow(QuotaReqFlow flow) {
        System.out.println("保存流水:"+flow.getBusiSno());
    }
}
