package app.twistcubee.tree;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.FileInputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

import b.a;

/**
 * Checkpoint file codec v3 (tree aware).
 *
 * v2 layout (legacy, still readable):
 *   magic int, version int, count int, record*
 *   record: size int, byteCount int, cube bytes, mode int, flag boolean,
 *           timer long, cursor int, scramble int[], moves int[], redo int[],
 *           fromCheckpoint boolean, savedAt long
 * v3 adds after savedAt: nodeId int, parentId int.
 */
public final class TreeIO {
    public static final int MAGIC_CHECKPOINTS = 0x43334350; // 1127433040
    public static final int VERSION_TREE = 3;
    public static final int MAGIC_SAVED = 0x54524545; // "TREE"
    public static final int MAX_RECORDS = 1000000;
    public static final int MAX_INTS = 1000000;

    private TreeIO() {
    }

    public static List readCheckpoints(DataInputStream in, int size) throws IOException {
        int magic = in.readInt();
        if (magic != MAGIC_CHECKPOINTS) {
            return null;
        }
        int version = in.readInt();
        if (version != 2 && version != 3) {
            return null;
        }
        int count = in.readInt();
        if (count < 0 || count > MAX_RECORDS) {
            throw new IllegalArgumentException("Failed requirement.");
        }
        ArrayList list = new ArrayList(count);
        for (int i = 0; i < count; i++) {
            a rec = readRecord(in, size, version);
            if (rec == null) {
                return null;
            }
            list.add(rec);
        }
        if (version == 2) {
            for (int i = 0; i < list.size(); i++) {
                a rec = (a) list.get(i);
                rec.l = i + 1;
                rec.m = 0;
            }
        } else {
            normalizeIds(list);
        }
        return list;
    }

    private static void normalizeIds(List list) {
        HashSet used = new HashSet();
        HashSet seen = new HashSet();
        for (int i = 0; i < list.size(); i++) {
            a rec = (a) list.get(i);
            if (rec.l > 0) {
                used.add(Integer.valueOf(rec.l));
            }
        }
        int next = 1;
        for (int i = 0; i < list.size(); i++) {
            a rec = (a) list.get(i);
            if (rec.l <= 0 || seen.contains(Integer.valueOf(rec.l))) {
                while (used.contains(Integer.valueOf(next)) || seen.contains(Integer.valueOf(next))) {
                    next++;
                }
                rec.l = next;
                used.add(Integer.valueOf(next));
            }
            seen.add(Integer.valueOf(rec.l));
            if (rec.m < 0) {
                rec.m = 0;
            }
        }
    }

    private static a readRecord(DataInputStream in, int size, int version) throws IOException {
        int s = in.readInt();
        int n = in.readInt();
        if (s != size || n != size * 6 * size) {
            return null;
        }
        byte[] cube = new byte[n];
        in.readFully(cube);
        for (int i = 0; i < n; i++) {
            byte v = cube[i];
            if (v < 0 || v > 5) {
                return null;
            }
        }
        int f = in.readInt();
        boolean g = in.readBoolean();
        long h = in.readLong();
        int idx = in.readInt();
        int[] c = readInts(in);
        int[] d = readInts(in);
        int[] e = readInts(in);
        boolean j = false;
        long k = 0L;
        if (version >= 2) {
            j = in.readBoolean();
            k = in.readLong();
        }
        a rec = new a(s, cube, c, d, e, f, g, h, idx, j, k);
        if (version >= 3) {
            rec.l = in.readInt();
            rec.m = in.readInt();
        }
        return rec;
    }

    private static int[] readInts(DataInputStream in) throws IOException {
        int n = in.readInt();
        if (n < 0 || n > MAX_INTS) {
            throw new IllegalArgumentException("Failed requirement.");
        }
        int[] arr = new int[n];
        for (int i = 0; i < n; i++) {
            arr[i] = in.readInt();
        }
        return arr;
    }

    public static void writeCheckpoints(File dir, int size, List list) {
        if (dir == null) {
            return;
        }
        File file = new File(dir, "checkpoints_" + size + ".sav");
        if (list == null || list.isEmpty()) {
            file.delete();
            return;
        }
        writeListTo(file, list);
    }

    /** Current game's move tree: tree_<size>.sav */
    public static List readTree(File dir, int size) {
        ArrayList empty = new ArrayList();
        if (dir == null) {
            return empty;
        }
        File f = new File(dir, "tree_" + size + ".sav");
        if (!f.isFile()) {
            return empty;
        }
        try {
            DataInputStream in = new DataInputStream(new BufferedInputStream(new FileInputStream(f)));
            try {
                List l = readCheckpoints(in, size);
                return l == null ? empty : l;
            } finally {
                in.close();
            }
        } catch (Throwable t) {
            return empty;
        }
    }

