package app.twistcubee.tree;

import java.io.File;
import java.util.HashMap;
import java.util.List;

import app.twistcubee.MainActivity;

/** Persists one size's move tree off the UI thread; coalesces queued writes. */
final class SaveTask implements Runnable {
    private static final Object LOCK = new Object();
    private static final HashMap PENDING = new HashMap();

    private final MainActivity act;
    private final int size;
    private final List list;

    SaveTask(MainActivity act, int size, List list) {
        this.act = act;
        this.size = size;
        this.list = list;
    }

    static void schedule(MainActivity act, int size, List list) {
        synchronized (LOCK) {
            PENDING.put(Integer.valueOf(size), list);
        }
        act.l.execute(new SaveTask(act, size, list));
    }

    @Override
    public void run() {
        try {
            synchronized (LOCK) {
                if (PENDING.get(Integer.valueOf(size)) != list) {
                    return; // a newer snapshot is queued and will be written
                }
                PENDING.remove(Integer.valueOf(size));
            }
            b.e saves = act.e;
            if (saves == null) {
                return;
            }
            Object dir = saves.a;
            if (dir instanceof File) {
                TreeIO.writeTree((File) dir, size, list);
            }
        } catch (Throwable ignored) {
        }
    }
}
