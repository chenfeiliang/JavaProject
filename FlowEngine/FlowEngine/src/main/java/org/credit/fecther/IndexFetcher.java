package org.credit.fecther;

import org.credit.flow.Flow;

import java.util.LinkedList;
import java.util.List;
import java.util.Objects;

public class IndexFetcher<F extends Flow,D> implements Fetcher<F,D> {
    private int index;
    Fetcher<F,D> fetcher;

    public IndexFetcher(int index, Fetcher<F, D> fetcher) {
        this.index = index;
        this.fetcher = fetcher;
    }

    public int getIndex() {
        return index;
    }

    @Override
    public D fetch(F flow) {
        return fetcher.fetch(flow);
    }
}
