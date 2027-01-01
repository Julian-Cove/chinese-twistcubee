package app.twistcubee.tree;

import android.content.res.ColorStateList;
import android.content.res.Resources;
import android.graphics.Typeface;
import android.text.format.DateUtils;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;

import app.twistcubee.MainActivity;

/** Renders the checkpoint tree: one indented row per node, DFS pre-order. */
public final class TreePanel implements View.OnClickListener {
    private final MainActivity act;
    private final b.a node;
    private final int action; // 0 = play/branch, 1 = delete subtree

    private TreePanel(MainActivity act, b.a node, int action) {
        this.act = act;
        this.node = node;
        this.action = action;
    }

    @Override
    public void onClick(View v) {
        if (action == 0) {
            TreeManager.play(act, node);
        } else {
            TreeManager.confirmDelete(act, node);
        }
    }

    static final class Row {
        final b.a rec;
        final int depth;

        Row(b.a rec, int depth) {
            this.rec = rec;
            this.depth = depth;
        }
    }

    static List orderTree(List list) {
        HashMap byId = new HashMap();
        for (int i = 0; i < list.size(); i++) {
            b.a r = (b.a) list.get(i);
            if (r.l > 0) {
                byId.put(Integer.valueOf(r.l), r);
            }
        }
        HashMap kids = new HashMap();
        ArrayList roots = new ArrayList();
        for (int i = 0; i < list.size(); i++) {
            b.a r = (b.a) list.get(i);
            boolean isRoot = r.m == 0 || r.m == r.l || !byId.containsKey(Integer.valueOf(r.m));
            if (isRoot) {
                roots.add(r);
            } else {
                Integer p = Integer.valueOf(r.m);
                ArrayList ch = (ArrayList) kids.get(p);
                if (ch == null) {
                    ch = new ArrayList();
                    kids.put(p, ch);
                }
                ch.add(r);
            }
        }
        ArrayList out = new ArrayList(list.size());
        HashSet seen = new HashSet();
        ArrayDeque stack = new ArrayDeque();
        for (int i = roots.size() - 1; i >= 0; i--) {
            stack.push(new Row((b.a) roots.get(i), 0));
        }
        while (!stack.isEmpty()) {
            Row cur = (Row) stack.pop();
            if (cur.rec.l > 0 && seen.contains(Integer.valueOf(cur.rec.l))) {
                continue;
            }
            if (cur.rec.l > 0) {
                seen.add(Integer.valueOf(cur.rec.l));
            }
            out.add(cur);
            ArrayList ch = (ArrayList) kids.get(Integer.valueOf(cur.rec.l));
            if (ch != null) {
                for (int i = ch.size() - 1; i >= 0; i--) {
                    stack.push(new Row((b.a) ch.get(i), cur.depth + 1));
                }
            }
        }
        for (int i = 0; i < list.size(); i++) {
            b.a r = (b.a) list.get(i);
            if (r.l <= 0 || !seen.contains(Integer.valueOf(r.l))) {
                out.add(new Row(r, 0));
            }
        }
        return out;
    }

