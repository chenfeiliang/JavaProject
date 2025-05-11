package org.credit.engine;

import org.credit.flow.Flow;

public interface CreditEngine <F extends Flow>{
    void doFlow(F flow);
}
