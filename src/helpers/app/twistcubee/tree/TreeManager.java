package app.twistcubee.tree;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.graphics.drawable.GradientDrawable;
import android.text.format.DateUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

import app.twistcubee.MainActivity;

/** Per-game move trees: current session tree, save/archives, variation branching. */
public final class TreeManager {
    private TreeManager() {
    }

    static int resId(MainActivity act, String name, String type) {
        try {
            return act.getResources().getIdentifier(name, type, act.getPackageName());
        } catch (Throwable t) {
            return 0;
        }
    }

    static String text(MainActivity act, String name) {
        int id = resId(act, name, "string");
        return id == 0 ? "" : act.getString(id);
    }

    static void haptic(MainActivity act) {
        if (act.g != null) {
            act.g.a(3);
        }
    }

    private static int dialogTheme(MainActivity act) {
        int a = resId(act, "Theme.TwistCubee.Dialog", "style");
        int b = resId(act, "Theme.TwistCubee.Dialog.Black", "style");
        int c = resId(act, "Theme.TwistCubee.Dialog.Light", "style");
        if (a == 0 || b == 0 || c == 0) {
            return 0;
        }
        return act.c(a, b, c);
    }

    static int maxId(List list) {
        int max = 0;
        for (int i = 0; i < list.size(); i++) {
            int v = ((b.a) list.get(i)).l;
            if (v > max) {
                max = v;
            }
        }
        return max;
    }

    static boolean sameInts(int[] a, int[] b, int count) {
        if (a == null || b == null || count < 0 || count > a.length || count > b.length) {
            return false;
        }
        for (int i = 0; i < count; i++) {
            if (a[i] != b[i]) {
                return false;
            }
        }
        return true;
    }

    /** c.e.n hook: a snapshot (checkpoint node / saved tree node) was loaded. */
    public static void onLoad(MainActivity act, int size, b.a rec) {
        try {
            if (act == null) {
                return;
            }
            TreeStore.ensure(act, size);
            act.curNode = (rec != null && rec.a == size) ? rec.l : 0;
            TreeBar.refresh(act);
        } catch (Throwable ignored) {
        }
    }

    /** c.e.o hook: new scramble / new game -> fresh tree for this game. */
    public static void onNewGame(MainActivity act) {
        try {
            if (act == null) {
                return;
            }
            TreeStore.reset(act, act.j0);
            act.curNode = 0;
            TreeBar.refresh(act);
        } catch (Throwable ignored) {
        }
    }

    /** c.e.i hook: every committed move becomes a node in the current tree. */
    public static void afterMove(c.e game) {
        try {
            MainActivity act = game.a;
            if (act == null) {
                return;
            }
            int mode = game.O;
            List cur = TreeStore.ensure(act, act.j0);
            int count = game.l == null ? 0 : game.l.b;
            if (mode == 1) {
                int id = act.curNode;
                int parent = 0;
                for (int i = 0; i < cur.size(); i++) {
                    b.a r = (b.a) cur.get(i);
                    if (r.l == id) {
                        parent = r.m;
                        break;
                    }
                }
                act.curNode = parent;
                TreeBar.refresh(act);
                return;
            }
            if (mode != 0 && mode != 2 && mode != 4 && mode != 5) {
                return;
            }
            if (count <= 0) {
                act.curNode = 0;
                TreeBar.refresh(act);
                return;
            }
            int last = game.l.a[count - 1];
            int[] scramble = game.k == null ? null : game.k.a;
            int scrambleCount = game.k == null ? 0 : game.k.b;
            for (int i = 0; i < cur.size(); i++) {
                b.a r = (b.a) cur.get(i);
                if (r.m == act.curNode && r.d != null && r.d.length == count
                        && r.d[count - 1] == last && sameInts(r.c, scramble, scrambleCount)) {
                    act.curNode = r.l;
                    TreeBar.refresh(act);
                    return;
                }
            }
            for (int i = 0; i < cur.size(); i++) {
                b.a r = (b.a) cur.get(i);
                if (r.l == act.curNode && r.d != null && r.d.length == count
                        && r.d[count - 1] == last && sameInts(r.c, scramble, scrambleCount)) {
                    return; // no-op i() call: already on this position
                }
            }
            b.a snap;
            synchronized (game.b) {
                b.a base = game.b();
                // keep the current game mode (timer / from-checkpoint flag) so that a
                // normal solve stays "in progress" and the menu still offers Continue
                snap = new b.a(base.a, base.b, base.c, base.d, base.e,
                        base.f, base.g, base.h, base.i, base.j, System.currentTimeMillis());
            }
            int size = act.j0;
            snap.l = maxId(cur) + 1;
            snap.m = act.curNode;
            ArrayList next = new ArrayList(cur.size() + 1);
            next.addAll(cur);
            next.add(snap);
            TreeStore.size = size;
            TreeStore.nodes = next;
            SaveTask.schedule(act, size, next);
            act.curNode = snap.l;
            TreeBar.refresh(act);
        } catch (Throwable ignored) {
        }
    }

