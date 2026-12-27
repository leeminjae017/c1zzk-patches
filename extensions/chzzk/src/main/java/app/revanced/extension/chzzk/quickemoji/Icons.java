package app.revanced.extension.chzzk.quickemoji;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;

/**
 * Minimal vector icons adapted from Lucide (ISC License, https://lucide.dev).
 * Drawn on a 24x24 viewBox with crisp stroke rendering at any DPI.
 */
final class Icons {
    enum Kind {
        CHEVRON_LEFT,
        GRIP_VERTICAL,
        SPARKLES,
        PLUS,
        SETTINGS,
        BOOKMARK,
        BOOKMARK_OFF,
        PIN,
        PIN_OFF,
        SQUARE_PLUS,
    }

    static Drawable of(Kind kind, int color, int sizePx) {
        Drawable d = new VectorIcon(kind, color, sizePx);
        d.setBounds(0, 0, sizePx, sizePx);
        return d;
    }

    static Bitmap toBitmap(Kind kind, int color, int sizePx) {
        Bitmap bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bmp);
        of(kind, color, sizePx).draw(canvas);
        return bmp;
    }

    private static final class VectorIcon extends Drawable {
        private final Kind kind;
        private final int sizePx;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

        VectorIcon(Kind kind, int color, int sizePx) {
            this.kind = kind;
            this.sizePx = sizePx;
            paint.setColor(color);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeJoin(Paint.Join.ROUND);
        }

        @Override
        public int getIntrinsicWidth() {
            return sizePx;
        }

        @Override
        public int getIntrinsicHeight() {
            return sizePx;
        }

        @Override
        public void draw(Canvas c) {
            android.graphics.Rect b = getBounds();
            float s = Math.min(b.width(), b.height()) / 24f;
            if (s <= 0f) return;
            c.save();
            c.translate(b.left + (b.width() - 24f * s) / 2f, b.top + (b.height() - 24f * s) / 2f);
            c.scale(s, s);
            paint.setStrokeWidth(2.0f);

            switch (kind) {
                case CHEVRON_LEFT: {
                    // Lucide chevron-left: M15 18l-6-6 6-6
                    Path p = new Path();
                    p.moveTo(15f, 18f);
                    p.lineTo(9f, 12f);
                    p.lineTo(15f, 6f);
                    c.drawPath(p, paint);
                    break;
                }
                case GRIP_VERTICAL: {
                    // Lucide grip-vertical (6 crisp dots)
                    Paint.Style prev = paint.getStyle();
                    paint.setStyle(Paint.Style.FILL);
                    float r = 1.35f;
                    float[] ys = {6f, 12f, 18f};
                    for (float y : ys) {
                        c.drawCircle(9f, y, r, paint);
                        c.drawCircle(15f, y, r, paint);
                    }
                    paint.setStyle(prev);
                    break;
                }
                case PLUS: {
                    // Lucide plus: M5 12h14, M12 5v14
                    c.drawLine(5f, 12f, 19f, 12f, paint);
                    c.drawLine(12f, 5f, 12f, 19f, paint);
                    break;
                }
                case SPARKLES: {
                    // Lucide sparkle (4-point star) + small accent star
                    Path p = new Path();
                    p.moveTo(11f, 3f);
                    p.cubicTo(11.6f, 8.2f, 12.8f, 9.4f, 18f, 10f);
                    p.cubicTo(12.8f, 10.6f, 11.6f, 11.8f, 11f, 17f);
                    p.cubicTo(10.4f, 11.8f, 9.2f, 10.6f, 4f, 10f);
                    p.cubicTo(9.2f, 9.4f, 10.4f, 8.2f, 11f, 3f);
                    p.close();
                    c.drawPath(p, paint);
                    c.drawLine(18.5f, 15.5f, 18.5f, 20.5f, paint);
                    c.drawLine(16f, 18f, 21f, 18f, paint);
                    break;
                }
                case SETTINGS: {
                    // Lucide settings (gear/cog + center circle)
                    c.drawCircle(12f, 12f, 3.0f, paint);
                    Path p = new Path();
                    int teeth = 6;
                    float rOut = 9.6f, rIn = 6.9f;
                    for (int i = 0; i < teeth; i++) {
                        double base = (2.0 * Math.PI * i / teeth) - Math.PI / 2.0;
                        double a1 = base - 0.17;
                        double a2 = base + 0.17;
                        double a3 = base + (Math.PI / teeth) - 0.22;
                        double a4 = base + (Math.PI / teeth) + 0.22;
                        float x1 = (float) (12.0 + rOut * Math.cos(a1));
                        float y1 = (float) (12.0 + rOut * Math.sin(a1));
                        float x2 = (float) (12.0 + rOut * Math.cos(a2));
                        float y2 = (float) (12.0 + rOut * Math.sin(a2));
                        float x3 = (float) (12.0 + rIn * Math.cos(a3));
                        float y3 = (float) (12.0 + rIn * Math.sin(a3));
                        float x4 = (float) (12.0 + rIn * Math.cos(a4));
                        float y4 = (float) (12.0 + rIn * Math.sin(a4));
                        if (i == 0) p.moveTo(x1, y1);
                        else p.lineTo(x1, y1);
                        p.lineTo(x2, y2);
                        p.lineTo(x3, y3);
                        p.lineTo(x4, y4);
                    }
                    p.close();
                    c.drawPath(p, paint);
                    break;
                }
                case BOOKMARK: {
                    // Lucide bookmark (scaled to 90% centered)
                    c.scale(0.9f, 0.9f, 12f, 12f);
                    Path p = new Path();
                    p.moveTo(5f, 5f);
                    p.quadTo(5f, 3f, 7f, 3f);
                    p.lineTo(17f, 3f);
                    p.quadTo(19f, 3f, 19f, 5f);
                    p.lineTo(19f, 21f);
                    p.lineTo(12f, 17f);
                    p.lineTo(5f, 21f);
                    p.close();
                    c.drawPath(p, paint);
                    break;
                }
                case BOOKMARK_OFF: {
                    // Lucide bookmark-off (scaled to 90% centered)
                    c.scale(0.9f, 0.9f, 12f, 12f);
                    Path p1 = new Path();
                    p1.moveTo(8.5f, 3f);
                    p1.lineTo(17f, 3f);
                    p1.quadTo(19f, 3f, 19f, 5f);
                    p1.lineTo(19f, 14.5f);
                    c.drawPath(p1, paint);
                    Path p2 = new Path();
                    p2.moveTo(19f, 21f);
                    p2.lineTo(12f, 17f);
                    p2.lineTo(5f, 21f);
                    p2.lineTo(5f, 8.5f);
                    c.drawPath(p2, paint);
                    c.drawLine(2.5f, 2.5f, 21.5f, 21.5f, paint);
                    break;
                }
                case PIN: {
                    // Lucide pin (scaled to 90% centered)
                    c.scale(0.9f, 0.9f, 12f, 12f);
                    c.drawLine(12f, 17f, 12f, 22f, paint);
                    Path p = new Path();
                    p.moveTo(9f, 10.76f);
                    p.lineTo(9f, 5f);
                    p.lineTo(7.5f, 3f);
                    p.lineTo(16.5f, 3f);
                    p.lineTo(15f, 5f);
                    p.lineTo(15f, 10.76f);
                    p.lineTo(18.2f, 14.2f);
                    p.quadTo(19f, 15f, 19f, 16f);
                    p.lineTo(19f, 17f);
                    p.lineTo(5f, 17f);
                    p.lineTo(5f, 16f);
                    p.quadTo(5f, 15f, 5.8f, 14.2f);
                    p.close();
                    c.drawPath(p, paint);
                    break;
                }
                case PIN_OFF: {
                    // Lucide pin-off (scaled to 90% centered, pin with diagonal slash)
                    c.scale(0.9f, 0.9f, 12f, 12f);
                    c.drawLine(12f, 17f, 12f, 22f, paint);
                    Path p1 = new Path();
                    p1.moveTo(9.2f, 3f);
                    p1.lineTo(16.5f, 3f);
                    p1.lineTo(15f, 5f);
                    p1.lineTo(15f, 10.5f);
                    c.drawPath(p1, paint);
                    Path p2 = new Path();
                    p2.moveTo(16.5f, 17f);
                    p2.lineTo(5f, 17f);
                    p2.lineTo(5f, 16f);
                    p2.quadTo(5f, 15f, 5.8f, 14.2f);
                    p2.lineTo(9f, 10.76f);
                    p2.lineTo(9f, 9.2f);
                    c.drawPath(p2, paint);
                    c.drawLine(2.5f, 2.5f, 21.5f, 21.5f, paint);
                    break;
                }
                case SQUARE_PLUS: {
                    // Lucide square-plus: rect 3..21 rx=2.5 + centered plus
                    c.drawRoundRect(new RectF(3f, 3f, 21f, 21f), 2.8f, 2.8f, paint);
                    c.drawLine(8f, 12f, 16f, 12f, paint);
                    c.drawLine(12f, 8f, 12f, 16f, paint);
                    break;
                }
            }
            c.restore();
        }

        @Override
        public void setAlpha(int alpha) {
            paint.setAlpha(alpha);
        }

        @Override
        public void setColorFilter(ColorFilter colorFilter) {
            paint.setColorFilter(colorFilter);
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }
}
