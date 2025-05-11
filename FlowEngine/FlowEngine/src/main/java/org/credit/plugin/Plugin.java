package org.credit.plugin;

import org.credit.flow.Flow;

public interface Plugin <F extends Flow>{

    boolean support(Flow flow);

    void run(F flow);

    String getName();
}
