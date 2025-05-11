package org.credit.flow;

import java.util.Date;

public class QuotaReqFlow implements Flow{
    private String busiSno;
    private String route;
    private String step;
    private String transStatus;
    private String transType;
    private Date transTime;

    @Override
    public String getBusiSno() {
        return busiSno;
    }

    public void setBusiSno(String busiSno) {
        this.busiSno = busiSno;
    }

    public void setRoute(String route) {
        this.route = route;
    }

    @Override
    public String getRoute() {
        return route;
    }

    @Override
    public String getStep() {
        return step;
    }

    @Override
    public void setStep(String step) {
        this.step = step;
    }

    @Override
    public String getTransStatus() {
        return transStatus;
    }

    @Override
    public void setTransStatus(String transStatus) {
        this.transStatus = transStatus;
    }

    @Override
    public String getTransType() {
        return transType;
    }

    @Override
    public void setTransType(String transType) {
        this.transType = transType;
    }

    @Override
    public Date getTransTime() {
        return transTime;
    }

    @Override
    public void setTransTime(Date transTime) {
        this.transTime = transTime;
    }
}
