package app.twistcubee.tree;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Typeface;
import android.view.MotionEvent;
import android.view.View;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;

import app.twistcubee.MainActivity;

/** Interactive baduk.ai-style move tree: circles joined by branch lines, tap to jump. */
public final class TreeGraphView extends View {
    private final MainActivity act;
    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint line = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();

    private final ArrayList nodes = new ArrayList();
    private final HashMap byId = new HashMap();
    private final HashMap nodeById = new HashMap();
    private int currentId;
    private float cellW;
    private float cellH;
    private float radius;
    private float pad;
    private float downX;
    private float downY;
    private int touchSlop = 16;

    static final class LNode {
        b.a rec;
        int row;
        int moves;
        float x;
        float y;
    }

    public TreeGraphView(MainActivity act) {
        super(act);
        this.act = act;
        textPaint.setTypeface(Typeface.DEFAULT_BOLD);
        textPaint.setTextAlign(Paint.Align.CENTER);
        line.setStyle(Paint.Style.STROKE);
        line.setStrokeCap(Paint.Cap.ROUND);
        line.setStrokeJoin(Paint.Join.ROUND);
        fill.setStyle(Paint.Style.FILL);
        touchSlop = (int) (6 * act.u0);
        if (touchSlop < 8) {
            touchSlop = 8;
        }
    }

    public void setData(List list, int currentId) {
        this.currentId = currentId;
        build(list);
        requestLayout();
        invalidate();
    }

    public int currentCenterX() {
        for (int i = 0; i < nodes.size(); i++) {
            LNode n = (LNode) nodes.get(i);
            if (n.rec.l == currentId) {
                return (int) n.x;
            }
        }
        return 0;
    }

    private void build(List list) {
        nodes.clear();
        byId.clear();
        nodeById.clear();
        if (list == null) {
            return;
        }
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
        pad = dp(8);
        cellW = dp(30);
        ArrayList ordered = new ArrayList();
        HashSet seen = new HashSet();
        ArrayDeque stack = new ArrayDeque();
        int nextRow = 0;
        for (int i = roots.size() - 1; i >= 0; i--) {
            stack.push(new Object[]{roots.get(i), Integer.valueOf(nextRow++)});
        }
        int maxMoves = 0;
        int rows = 0;
        while (!stack.isEmpty()) {
            Object[] e = (Object[]) stack.pop();
            b.a r = (b.a) e[0];
            int row = ((Integer) e[1]).intValue();
            if (r.l > 0 && seen.contains(Integer.valueOf(r.l))) {
                continue;
            }
            if (r.l > 0) {
                seen.add(Integer.valueOf(r.l));
            }
            LNode n = new LNode();
            n.rec = r;
            n.row = row;
            n.moves = r.d == null ? 0 : r.d.length;
            if (n.moves > maxMoves) {
                maxMoves = n.moves;
            }
            if (row + 1 > rows) {
                rows = row + 1;
            }
            ordered.add(n);
            ArrayList ch = (ArrayList) kids.get(Integer.valueOf(r.l));
            if (ch != null) {
                for (int j = ch.size() - 1; j >= 0; j--) {
                    int rr = (j == 0) ? row : (++nextRow);
                    stack.push(new Object[]{ch.get(j), Integer.valueOf(rr)});
                }
            }
        }
        float maxH = dp(124);
        cellH = Math.min(dp(28), (maxH - 2 * pad) / Math.max(1, rows));
        if (cellH < dp(10)) {
            cellH = dp(10);
        }
        radius = Math.min(dp(10), cellH * 0.36f);
        if (radius < dp(4)) {
            radius = dp(4);
        }
        for (int i = 0; i < ordered.size(); i++) {
            LNode n = (LNode) ordered.get(i);
            n.x = pad + cellW * (n.moves + 0.5f);
            n.y = pad + cellH * n.row + cellH / 2f;
            nodes.add(n);
            if (n.rec.l > 0) {
                nodeById.put(Integer.valueOf(n.rec.l), n);
            }
        }
    }

