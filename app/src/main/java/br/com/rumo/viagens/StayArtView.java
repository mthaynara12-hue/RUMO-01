package br.com.rumo.viagens;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.view.View;

/** Ilustração da hospedagem (hotel, casa inteira ou pousada). Desenhada numa área 300x120 e ampliada. */
final class StayArtView extends View {
    private static final int DEEP = 0xFF0F3D3E;
    private static final int GLASS = 0x99FFFFFF;
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();
    private final String type, kind;

    StayArtView(Context c, String type, String kind) {
        super(c);
        this.type = type;
        this.kind = kind;
        p.setStyle(Paint.Style.FILL);
    }

    @Override
    protected void onDraw(Canvas c) {
        float w = getWidth(), h = getHeight();
        if (w <= 0 || h <= 0) return;
        float k = Math.max(w / 300f, h / 120f);
        c.save();
        c.translate((w - 300 * k) / 2f, (h - 120 * k) / 2f);
        c.scale(k, k);

        p.setColor("serra".equals(type) ? 0xFFCFE3DC : "cidade".equals(type) ? 0xFFDFE3EE : 0xFFCDEEF0);
        c.drawRect(0, 0, 300, 120, p);
        p.setColor(0xFFFFD27A);
        c.drawCircle(240, 34, 18, p);

        p.setColor("praia".equals(type) ? 0xFFF3D6A4 : 0xFF9CC3A8);
        path.reset();
        path.moveTo(0, 92);
        path.cubicTo(80, 80, 200, 100, 300, 86);
        path.lineTo(300, 120);
        path.lineTo(0, 120);
        path.close();
        c.drawPath(path, p);

        if ("Hotel".equals(kind)) {
            p.setColor(0xFFFF6243);
            c.drawRoundRect(90, 24, 180, 104, 4, 4, p);
            p.setColor(GLASS);
            for (int r = 0; r < 4; r++)
                for (int col = 0; col < 3; col++)
                    c.drawRect(102 + col * 26, 34 + r * 17, 116 + col * 26, 43 + r * 17, p);
        } else if ("Casa inteira".equals(kind)) {
            p.setColor(0xFF14A89A);
            path.reset();
            path.moveTo(90, 60);
            path.lineTo(140, 26);
            path.lineTo(190, 60);
            path.lineTo(190, 104);
            path.lineTo(90, 104);
            path.close();
            c.drawPath(path, p);
            p.setColor(DEEP);
            c.drawRect(128, 76, 152, 104, p);
            p.setColor(GLASS);
            c.drawRect(100, 66, 118, 80, p);
            c.drawRect(162, 66, 180, 80, p);
        } else {
            p.setColor(0xFF8A4B2A);
            path.reset();
            path.moveTo(70, 70);
            path.lineTo(120, 40);
            path.lineTo(170, 70);
            path.close();
            path.moveTo(150, 64);
            path.lineTo(200, 34);
            path.lineTo(250, 64);
            path.close();
            c.drawPath(path, p);
            p.setColor(0xFFF2A93B);
            c.drawRect(80, 70, 160, 104, p);
            p.setColor(0xFFF6C46F);
            c.drawRect(160, 64, 240, 104, p);
            p.setColor(DEEP);
            c.drawRect(112, 80, 128, 104, p);
        }
        c.restore();
    }
}