    public static void writeTree(File dir, int size, List list) {
        if (dir == null) {
            return;
        }
        File file = new File(dir, "tree_" + size + ".sav");
        if (list == null || list.isEmpty()) {
            file.delete();
            return;
        }
        writeListTo(file, list);
    }

    private static void writeListTo(File file, List list) {
        File tmp = new File(file.getParentFile(), file.getName() + ".tmp");
        try {
            DataOutputStream out = new DataOutputStream(new BufferedOutputStream(new FileOutputStream(tmp)));
            try {
                out.writeInt(MAGIC_CHECKPOINTS);
                out.writeInt(VERSION_TREE);
                out.writeInt(list.size());
                for (int i = 0; i < list.size(); i++) {
                    writeRecord(out, (a) list.get(i));
                }
            } finally {
                out.close();
            }
            if (!tmp.renameTo(file)) {
                file.delete();
                if (!tmp.renameTo(file)) {
                    tmp.delete();
                }
            }
        } catch (Exception ex) {
            tmp.delete();
        }
    }

    /** Saved trees archive: saved_trees.sav */
    public static List readSaved(File dir) {
        ArrayList out = new ArrayList();
        if (dir == null) {
            return out;
        }
        File f = new File(dir, "saved_trees.sav");
        if (!f.isFile()) {
            return out;
        }
        try {
            DataInputStream in = new DataInputStream(new BufferedInputStream(new FileInputStream(f)));
            try {
                if (in.readInt() != MAGIC_SAVED || in.readInt() != 1) {
                    return out;
                }
                int n = in.readInt();
                if (n < 0 || n > 10000) {
                    return out;
                }
                for (int i = 0; i < n; i++) {
                    int size = in.readInt();
                    long when = in.readLong();
                    int count = in.readInt();
                    if (count < 0 || count > MAX_RECORDS) {
                        break;
                    }
                    ArrayList nodes = new ArrayList(count);
                    for (int j = 0; j < count; j++) {
                        a rec = readRecord(in, size, VERSION_TREE);
                        if (rec == null) {
                            break;
                        }
                        nodes.add(rec);
                    }
                    SavedTree st = new SavedTree();
                    st.size = size;
                    st.savedAt = when;
                    st.nodes = nodes;
                    out.add(st);
                }
            } finally {
                in.close();
            }
        } catch (Throwable t) {
        }
        return out;
    }

    public static void writeSaved(File dir, List trees) {
        if (dir == null) {
            return;
        }
        File file = new File(dir, "saved_trees.sav");
        if (trees == null || trees.isEmpty()) {
            file.delete();
            return;
        }
        File tmp = new File(dir, file.getName() + ".tmp");
        try {
            DataOutputStream out = new DataOutputStream(new BufferedOutputStream(new FileOutputStream(tmp)));
            try {
                out.writeInt(MAGIC_SAVED);
                out.writeInt(1);
                out.writeInt(trees.size());
                for (int i = 0; i < trees.size(); i++) {
                    SavedTree st = (SavedTree) trees.get(i);
                    out.writeInt(st.size);
                    out.writeLong(st.savedAt);
                    out.writeInt(st.nodes == null ? 0 : st.nodes.size());
                    if (st.nodes != null) {
                        for (int j = 0; j < st.nodes.size(); j++) {
                            writeRecord(out, (a) st.nodes.get(j));
                        }
                    }
                }
            } finally {
                out.close();
            }
            if (!tmp.renameTo(file)) {
                file.delete();
                if (!tmp.renameTo(file)) {
                    tmp.delete();
                }
            }
        } catch (Exception ex) {
            tmp.delete();
        }
    }

    private static void writeRecord(DataOutputStream out, a rec) throws IOException {
        out.writeInt(rec.a);
        out.writeInt(rec.b.length);
        out.write(rec.b);
        out.writeInt(rec.f);
        out.writeBoolean(rec.g);
        out.writeLong(rec.h);
        out.writeInt(rec.i);
        writeInts(out, rec.c);
        writeInts(out, rec.d);
        writeInts(out, rec.e);
        out.writeBoolean(rec.j);
        out.writeLong(rec.k);
        out.writeInt(rec.l);
        out.writeInt(rec.m);
    }

    private static void writeInts(DataOutputStream out, int[] arr) throws IOException {
        out.writeInt(arr.length);
        for (int i = 0; i < arr.length; i++) {
            out.writeInt(arr[i]);
        }
    }
}
