package app.twistcubee.tree;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;

import app.twistcubee.MainActivity;

/** Classic floppy save icon drawn at 24dp, monochrome in the current theme text color. */
public final class SaveIconDrawable extends Drawable {
    private final MainActivity act;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();

    public SaveIconDrawable(MainActivity act) {
        this.act = act;
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeJoin(Paint.Join.ROUND);
    }

    @Override
    public int getIntrinsicWidth() {
        return (int) (24 * act.u0);
    }

    @Override
    public int getIntrinsicHeight() {
        return (int) (24 * act.u0);
    }

    private void seg(float x0, float y0, float x1, float y1) {
        path.moveTo(x0, y0);
        path.lineTo(x1, y1);
    }

    @Override
    public void draw(Canvas canvas) {
        Rect b = getBounds();
        float size = Math.min(b.width(), b.height());
        if (size <= 0) {
            return;
        }
        float scale = size / 24.0f;
        float ox = b.left + (b.width() - size) / 2f;
        float oy = b.top + (b.height() - size) / 2f;
        paint.setColor(act.y0);
        paint.setStrokeWidth(2.1f * scale);

        // body outline: square floppy with clipped top-right corner
        path.reset();
        float[][] body = {{4.5f, 3.6f}, {15.4f, 3.6f}, {20.2f, 8.4f}, {20.2f, 20.4f}, {4.5f, 20.4f}};
        path.moveTo(ox + body[0][0] * scale, oy + body[0][1] * scale);
        for (int i = 1; i < body.length; i++) {
            path.lineTo(ox + body[i][0] * scale, oy + body[i][1] * scale);
        }
        path.close();
        canvas.drawPath(path, paint);

        // shutter slot (top)
        path.reset();
        path.moveTo(ox + 7.6f * scale, oy + 3.6f * scale);
        path.lineTo(ox + 7.6f * scale, oy + 9.2f * scale);
        path.lineTo(ox + 13.4f * scale, oy + 9.2f * scale);
        path.lineTo(ox + 13.4f * scale, oy + 3.6f * scale);
        canvas.drawPath(path, paint);

        // label (bottom)
        path.reset();
        path.moveTo(ox + 8.3f * scale, oy + 20.4f * scale);
        path.lineTo(ox + 8.3f * scale, oy + 13.4f * scale);
        path.lineTo(ox + 16.3f * scale, oy + 13.4f * scale);
        path.lineTo(ox + 16.3f * scale, oy + 20.4f * scale);
        canvas.drawPath(path, paint);
    }

    @Override
    public void setAlpha(int alpha) {
        paint.setAlpha(alpha);
        invalidateSelf();
    }

    @Override
    public void setColorFilter(ColorFilter colorFilter) {
        paint.setColorFilter(colorFilter);
        invalidateSelf();
    }

    @Override
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }
}