    private float dp(float v) {
        return v * act.u0;
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int w = (int) (pad * 2);
        int h = (int) (pad * 2);
        for (int i = 0; i < nodes.size(); i++) {
            LNode n = (LNode) nodes.get(i);
            if (n.x + cellW / 2 > w) {
                w = (int) (n.x + cellW / 2 + pad);
            }
            if (n.y + cellH / 2 > h) {
                h = (int) (n.y + cellH / 2 + pad);
            }
        }
        if (w < dp(60)) {
            w = (int) dp(60);
        }
        if (h < dp(36)) {
            h = (int) dp(36);
        }
        setMeasuredDimension(resolveSize(w, widthMeasureSpec), resolveSize(h, heightMeasureSpec));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        boolean light = act.F0 == 3;
        int baseColor = light ? 0x2A000000 : 0x40FFFFFF;
        int lineColor = light ? 0x55000000 : 0x66FFFFFF;
        int textColor = light ? 0xFF1B1B1B : 0xFFECECEC;
        float strokeW = Math.max(1.0f, dp(1.5f));
        line.setStrokeWidth(strokeW);
        line.setColor(lineColor);
        for (int i = 0; i < nodes.size(); i++) {
            LNode n = (LNode) nodes.get(i);
            if (n.rec.m == 0 || n.rec.m == n.rec.l) {
                continue;
            }
            LNode p = (LNode) nodeById.get(Integer.valueOf(n.rec.m));
            if (p == null) {
                continue;
            }
            path.reset();
            float midX = (p.x + n.x) / 2f;
            path.moveTo(p.x + radius, p.y);
            path.lineTo(midX, p.y);
            path.lineTo(midX, n.y);
            path.lineTo(n.x - radius, n.y);
            canvas.drawPath(path, line);
        }
        textPaint.setTextSize(Math.max(dp(8), radius * 0.92f));
        for (int i = 0; i < nodes.size(); i++) {
            LNode n = (LNode) nodes.get(i);
            boolean cur = n.rec.l == currentId;
            fill.setColor(cur ? act.B0 : baseColor);
            canvas.drawCircle(n.x, n.y, radius, fill);
            line.setColor(cur ? 0xFFFFFFFF : lineColor);
            line.setStrokeWidth(Math.max(1.0f, dp(1.2f)));
            canvas.drawCircle(n.x, n.y, radius - strokeW / 2f, line);
            textPaint.setColor(cur ? 0xFFFFFFFF : textColor);
            String s = String.valueOf(n.moves);
            float ty = n.y - (textPaint.descent() + textPaint.ascent()) / 2f;
            if (n.moves < 1000) {
                canvas.drawText(s, n.x, ty, textPaint);
            }
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent ev) {
        switch (ev.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                downX = ev.getX();
                downY = ev.getY();
                return true;
            case MotionEvent.ACTION_UP:
                if (Math.abs(ev.getX() - downX) <= touchSlop && Math.abs(ev.getY() - downY) <= touchSlop) {
                    LNode hit = hitTest(ev.getX(), ev.getY());
                    if (hit != null) {
                        TreeManager.jump(act, hit.rec);
                    }
                }
                return true;
            case MotionEvent.ACTION_CANCEL:
                return true;
            default:
                return true;
        }
    }

    private LNode hitTest(float x, float y) {
        LNode best = null;
        float bestD = Float.MAX_VALUE;
        float limit = radius + Math.max(dp(6), touchSlop / 2f);
        for (int i = 0; i < nodes.size(); i++) {
            LNode n = (LNode) nodes.get(i);
            float dx = n.x - x;
            float dy = n.y - y;
            float d = dx * dx + dy * dy;
            if (d <= limit * limit && d < bestD) {
                bestD = d;
                best = n;
            }
        }
        return best;
    }
}
