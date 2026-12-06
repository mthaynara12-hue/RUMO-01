package br.com.rumo.viagens;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.view.View;

/** Paisagem desenhada do destino (praia, serra ou cidade) usada no topo do app. */
final class SceneView extends View {
    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint line = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();
    private String type = "praia";

    SceneView(Context c) {
        super(c);
        fill.setStyle(Paint.Style.FILL);
        line.setStyle(Paint.Style.STROKE);
        line.setStrokeCap(Paint.Cap.ROUND);
    }

    void setType(String t) {
        if (t != null && !t.equals(type)) {
            type = t;
            invalidate();
        }
    }

    @Override
    protected void onDraw(Canvas c) {
        float w = getWidth(), h = getHeight();
        if (w <= 0 || h <= 0) return;
        float s = w / 700f;

        int top, bottom;
        if ("serra".equals(type)) { top = 0xFF2D5F73; bottom = 0xFFF7B48A; }
        else if ("cidade".equals(type)) { top = 0xFF1F3F63; bottom = 0xFFFF9F7A; }
        else { top = 0xFF0F6F86; bottom = 0xFFFFC58F; }

        fill.setShader(new LinearGradient(0, 0, 0, h, top, bottom, Shader.TileMode.CLAMP));
        c.drawRect(0, 0, w, h, fill);
        fill.setShader(null);

        float sx = w * .78f, sy = h * .3f, sr = w * .34f;
        fill.setShader(new RadialGradient(sx, sy, sr,
                new int[]{0xFFFFF6D8, 0xFFFFD27A, 0x00FFD27A}, new float[]{0f, .5f, 1f}, Shader.TileMode.CLAMP));
        c.drawCircle(sx, sy, sr, fill);
        fill.setShader(null);
        fill.setColor(0xFFFFF3CF);
        c.drawCircle(sx, sy, sr * .28f, fill);

        if ("serra".equals(type)) drawMountains(c, w, h, s);
        else if ("cidade".equals(type)) drawCity(c, w, h, s);
        else drawBeach(c, w, h, s);

        fill.setColor(0x470B2A2C);
        c.drawRect(0, 0, w, h, fill);
    }

    private void wave(Canvas c, float y, float w, int segs, float amp) {
        path.reset();
        path.moveTo(0, y);
        float seg = w / segs;
        for (int k = 0; k < segs; k++) {
            path.quadTo(k * seg + seg / 2, y + (k % 2 == 0 ? -amp : amp), (k + 1) * seg, y);
        }
        c.drawPath(path, line);
    }

    private void drawBeach(Canvas c, float w, float h, float s) {
        fill.setColor(0xFF1D5A5C);
        path.reset();
        path.moveTo(0, h * .58f);
        path.cubicTo(w * .15f, h * .42f, w * .3f, h * .5f, w * .42f, h * .6f);
        path.lineTo(0, h * .6f);
        path.close();
        c.drawPath(path, fill);

        fill.setColor(0xFF245F62);
        path.reset();
        path.moveTo(w * .5f, h * .62f);
        path.cubicTo(w * .62f, h * .36f, w * .66f, h * .38f, w * .7f, h * .62f);
        path.close();
        c.drawPath(path, fill);

        fill.setColor(0xFF127C8A);
        c.drawRect(0, h * .6f, w, h, fill);

        line.setStrokeWidth(2 * s);
        for (int i = 0; i < 5; i++) {
            line.setColor(i < 2 ? 0x55FFFFFF : 0x2AFFFFFF);
            wave(c, h * (.66f + i * .07f), w, 8, 8 * s);
        }

        fill.setColor(0xFFF3D6A4);
        path.reset();
        path.moveTo(w * .6f, h);
        path.cubicTo(w * .75f, h * .82f, w * .9f, h * .84f, w, h * .8f);
        path.lineTo(w, h);
        path.close();
        c.drawPath(path, fill);

        line.setColor(0xFF3B2B1F);
        line.setStrokeWidth(10 * s);
        path.reset();
        path.moveTo(w * .9f, h);
        path.cubicTo(w * .9f, h * .75f, w * .88f, h * .62f, w * .86f, h * .5f);
        c.drawPath(path, line);

        line.setColor(0xFF163D2C);
        line.setStrokeWidth(16 * s);
        float[][] leaves = {{-1, -.4f}, {1, -.3f}, {-1, .25f}, {1, .35f}, {0, -1}};
        for (float[] l : leaves) {
            float a = l[0], b = l[1];
            path.reset();
            path.moveTo(w * .86f, h * .5f);
            path.rQuadTo((a * 60 + b * 20) * s, (-30 + Math.abs(b) * 40) * s,
                    (a * 120 + b * 40) * s, (30 + Math.abs(b) * 30) * s);
            c.drawPath(path, line);
        }
    }

