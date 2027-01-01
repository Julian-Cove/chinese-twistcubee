package app.twistcubee.tree;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import app.twistcubee.MainActivity;

/** In-memory current move tree + persistence in tree_<size>.sav. */
final class TreeStore {
    static int size = -1;
    static List nodes = new ArrayList();

    private TreeStore() {
    }

    static File dir(MainActivity act) {
        try {
            if (act.e != null && act.e.a instanceof File) {
                return (File) act.e.a;
            }
        } catch (Throwable t) {
        }
        return null;
    }

    static List ensure(MainActivity act, int sz) {
        if (sz != size || nodes == null) {
            size = sz;
            List loaded = TreeIO.readTree(dir(act), sz);
            nodes = loaded == null ? new ArrayList() : loaded;
        }
        return nodes;
    }

    static void reset(MainActivity act, int sz) {
        size = sz;
        nodes = new ArrayList();
        SaveTask.schedule(act, sz, nodes);
    }

    static void replace(MainActivity act, int sz, List list) {
        size = sz;
        nodes = list == null ? new ArrayList() : list;
        SaveTask.schedule(act, sz, nodes);
    }
}
