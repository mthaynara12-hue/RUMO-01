package br.com.rumo.viagens;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.view.View;

/** Anel do "Índice de excelência" (0 a 100). */
final class ScoreRingView extends View {
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF box = new RectF();
    private int score;

    ScoreRingView(Context c) {
        super(c);
        p.setTextAlign(Paint.Align.CENTER);
        p.setTypeface(Typeface.DEFAULT_BOLD);
    }

    void setScore(int s) {
        score = Math.max(0, Math.min(100, s));
        setContentDescription("Índice de excelência " + score + " de 100");
        invalidate();
    }

    @Override
    protected void onDraw(Canvas c) {
        float size = Math.min(getWidth(), getHeight());
        if (size <= 0) return;
        float cx = getWidth() / 2f, cy = getHeight() / 2f, r = size / 2f;
        p.setStyle(Paint.Style.FILL);
        p.setColor(0xFFDFE9E7);
        c.drawCircle(cx, cy, r, p);
        p.setColor(0xFFFF6243);
        box.set(cx - r, cy - r, cx + r, cy + r);
        c.drawArc(box, -90, score * 3.6f, true, p);
        p.setColor(0xFFF2F7F6);
        c.drawCircle(cx, cy, r * 50f / 64f, p);
        p.setColor(0xFF10292B);
        p.setTextSize(size * .3f);
        c.drawText(String.valueOf(score), cx, cy - (p.descent() + p.ascent()) / 2f, p);
    }
}