    public static void buildCheckpoints(MainActivity act, LinearLayout content) {
        Resources res = act.getResources();
        String pkg = act.getPackageName();
        content.removeAllViews();

        TextView note = new TextView(act);
        int bodyStyle = res.getIdentifier("BodyText", "style", pkg);
        if (bodyStyle != 0) {
            note.setTextAppearance(bodyStyle);
        } else {
            note.setTextSize(14.0f);
        }
        note.setTextColor(act.z0);
        note.setText(TreeStrings.note());
        content.addView(note);

        List list = TreeStore.ensure(act, act.j0);
        List rows = orderTree(list);
        float d = act.u0;

        int idFlag = res.getIdentifier("ic_flag", "drawable", pkg);
        int idClose = res.getIdentifier("ic_close", "drawable", pkg);
        int idRow = res.getIdentifier("bg_link_row", "drawable", pkg);
        int idRowLight = res.getIdentifier("bg_link_row_light", "drawable", pkg);
        int idBar = res.getIdentifier("bg_bar_item", "drawable", pkg);
        int idBarLight = res.getIdentifier("bg_bar_item_light", "drawable", pkg);
        int idSizeFmt = res.getIdentifier("size_format", "string", pkg);
        int idMoves = res.getIdentifier("moves_count", "plurals", pkg);
        int idDeleteCd = res.getIdentifier("checkpoint_delete", "string", pkg);

        for (int i = 0; i < rows.size(); i++) {
            Row row = (Row) rows.get(i);
            b.a rec = row.rec;
            int depth = row.depth;

            String sizeStr = idSizeFmt == 0 ? ("Cube " + rec.a)
                    : act.getString(idSizeFmt, Integer.valueOf(rec.a));
            int moves = rec.d == null ? 0 : rec.d.length;
            String qty = idMoves == 0 ? (moves + " moves")
                    : res.getQuantityString(idMoves, moves, Integer.valueOf(moves));
            String label = sizeStr + " · " + qty;
            if (rec.l > 0) {
                label = label + " · #" + rec.l;
            }
            if (depth > 0) {
                StringBuffer sb = new StringBuffer();
                for (int k = 0; k < depth; k++) {
                    sb.append("  ");
                }
                sb.append("↳ ");
                label = sb.toString() + label;
            }
            String when = DateUtils.getRelativeTimeSpanString(rec.k, System.currentTimeMillis(), 60000L).toString();

            LinearLayout rowView = new LinearLayout(act);
            rowView.setOrientation(LinearLayout.HORIZONTAL);
            rowView.setGravity(Gravity.CENTER_VERTICAL);
            rowView.setBackgroundResource(act.c(idRow, idRow, idRowLight));
            int padV = (int) (6 * d);
            rowView.setPadding((int) ((14 + depth * 14) * d), padV, (int) (4 * d), padV);
            rowView.setMinimumHeight((int) (56 * d));
            rowView.setClickable(true);
            rowView.setFocusable(true);
            rowView.setContentDescription(label + ", " + when);
            rowView.setOnClickListener(new TreePanel(act, rec, 0));

            ImageView flag = new ImageView(act);
            flag.setImageResource(idFlag);
            flag.setImageTintList(ColorStateList.valueOf(act.B0));
            flag.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            rowView.addView(flag, new LinearLayout.LayoutParams((int) (22 * d), (int) (22 * d)));

            LinearLayout textCol = new LinearLayout(act);
            textCol.setOrientation(LinearLayout.VERTICAL);
            textCol.setPadding((int) (14 * d), 0, (int) (8 * d), 0);
            TextView title = new TextView(act);
            title.setText(label);
            title.setTextColor(act.y0);
            title.setTextSize(15.0f);
            title.setMaxLines(1);
            textCol.addView(title);
            TextView sub = new TextView(act);
            sub.setText(when);
            sub.setTextColor(act.A0);
            sub.setTextSize(12.0f);
            textCol.addView(sub);
            rowView.addView(textCol, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f));

            ImageButton del = new ImageButton(act);
            del.setImageResource(idClose);
            del.setImageTintList(ColorStateList.valueOf(act.y0));
            del.setAlpha(0.6f);
            del.setBackgroundResource(act.c(idBar, idBar, idBarLight));
            int padIcon = (int) (12 * d);
            del.setPadding(padIcon, padIcon, padIcon, padIcon);
            del.setScaleType(ImageView.ScaleType.FIT_CENTER);
            if (idDeleteCd != 0) {
                del.setContentDescription(act.getString(idDeleteCd));
            }
            del.setOnClickListener(new TreePanel(act, rec, 1));
            rowView.addView(del, new LinearLayout.LayoutParams((int) (44 * d), (int) (44 * d)));

            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.topMargin = (int) (8 * d);
            content.addView(rowView, lp);
        }
    }
}
