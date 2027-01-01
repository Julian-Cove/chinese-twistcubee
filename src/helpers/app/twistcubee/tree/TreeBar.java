package app.twistcubee.tree;

import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.HorizontalScrollView;

import java.util.List;

import app.twistcubee.MainActivity;

/** Always-visible interactive move tree diagram at the bottom of the game screen. */
public final class TreeBar {
    private TreeBar() {
    }

    private static MainActivity actRef;
    private static HorizontalScrollView scroll;
    private static TreeGraphView graph;

    static int dp(MainActivity act, int v) {
        return (int) (v * act.u0 + 0.5f);
    }

    /** Called from MainActivity.b() once the views exist. */
    public static void install(final MainActivity act) {
        if (act == null) {
            return;
        }
        try {
            if (scroll != null && actRef == act) {
                customize(act);
                    refresh(act);
                return;
            }
            actRef = act;
            HorizontalScrollView sc = new HorizontalScrollView(act);
            sc.setHorizontalScrollBarEnabled(false);
            sc.setOverScrollMode(View.OVER_SCROLL_NEVER);
            sc.setFillViewport(false);
            TreeGraphView gv = new TreeGraphView(act);
            sc.addView(gv, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            View host = act.x;
            if (!(host instanceof ViewGroup)) {
                return;
            }
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.gravity = Gravity.BOTTOM | Gravity.START;
            lp.bottomMargin = dp(act, 86);
            ((ViewGroup) host).addView(sc, lp);
            scroll = sc;
            graph = gv;
            final View bottom = act.A;
            if (bottom != null) {
                bottom.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
                    @Override
                    public void onLayoutChange(View v, int l, int t, int r, int b, int ol, int ot, int or, int ob) {
                        try {
                            if (scroll == null) {
                                return;
                            }
                            ViewGroup.LayoutParams p = scroll.getLayoutParams();
                            if (p instanceof FrameLayout.LayoutParams) {
                                int want = (b - t) + dp(act, 14);
                                if (((FrameLayout.LayoutParams) p).bottomMargin != want) {
                                    ((FrameLayout.LayoutParams) p).bottomMargin = want;
                                    scroll.setLayoutParams(p);
                                }
                            }
                        } catch (Throwable ignored) {
                        }
                    }
                });
            }
            customize(act);
            TreeManager.syncFreePlay(act);
            refresh(act);
        } catch (Throwable t) {
        }
    }

    /** The old Checkpoints button keeps its slot and becomes the always-on 存档 entry. */
    static void applyButton(MainActivity act) {
        try {
            Button btn = act.I;
            if (btn != null) {
                btn.setText(TreeStrings.savedTrees());
                btn.setVisibility(View.VISIBLE);
            }
        } catch (Throwable ignored) {
        }
    }

    /** Add the always-visible bottom "存档" item to the menu icon row (5 equal slots). */
    static void addBottomEntry(final MainActivity act) {
        try {
            View w = act.w;
            if (!(w instanceof ViewGroup)) {
                return;
            }
            ViewGroup icons = (ViewGroup) w;
            int n = icons.getChildCount();
            if (n == 0) {
                return;
            }
            for (int i = 0; i < n; i++) {
                Object tag = icons.getChildAt(i).getTag();
                if ("twist_saved_entry".equals(tag)) {
                    return;
                }
            }
            View first = icons.getChildAt(0);
            if (!(first instanceof TextView)) {
                return;
            }
            TextView ref = (TextView) first;

            ViewGroup.LayoutParams ilp = icons.getLayoutParams();
            if (ilp != null) {
                ilp.width = ViewGroup.LayoutParams.MATCH_PARENT;
                icons.setLayoutParams(ilp);
            }
            for (int i = 0; i < n; i++) {
                View c = icons.getChildAt(i);
                ViewGroup.LayoutParams p = c.getLayoutParams();
                if (p instanceof LinearLayout.LayoutParams) {
                    LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) p;
                    lp.width = 0;
                    lp.weight = 1f;
                    c.setLayoutParams(lp);
                }
            }

            TextView entry = new TextView(act);
            entry.setText(TreeStrings.savedTrees());
            entry.setTextSize(11.0f);
            entry.setTextColor(ref.getCurrentTextColor());
            entry.setTypeface(ref.getTypeface());
            entry.setGravity(android.view.Gravity.CENTER);
            entry.setMaxLines(1);
            entry.setClickable(true);
            entry.setFocusable(true);
            entry.setCompoundDrawablePadding((int) (4 * act.u0));
            SaveIconDrawable icon = new SaveIconDrawable(act);
            int isz = (int) (24 * act.u0);
            icon.setBounds(0, 0, isz, isz);
            entry.setCompoundDrawables(null, icon, null, null);
            entry.setTag("twist_saved_entry");
            entry.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    TreeManager.showSavedTrees(act);
                }
            });
            LinearLayout.LayoutParams nlp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            icons.addView(entry, nlp);
        } catch (Throwable ignored) {
        }
    }

    /** Home menu: the old Checkpoints button now opens the saved-tree archive. */
    static void customize(final MainActivity act) {
        try {
            final Button btn = act.I;
            if (btn == null) {
                return;
            }
            applyButton(act);
            btn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    TreeManager.showSavedTrees(act);
                }
            });
            ImageButton flag = act.J;
            if (flag != null && !(flag.getDrawable() instanceof SaveIconDrawable)) {
                flag.setImageDrawable(new SaveIconDrawable(act));
                flag.setContentDescription(TreeStrings.saveTreeDesc());
            }
            if (act.x != null) {
                act.x.post(new Runnable() {
                    @Override
                    public void run() {
                        try {
                            applyButton(act);
                        } catch (Throwable ignored) {
                        }
                    }
                });
            }
        } catch (Throwable t) {
        }
    }

    public static void refresh(MainActivity act) {
        if (act == null) {
            act = actRef;
        }
        if (act == null || graph == null) {
            return;
        }
        final MainActivity a = act;
        if (Looper.myLooper() != Looper.getMainLooper()) {
            new Handler(Looper.getMainLooper()).post(new Runnable() {
                @Override
                public void run() {
                    refresh(a);
                }
            });
            return;
        }
        try {
            applyButton(a);
            TreeManager.syncFreePlay(a);
            List list = TreeStore.ensure(a, a.j0);
            graph.setData(list, a.curNode);
            final HorizontalScrollView sc = scroll;
            if (sc != null) {
                sc.post(new Runnable() {
                    @Override
                    public void run() {
                        try {
                            int x = graph.currentCenterX() - sc.getWidth() / 2;
                            if (x < 0) {
                                x = 0;
                            }
                            sc.smoothScrollTo(x, 0);
                        } catch (Throwable ignored) {
                        }
                    }
                });
            }
        } catch (Throwable t) {
        }
    }
}
