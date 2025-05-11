package org.credit.interceptor;

import org.credit.flow.Flow;

public interface PluginInterceptor <F extends Flow,D>{

    default void beforeFetch(F flow,D data){}

    default void afterFetch(F flow,D data){}
}