    /** Flag button: archive the whole current tree as one saved tree. */
    public static void saveCheckpoint(MainActivity act) {
        try {
            if (act == null) {
                return;
            }
            int size = act.j0;
            List nodes = TreeStore.ensure(act, size);
            if (nodes == null || nodes.isEmpty()) {
                act.x(TreeStrings.nothingToSave());
                return;
            }
            haptic(act);
            List saved = TreeIO.readSaved(TreeStore.dir(act));
            SavedTree st = new SavedTree();
            st.size = size;
            st.savedAt = System.currentTimeMillis();
            st.nodes = new ArrayList(nodes);
            saved.add(st);
            pruneSaved(saved, size);
            TreeIO.writeSaved(TreeStore.dir(act), saved);
            int kept = 0;
            for (int i = 0; i < saved.size(); i++) {
                if (((SavedTree) saved.get(i)).size == size) {
                    kept++;
                }
            }
            act.x(TreeStrings.treeSaved(kept));
        } catch (Throwable ignored) {
        }
    }

    /** Saved-trees list dialog (home -> Saved trees). */
    public static void showSavedTrees(final MainActivity act) {
        try {
            if (act == null) {
                return;
            }
            haptic(act);
            final List saved = TreeIO.readSaved(TreeStore.dir(act));
            if (normalizeSaved(saved)) {
                TreeIO.writeSaved(TreeStore.dir(act), saved);
            }
            ScrollView sv = new ScrollView(act);
            LinearLayout ll = new LinearLayout(act);
            ll.setOrientation(LinearLayout.VERTICAL);
            int pad = (int) (14 * act.u0);
            ll.setPadding(pad, pad, pad, pad);
            sv.addView(ll);
            final AlertDialog[] holder = new AlertDialog[1];
            boolean light = act.F0 == 3;
            if (saved.isEmpty()) {
                TextView tv = new TextView(act);
                tv.setText(TreeStrings.savedTreesEmpty());
                tv.setTextColor(act.z0);
                tv.setTextSize(14.0f);
                ll.addView(tv);
            } else {
                // group by cube size: every size has its own 5 slots
                java.util.TreeSet sizes = new java.util.TreeSet();
                for (int i = 0; i < saved.size(); i++) {
                    sizes.add(Integer.valueOf(((SavedTree) saved.get(i)).size));
                }
                java.util.Iterator sit = sizes.iterator();
                while (sit.hasNext()) {
                    int sz = ((Integer) sit.next()).intValue();
                    int cnt = 0;
                    for (int i = 0; i < saved.size(); i++) {
                        if (((SavedTree) saved.get(i)).size == sz) {
                            cnt++;
                        }
                    }
                    TextView head = new TextView(act);
                    head.setText(TreeStrings.savedGroupTitle(sz, cnt));
                    head.setTextColor(act.A0);
                    head.setTextSize(12.0f);
                    head.setPadding(0, pad / 2, 0, pad / 2);
                    ll.addView(head);
                    for (int i = saved.size() - 1; i >= 0; i--) {
                        final SavedTree st = (SavedTree) saved.get(i);
                        if (st.size != sz) {
                            continue;
                        }
                        LinearLayout row = new LinearLayout(act);
                        row.setOrientation(LinearLayout.HORIZONTAL);
                        row.setGravity(Gravity.CENTER_VERTICAL);
                        int rp = (int) (10 * act.u0);
                        row.setPadding(rp, rp, (int) (4 * act.u0), rp);
                        GradientDrawable bg = new GradientDrawable();
                        bg.setCornerRadius((int) (10 * act.u0));
                        bg.setColor(light ? 0x14000000 : 0x22FFFFFF);
                        row.setBackground(bg);
                        LinearLayout col = new LinearLayout(act);
                        col.setOrientation(LinearLayout.VERTICAL);
                        TextView title = new TextView(act);
                        int moves = 0;
                        if (st.nodes != null) {
                            for (int j = 0; j < st.nodes.size(); j++) {
                                b.a r = (b.a) st.nodes.get(j);
                                int m = r.d == null ? 0 : r.d.length;
                                if (m > moves) {
                                    moves = m;
                                }
                            }
                        }
                        title.setText(TreeStrings.savedRowTitle(st.size, moves, st.nodes == null ? 0 : st.nodes.size()));
                        title.setTextColor(act.y0);
                        title.setTextSize(15.0f);
                        title.setMaxLines(1);
                        col.addView(title);
                        TextView sub = new TextView(act);
                        sub.setText(DateUtils.getRelativeTimeSpanString(st.savedAt, System.currentTimeMillis(), 60000L).toString());
                        sub.setTextColor(act.A0);
                        sub.setTextSize(12.0f);
                        col.addView(sub);
                        row.addView(col, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f));
                        TextView del = new TextView(act);
                        del.setText("✕");
                        del.setTextColor(act.y0);
                        del.setTextSize(16.0f);
                        del.setGravity(Gravity.CENTER);
                        del.setPadding(rp, rp, rp, rp);
                        del.setContentDescription(TreeStrings.deleteOk());
                        del.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                deleteSaved(act, st);
                                if (holder[0] != null) {
                                    holder[0].dismiss();
                                }
                                showSavedTrees(act);
                            }
                        });
                        row.addView(del, new LinearLayout.LayoutParams((int) (44 * act.u0), (int) (44 * act.u0)));
                        row.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                if (holder[0] != null) {
                                    holder[0].dismiss();
                                }
                                openSavedTree(act, st);
                            }
                        });
                        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                        lp.topMargin = (int) (8 * act.u0);
                        ll.addView(row, lp);
                    }
                }
            }
            int theme = dialogTheme(act);
            AlertDialog.Builder builder = theme != 0 ? new AlertDialog.Builder(act, theme)
                    : new AlertDialog.Builder(act);
            builder.setTitle(TreeStrings.savedTrees());
            builder.setView(sv);
            builder.setNegativeButton(text(act, "cancel"), (DialogInterface.OnClickListener) null);
            AlertDialog d = builder.create();
            holder[0] = d;
            d.show();
        } catch (Throwable ignored) {
        }
    }

    /** Keep at most MAX_PER_SIZE saved trees for one cube size (oldest dropped). */
    static final int MAX_PER_SIZE = 5;

    static void pruneSaved(List saved, int size) {
        while (true) {
            int count = 0;
            int oldestIdx = -1;
            long oldest = Long.MAX_VALUE;
            for (int i = 0; i < saved.size(); i++) {
                SavedTree st = (SavedTree) saved.get(i);
                if (st.size == size) {
                    count++;
                    if (st.savedAt < oldest) {
                        oldest = st.savedAt;
                        oldestIdx = i;
                    }
                }
            }
            if (count <= MAX_PER_SIZE || oldestIdx < 0) {
                return;
            }
            saved.remove(oldestIdx);
        }
    }

    static boolean normalizeSaved(List saved) {
        HashSet sizes = new HashSet();
        for (int i = 0; i < saved.size(); i++) {
            sizes.add(Integer.valueOf(((SavedTree) saved.get(i)).size));
        }
        int before = saved.size();
        Object[] arr = sizes.toArray();
        for (int i = 0; i < arr.length; i++) {
            pruneSaved(saved, ((Integer) arr[i]).intValue());
        }
        return saved.size() != before;
    }

    static void deleteSaved(MainActivity act, SavedTree target) {
        try {
            List saved = TreeIO.readSaved(TreeStore.dir(act));
            ArrayList keep = new ArrayList(saved.size());
            for (int i = 0; i < saved.size(); i++) {
                SavedTree st = (SavedTree) saved.get(i);
                if (st != target && !(st.savedAt == target.savedAt && st.size == target.size)) {
                    keep.add(st);
                }
            }
            TreeIO.writeSaved(TreeStore.dir(act), keep);
        } catch (Throwable ignored) {
        }
    }

    /** Load a saved tree as the current session tree and jump to its deepest node. */
    public static void openSavedTree(MainActivity act, SavedTree st) {
        try {
            if (st == null || st.nodes == null || st.nodes.isEmpty()) {
                return;
            }
            haptic(act);
            b.a deepest = null;
            for (int i = 0; i < st.nodes.size(); i++) {
                b.a r = (b.a) st.nodes.get(i);
                int m = r.d == null ? 0 : r.d.length;
                if (deepest == null || m > (deepest.d == null ? 0 : deepest.d.length)) {
                    deepest = r;
                }
            }
            if (deepest == null) {
                return;
            }
            act.j0 = st.size;
            TreeStore.replace(act, st.size, new ArrayList(st.nodes));
            act.curNode = deepest.l;
            act.z(deepest);
            act.F();
        } catch (Throwable ignored) {
        }
    }

    /** Tap a node in the bottom tree graph: jump there immediately. */
    public static void jump(MainActivity act, b.a node) {
        if (node == null) {
            return;
        }
        haptic(act);
        act.z(node);
    }

    /** Tap a node in the list panel (legacy panel path, kept working). */
    public static void play(MainActivity act, b.a node) {
        if (node == null) {
            return;
        }
        haptic(act);
        c.d st = act.k;
        c.e game = act.a;
        if (game == null) {
            return;
        }
        game.m(st);
        if (!game.l() || st == null || st.o || st.b <= 0) {
            act.z(node);
            return;
        }
        int theme = dialogTheme(act);
        AlertDialog.Builder builder = theme != 0 ? new AlertDialog.Builder(act, theme)
                : new AlertDialog.Builder(act);
        builder.setTitle(text(act, "checkpoint_replace_title"));
        builder.setMessage(text(act, "checkpoint_replace_message"));
        builder.setPositiveButton(text(act, "checkpoint_replace_ok"), new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                act.z(node);
            }
        });
        builder.setNegativeButton(text(act, "cancel"), (DialogInterface.OnClickListener) null);
        builder.show();
    }

    public static void confirmDelete(MainActivity act, b.a node) {
        if (node == null) {
            return;
        }
        haptic(act);
        int theme = dialogTheme(act);
        AlertDialog.Builder builder = theme != 0 ? new AlertDialog.Builder(act, theme)
                : new AlertDialog.Builder(act);
        builder.setTitle(TreeStrings.deleteTitle());
        builder.setMessage(TreeStrings.deleteMessage());
        builder.setPositiveButton(TreeStrings.deleteOk(), new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                deleteNode(act, node);
            }
        });
        builder.setNegativeButton(text(act, "cancel"), (DialogInterface.OnClickListener) null);
        builder.show();
    }

    public static void deleteNode(MainActivity act, b.a node) {
        if (node == null) {
            return;
        }
        int size = act.j0;
        List cur = TreeStore.ensure(act, size);
        HashSet removedIds = new HashSet();
        removedIds.add(Integer.valueOf(node.l));
        boolean changed = true;
        while (changed) {
            changed = false;
            for (int i = 0; i < cur.size(); i++) {
                b.a r = (b.a) cur.get(i);
                Integer id = Integer.valueOf(r.l);
                if (!removedIds.contains(id) && removedIds.contains(Integer.valueOf(r.m))) {
                    removedIds.add(id);
                    changed = true;
                }
            }
        }
        ArrayList next = new ArrayList(cur.size());
        for (int i = 0; i < cur.size(); i++) {
            b.a r = (b.a) cur.get(i);
            if (r != node && !removedIds.contains(Integer.valueOf(r.l))) {
                next.add(r);
            }
        }
        TreeStore.size = size;
        TreeStore.nodes = next;
        SaveTask.schedule(act, size, next);
        if (removedIds.contains(Integer.valueOf(act.curNode))) {
            act.curNode = 0;
        }
        act.r();
        act.F();
        TreeBar.refresh(act);
    }

    private static Button freePlayBtn;

    /** Build the dedicated 自由练习 button right above 存档 (visible whenever the normal
     *  dual-purpose button turned into 新游戏). */
    static void createFreePlay(final MainActivity act) {
        try {
            Button old = act.I;
            if (old == null) {
                return;
            }
            ViewGroup parent = (ViewGroup) old.getParent();
            if (parent == null) {
                return;
            }
            Button b = new Button(act);
            b.setText(text(act, "free_play"));
            b.setTextSize(15.0f);
            b.setTextColor(act.y0);
            b.setAllCaps(false);
            b.setBackground(old.getBackground());
            b.setStateListAnimator(null);
            b.setGravity(Gravity.CENTER);
            ViewGroup.LayoutParams olp = old.getLayoutParams();
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(olp.width, olp.height);
            lp.topMargin = (int) (10 * act.u0);
            b.setLayoutParams(lp);
            b.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    startFreePlay(act);
                }
            });
            int idx = parent.indexOfChild(old);
            parent.addView(b, idx, lp);
            freePlayBtn = b;
        } catch (Throwable ignored) {
        }
    }

    /** F() hook: show the extra button only while the original one reads 新游戏. */
    public static void syncFreePlay(MainActivity act) {
        try {
            if (act == null) {
                return;
            }
            if (freePlayBtn == null) {
                createFreePlay(act);
            }
            if (freePlayBtn == null) {
                return;
            }
            Button h = act.H;
            String free = text(act, "free_play");
            CharSequence t = h == null ? null : h.getText();
            boolean hShowsFree = t != null && free.equals(t.toString());
            freePlayBtn.setVisibility(hShowsFree ? View.GONE : View.VISIBLE);
        } catch (Throwable ignored) {
        }
    }

    /** 自由练习: reset the cube to solved and enter the game without a scramble/timer. */
    static void startFreePlay(MainActivity act) {
        try {
            haptic(act);
            int size = act.j0;
            TreeStore.reset(act, size);
            act.curNode = 0;
            c.e game = act.a;
            if (game != null) {
                game.n(size, null);
            }
            TreeBar.refresh(act);
            act.h(false);
        } catch (Throwable ignored) {
        }
    }
}
