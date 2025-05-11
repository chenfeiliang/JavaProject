package org.credit.helper;

import org.credit.flow.Flow;
import org.credit.flow.ModelParamCacheable;

public class ParamKeysInitHelper {
    public <E extends ModelParamCacheable & Flow> void setParamKeysCache(E flow){
        System.out.println("初始化要解析哪些变量");
    }
}
