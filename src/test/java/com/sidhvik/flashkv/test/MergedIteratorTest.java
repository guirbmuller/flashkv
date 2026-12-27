package com.sidhvik.flashkv.test;

import com.sidhvik.flashkv.compaction.MergedIterator;
import com.sidhvik.flashkv.compaction.MergedIterator.Source;
import com.sidhvik.flashkv.core.Entry;

import java.io.Closeable;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import static com.sidhvik.flashkv.test.Asserts.*;

public final class MergedIteratorTest {

    private static final class Rows implements Iterator<Entry>, Closeable {
        private final Iterator<Entry> entries;
        private int closes;

        Rows(Entry... entries) {
            this.entries = List.of(entries).iterator();
        }

        public boolean hasNext() { return entries.hasNext(); }
        public Entry next() { return entries.next(); }
        public void close() { closes++; }
    }

    private static List<Entry> merge(boolean drop, Source... sources) throws IOException {
        List<Entry> rows = new ArrayList<>();
        try (MergedIterator it = new MergedIterator(List.of(sources), drop)) {
            it.forEachRemaining(rows::add);
        }
        for (Source source : sources) {
            assertEquals(1, ((Rows) source.iterator()).closes, "close every source once");
        }
        return rows;
    }

    public static void run() throws IOException {
        assertEquals(List.of(), merge(false), "no sources");
        Entry a = new Entry("a", new byte[]{0});
        Entry b = new Entry("b", new byte[]{3});
        Entry c = new Entry("c", new byte[]{4});
        for (int first = 0; first < 3; first++) {
            for (int second = 0; second < 3; second++) {
                if (second == first) continue;
                Source[] sources = {
                        new Source(new Rows(a, new Entry("b", new byte[]{1})), 1),
                        new Source(new Rows(new Entry("b", null), c), 2),
                        new Source(new Rows(b), 3)
                };
                assertEquals(List.of(a, b, c), merge(false, sources[first], new Source(new Rows(), 0),
                        sources[second], sources[3 - first - second]), "highest recency wins");
            }
        }
        Entry deleted = new Entry("b", null);
        for (boolean drop : new boolean[]{true, false}) {
            assertEquals(drop ? List.of(a, c) : List.of(a, deleted, c),
                    merge(drop, new Source(new Rows(a, b, c), 10), new Source(new Rows(deleted), 20)),
                    "a tombstone always shadows the old value");
        }
    }

    private MergedIteratorTest() {
    }
}