    private void drawMountains(Canvas c, float w, float h, float s) {
        fill.setColor(0xFF3E6B6A);
        path.reset();
        path.moveTo(0, h * .62f);
        path.lineTo(w * .18f, h * .34f);
        path.lineTo(w * .36f, h * .6f);
        path.lineTo(w * .55f, h * .3f);
        path.lineTo(w * .8f, h * .62f);
        path.lineTo(w, h * .4f);
        path.lineTo(w, h);
        path.lineTo(0, h);
        path.close();
        c.drawPath(path, fill);

        fill.setColor(0xFFE8F1F0);
        path.reset();
        path.moveTo(w * .55f, h * .3f);
        path.rLineTo(-40 * s, 60 * s);
        path.rLineTo(25 * s, -10 * s);
        path.rLineTo(15 * s, 20 * s);
        path.rLineTo(20 * s, -25 * s);
        path.rLineTo(25 * s, 12 * s);
        path.close();
        c.drawPath(path, fill);

        fill.setColor(0xFF1F4A3E);
        path.reset();
        path.moveTo(0, h * .78f);
        path.cubicTo(w * .3f, h * .66f, w * .6f, h * .82f, w, h * .7f);
        path.lineTo(w, h);
        path.lineTo(0, h);
        path.close();
        c.drawPath(path, fill);

        fill.setColor(0xFF143528);
        for (int i = 0; i < 14; i++) {
            float x = i * w / 13, y = h * .8f + ((i * 37) % 30) * s;
            path.reset();
            path.moveTo(x, y - 70 * s);
            path.lineTo(x + 26 * s, y);
            path.lineTo(x - 26 * s, y);
            path.close();
            c.drawPath(path, fill);
        }
    }

    private void drawCity(Canvas c, float w, float h, float s) {
        fill.setColor(0xFF173A4F);
        c.drawRect(0, h * .72f, w, h, fill);

        float base = h * .74f;
        for (int i = 0; i < 22; i++) {
            float bw = (40 + (i * 29) % 50) * s, bh = (80 + (i * 53) % 180) * s, x = i * w / 21 - 20 * s;
            fill.setColor(i % 2 == 1 ? 0xFF2A4D66 : 0xFF203F57);
            c.drawRect(x, base - bh, x + bw, base, fill);
            int rows = (int) (bh / (30 * s)) - 1;
            for (int r = 0; r < rows; r++) {
                fill.setColor((i + r) % 3 != 0 ? 0x55FFD27A : 0xCCFFD27A);
                float wy = base - bh + 14 * s + r * 28 * s;
                c.drawRect(x + 10 * s, wy, x + 18 * s, wy + 10 * s, fill);
            }
        }

        fill.setColor(0xFF18344A);
        path.reset();
        path.moveTo(w * .12f, base);
        path.rLineTo(0, -180 * s);
        path.rLineTo(18 * s, -30 * s);
        path.rLineTo(18 * s, 30 * s);
        path.rLineTo(0, 180 * s);
        path.close();
        c.drawPath(path, fill);

        line.setColor(0x44FFD27A);
        line.setStrokeWidth(2 * s);
        for (int i = 0; i < 4; i++) wave(c, h * (.8f + i * .05f), w, 6, 6 * s);
    }
}
