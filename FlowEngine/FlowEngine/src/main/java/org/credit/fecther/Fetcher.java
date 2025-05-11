package org.credit.fecther;

import org.credit.flow.Flow;

public interface Fetcher <F extends Flow,D>{
     D fetch(F flow);
}
