package sa.urtv.tv7;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.view.View;

public class GameVisualView extends View {

    private String sceneKey = "lobby";
    private String badgeText = "صالة الألعاب";
    private int roundNum = 0;
    private String hintChar = "";

    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF bounds = new RectF();
    private final RectF flagRect = new RectF();
    private final Path path = new Path();
    private final Matrix matrix = new Matrix();

    private int loadedResId = 0;
    private Bitmap cachedBmp = null;

    public GameVisualView(Context context) {
        super(context);
        textPaint.setTextAlign(Paint.Align.CENTER);
        textPaint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
    }

    public void setScene(String key, String badge, int round, String hint) {
        String safeKey = key == null ? "lobby" : key;
        String safeBadge = badge == null ? "" : badge;
        String safeHint = hint == null ? "" : hint;
        if (safeKey.equals(sceneKey) && roundNum == round
                && safeBadge.equals(badgeText) && safeHint.equals(hintChar)) {
            return;
        }
        sceneKey = safeKey;
        badgeText = safeBadge;
        roundNum = round;
        hintChar = safeHint;

        int targetRes = photoResForScene(safeKey, round);
        if (targetRes != loadedResId) {
            if (cachedBmp != null) {
                cachedBmp.recycle();
                cachedBmp = null;
            }
            loadedResId = targetRes;
            if (targetRes != 0) {
                try {
                    BitmapFactory.Options opts = new BitmapFactory.Options();
                    opts.inPreferredConfig = Bitmap.Config.RGB_565;
                    opts.inSampleSize = 1;
                    cachedBmp = BitmapFactory.decodeResource(getResources(), targetRes, opts);
                } catch (Throwable ignored) {
                    cachedBmp = null;
                }
            }
        }

        animate().cancel();
        setAlpha(0.28f);
        setScaleX(0.96f);
        setScaleY(0.96f);
        animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(320).start();
        invalidate();
    }

    private int photoResForScene(String key, int round) {
        if (key.startsWith("flag_")) return R.drawable.quiz_lobby;
        switch (key) {
            case "ittihad":
            case "stadium":
                return R.drawable.quiz_sports;
            case "quran":
            case "pillars":
            case "sword":
                return R.drawable.quiz_islamic;
            case "riyadh":
                return R.drawable.quiz_riyadh;
            case "alula":
                return R.drawable.bg_alula;
            case "nile":
            case "earth":
            case "speed":
            case "rainbow":
            case "quiz_nature":
                return R.drawable.quiz_nature;
            case "clock":
            case "math":
                return R.drawable.quiz_math;
            case "proverb":
            case "guess":
                return R.drawable.quiz_proverb;
            case "tf":
                return R.drawable.quiz_tf;
            case "spy":
                return R.drawable.quiz_spy;
            case "buzzer":
                return R.drawable.quiz_buzzer;
            case "charades":
                return R.drawable.quiz_charades;
            case "finished":
                return R.drawable.quiz_trophy;
            case "five":
                return R.drawable.quiz_math;
            case "lobby":
                int[] wall = {R.drawable.quiz_lobby, R.drawable.bg_alula, R.drawable.bg_saudi2, R.drawable.quiz_riyadh};
                return wall[Math.abs(round) % wall.length];
            default:
                return R.drawable.quiz_lobby;
        }
    }

    @Override
    protected void onDraw(Canvas c) {
        super.onDraw(c);
        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0) return;

        bounds.set(2f, 2f, w - 2f, h - 2f);
        float cr = 24f;

        if (cachedBmp != null && !cachedBmp.isRecycled()) {
            BitmapShader bs = new BitmapShader(cachedBmp, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
            float sx = (float) w / cachedBmp.getWidth();
            float sy = (float) h / cachedBmp.getHeight();
            float scale = Math.max(sx, sy);
            matrix.reset();
            matrix.setScale(scale, scale);
            matrix.postTranslate((w - cachedBmp.getWidth() * scale) / 2f, (h - cachedBmp.getHeight() * scale) / 2f);
            bs.setLocalMatrix(matrix);
            p.setShader(bs);
            c.drawRoundRect(bounds, cr, cr, p);
            p.setShader(null);

            p.setShader(new LinearGradient(0, 0, 0, h,
                    new int[]{0x22020617, 0x11020617, 0xCC020617},
                    new float[]{0f, 0.5f, 1f}, Shader.TileMode.CLAMP));
            c.drawRoundRect(bounds, cr, cr, p);
            p.setShader(null);
        } else {
            p.setShader(new LinearGradient(0, 0, w, h, 0xFF06161B, 0xFF0D6E5D, Shader.TileMode.CLAMP));
            c.drawRoundRect(bounds, cr, cr, p);
            p.setShader(null);
        }

        // Only draw crisp vector national flags or Five-Letter crystal badge over luxury photography
        float sc = Math.min(w / 280f, h / 165f);
        if (sceneKey.startsWith("flag_")) {
            c.save();
            c.translate(w * 0.5f, h * 0.44f);
            c.scale(sc, sc);
            float fw = 186f;
            float fh = 114f;
            flagRect.set(-fw / 2f, -fh / 2f, fw / 2f, fh / 2f);
            drawFlagScene(c, sceneKey, flagRect);
            c.restore();
        } else if ("five".equals(sceneKey)) {
            c.save();
            c.translate(w * 0.5f, h * 0.43f);
            c.scale(sc, sc);
            drawFiveBadge(c);
            c.restore();
        }

        if (!badgeText.isEmpty()) {
            float pillW = Math.min(w - 32f, 340f);
            float pillH = Math.max(28f, h * 0.14f);
            RectF pill = new RectF(w * 0.5f - pillW / 2f, h - pillH - 10f, w * 0.5f + pillW / 2f, h - 10f);
            p.setStyle(Paint.Style.FILL);
            p.setColor(0xC8020617);
            c.drawRoundRect(pill, pillH / 2f, pillH / 2f, p);
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(1.8f);
            p.setColor(0xCCFBBF24);
            c.drawRoundRect(pill, pillH / 2f, pillH / 2f, p);

            textPaint.setStyle(Paint.Style.FILL);
            textPaint.setColor(0xFFFEF08A);
            textPaint.setTextSize(Math.min(18f, pillH * 0.52f));
            c.drawText(badgeText, w * 0.5f, pill.centerY() + pillH * 0.18f, textPaint);
        }

        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(3.5f);
        p.setColor(0x9934D399);
        c.drawRoundRect(bounds, cr, cr, p);
        p.setStyle(Paint.Style.FILL);
    }

    private void drawFiveBadge(Canvas c) {
        p.setColor(0xDD4C1D95);
        c.drawRoundRect(-48f, -44f, 48f, 44f, 20f, 20f, p);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(4f);
        p.setColor(0xFFFBBF24);
        c.drawRoundRect(-48f, -44f, 48f, 44f, 20f, 20f, p);
        p.setStyle(Paint.Style.FILL);
        textPaint.setColor(0xFFFFFFFF);
        textPaint.setTextSize(54f);
        c.drawText(hintChar.isEmpty() ? "أ" : hintChar, 0f, 18f, textPaint);
    }

    private void drawFlagScene(Canvas c, String fk, RectF r) {
        p.setStyle(Paint.Style.FILL);
        p.setColor(0x88000000);
        c.drawRoundRect(r.left + 5, r.top + 7, r.right + 5, r.bottom + 7, 12f, 12f, p);

        c.save();
        path.reset();
        path.addRoundRect(r, 12f, 12f, Path.Direction.CW);
        c.clipPath(path);

        float fw = r.width();
        float fh = r.height();
        switch (fk) {
            case "flag_jp":
                p.setColor(0xFFFFFFFF);
                c.drawRect(r, p);
                p.setColor(0xFFBC002D);
                c.drawCircle(r.centerX(), r.centerY(), fh * 0.30f, p);
                break;
            case "flag_sa":
                p.setColor(0xFF006C35);
                c.drawRect(r, p);
                p.setColor(0xFFFFFFFF);
                p.setStrokeWidth(3.6f);
                c.drawLine(r.centerX() - fw * 0.25f, r.centerY() + fh * 0.16f, r.centerX() + fw * 0.24f, r.centerY() + fh * 0.16f, p);
                c.drawLine(r.centerX() + fw * 0.19f, r.centerY() + fh * 0.10f, r.centerX() + fw * 0.19f, r.centerY() + fh * 0.22f, p);
                textPaint.setColor(0xFFFFFFFF);
                textPaint.setTextSize(17f);
                c.drawText("لا إله إلا الله", r.centerX(), r.centerY() - fh * 0.04f, textPaint);
                break;
            case "flag_ae":
                p.setColor(0xFF00732F);
                c.drawRect(r.left, r.top, r.right, r.top + fh / 3f, p);
                p.setColor(0xFFFFFFFF);
                c.drawRect(r.left, r.top + fh / 3f, r.right, r.top + 2f * fh / 3f, p);
                p.setColor(0xFF111111);
                c.drawRect(r.left, r.top + 2f * fh / 3f, r.right, r.bottom, p);
                p.setColor(0xFFFF0000);
                c.drawRect(r.left, r.top, r.left + fw * 0.26f, r.bottom, p);
                break;
            case "flag_kw":
                p.setColor(0xFF007A3D);
                c.drawRect(r.left, r.top, r.right, r.top + fh / 3f, p);
                p.setColor(0xFFFFFFFF);
                c.drawRect(r.left, r.top + fh / 3f, r.right, r.top + 2f * fh / 3f, p);
                p.setColor(0xFFCE1126);
                c.drawRect(r.left, r.top + 2f * fh / 3f, r.right, r.bottom, p);
                path.reset();
                path.moveTo(r.left, r.top);
                path.lineTo(r.left + fw * 0.28f, r.top + fh / 3f);
                path.lineTo(r.left + fw * 0.28f, r.top + 2f * fh / 3f);
                path.lineTo(r.left, r.bottom);
                path.close();
                p.setColor(0xFF111111);
                c.drawPath(path, p);
                break;
            case "flag_bh":
                p.setColor(0xFFCE1126);
                c.drawRect(r, p);
                drawSerratedHoist(c, r, 5, 0xFFFFFFFF);
                break;
            case "flag_qa":
                p.setColor(0xFF8A1538);
                c.drawRect(r, p);
                drawSerratedHoist(c, r, 9, 0xFFFFFFFF);
                break;
            case "flag_om":
                p.setColor(0xFFFFFFFF);
                c.drawRect(r.left, r.top, r.right, r.top + fh / 3f, p);
                p.setColor(0xFFDB161B);
                c.drawRect(r.left, r.top + fh / 3f, r.right, r.top + 2f * fh / 3f, p);
                p.setColor(0xFF008000);
                c.drawRect(r.left, r.top + 2f * fh / 3f, r.right, r.bottom, p);
                p.setColor(0xFFDB161B);
                c.drawRect(r.left, r.top, r.left + fw * 0.28f, r.bottom, p);
                p.setColor(0xFFFFFFFF);
                p.setStrokeWidth(2.4f);
                c.drawLine(r.left + fw * 0.08f, r.top + fh * 0.14f, r.left + fw * 0.20f, r.top + fh * 0.30f, p);
                c.drawLine(r.left + fw * 0.20f, r.top + fh * 0.14f, r.left + fw * 0.08f, r.top + fh * 0.30f, p);
                break;
            case "flag_ma":
                p.setColor(0xFFC1272D);
                c.drawRect(r, p);
                drawStarOutline(c, r.centerX(), r.centerY(), fh * 0.28f, 5, 0xFF006233);
                break;
            case "flag_tr":
                p.setColor(0xFFE30A17);
                c.drawRect(r, p);
                p.setColor(0xFFFFFFFF);
                c.drawCircle(r.centerX() - fw * 0.10f, r.centerY(), fh * 0.25f, p);
                p.setColor(0xFFE30A17);
                c.drawCircle(r.centerX() - fw * 0.04f, r.centerY(), fh * 0.20f, p);
                drawFilledStar(c, r.centerX() + fw * 0.14f, r.centerY(), fh * 0.13f, 5, 0xFFFFFFFF);
                break;
            case "flag_eg":
                p.setColor(0xFFCE1126);
                c.drawRect(r.left, r.top, r.right, r.top + fh / 3f, p);
                p.setColor(0xFFFFFFFF);
                c.drawRect(r.left, r.top + fh / 3f, r.right, r.top + 2f * fh / 3f, p);
                p.setColor(0xFF111111);
                c.drawRect(r.left, r.top + 2f * fh / 3f, r.right, r.bottom, p);
                p.setColor(0xFFC09300);
                c.drawCircle(r.centerX(), r.centerY(), fh * 0.10f, p);
                break;
            case "flag_jo":
                p.setColor(0xFF111111);
                c.drawRect(r.left, r.top, r.right, r.top + fh / 3f, p);
                p.setColor(0xFFFFFFFF);
                c.drawRect(r.left, r.top + fh / 3f, r.right, r.top + 2f * fh / 3f, p);
                p.setColor(0xFF007A3D);
                c.drawRect(r.left, r.top + 2f * fh / 3f, r.right, r.bottom, p);
                path.reset();
                path.moveTo(r.left, r.top);
                path.lineTo(r.left + fw * 0.44f, r.centerY());
                path.lineTo(r.left, r.bottom);
                path.close();
                p.setColor(0xFFCE1126);
                c.drawPath(path, p);
                drawFilledStar(c, r.left + fw * 0.15f, r.centerY(), fh * 0.10f, 7, 0xFFFFFFFF);
                break;
            case "flag_it":
                p.setColor(0xFF009246);
                c.drawRect(r.left, r.top, r.left + fw / 3f, r.bottom, p);
                p.setColor(0xFFFFFFFF);
                c.drawRect(r.left + fw / 3f, r.top, r.left + 2f * fw / 3f, r.bottom, p);
                p.setColor(0xFFCE2B37);
                c.drawRect(r.left + 2f * fw / 3f, r.top, r.right, r.bottom, p);
                break;
            case "flag_fr":
                p.setColor(0xFF0055A4);
                c.drawRect(r.left, r.top, r.left + fw / 3f, r.bottom, p);
                p.setColor(0xFFFFFFFF);
                c.drawRect(r.left + fw / 3f, r.top, r.left + 2f * fw / 3f, r.bottom, p);
                p.setColor(0xFFEF4135);
                c.drawRect(r.left + 2f * fw / 3f, r.top, r.right, r.bottom, p);
                break;
            case "flag_es":
                p.setColor(0xFFAA151B);
                c.drawRect(r, p);
                p.setColor(0xFFF1BF00);
                c.drawRect(r.left, r.top + fh * 0.25f, r.right, r.top + fh * 0.75f, p);
                p.setColor(0xFFAA151B);
                c.drawRoundRect(r.left + fw * 0.24f, r.centerY() - fh * 0.14f, r.left + fw * 0.36f, r.centerY() + fh * 0.14f, 4f, 4f, p);
                break;
            case "flag_br":
                p.setColor(0xFF009C3B);
                c.drawRect(r, p);
                path.reset();
                path.moveTo(r.centerX(), r.top + fh * 0.14f);
                path.lineTo(r.right - fw * 0.14f, r.centerY());
                path.lineTo(r.centerX(), r.bottom - fh * 0.14f);
                path.lineTo(r.left + fw * 0.14f, r.centerY());
                path.close();
                p.setColor(0xFFFFDF00);
                c.drawPath(path, p);
                p.setColor(0xFF002776);
                c.drawCircle(r.centerX(), r.centerY(), fh * 0.22f, p);
                break;
            case "flag_uk":
                p.setColor(0xFF012169);
                c.drawRect(r, p);
                p.setColor(0xFFFFFFFF);
                p.setStrokeWidth(14f);
                c.drawLine(r.left, r.top, r.right, r.bottom, p);
                c.drawLine(r.right, r.top, r.left, r.bottom, p);
                p.setColor(0xFFC8102E);
                p.setStrokeWidth(7f);
                c.drawLine(r.left, r.top, r.right, r.bottom, p);
                c.drawLine(r.right, r.top, r.left, r.bottom, p);
                p.setColor(0xFFFFFFFF);
                p.setStrokeWidth(18f);
                c.drawLine(r.centerX(), r.top, r.centerX(), r.bottom, p);
                c.drawLine(r.left, r.centerY(), r.right, r.centerY(), p);
                p.setColor(0xFFC8102E);
                p.setStrokeWidth(11f);
                c.drawLine(r.centerX(), r.top, r.centerX(), r.bottom, p);
                c.drawLine(r.left, r.centerY(), r.right, r.centerY(), p);
                break;
            case "flag_de":
                p.setColor(0xFF111111);
                c.drawRect(r.left, r.top, r.right, r.top + fh / 3f, p);
                p.setColor(0xFFDD0000);
                c.drawRect(r.left, r.top + fh / 3f, r.right, r.top + 2f * fh / 3f, p);
                p.setColor(0xFFFFCE00);
                c.drawRect(r.left, r.top + 2f * fh / 3f, r.right, r.bottom, p);
                break;
            case "flag_ch":
                p.setColor(0xFFFF0000);
                c.drawRect(r, p);
                p.setColor(0xFFFFFFFF);
                c.drawRect(r.centerX() - fh * 0.11f, r.centerY() - fh * 0.30f, r.centerX() + fh * 0.11f, r.centerY() + fh * 0.30f, p);
                c.drawRect(r.centerX() - fh * 0.30f, r.centerY() - fh * 0.11f, r.centerX() + fh * 0.30f, r.centerY() + fh * 0.11f, p);
                break;
            case "flag_lb":
                p.setColor(0xFFEE161F);
                c.drawRect(r.left, r.top, r.right, r.top + fh * 0.25f, p);
                p.setColor(0xFFFFFFFF);
                c.drawRect(r.left, r.top + fh * 0.25f, r.right, r.top + fh * 0.75f, p);
                p.setColor(0xFFEE161F);
                c.drawRect(r.left, r.top + fh * 0.75f, r.right, r.bottom, p);
                p.setColor(0xFF00A651);
                path.reset();
                path.moveTo(r.centerX(), r.top + fh * 0.28f);
                path.lineTo(r.centerX() - fw * 0.12f, r.top + fh * 0.64f);
                path.lineTo(r.centerX() + fw * 0.12f, r.top + fh * 0.64f);
                path.close();
                c.drawPath(path, p);
                p.setColor(0xFF78350F);
                c.drawRect(r.centerX() - 4f, r.top + fh * 0.64f, r.centerX() + 4f, r.top + fh * 0.72f, p);
                break;
            default:
                p.setColor(0xFF0F172A);
                c.drawRect(r, p);
                break;
        }
        c.restore();

        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(2.8f);
        p.setColor(0xCCFBBF24);
        c.drawRoundRect(r, 12f, 12f, p);
        p.setStyle(Paint.Style.FILL);
    }

    private void drawSerratedHoist(Canvas c, RectF r, int teeth, int col) {
        float fw = r.width();
        float fh = r.height();
        path.reset();
        path.moveTo(r.left, r.top);
        float zx = r.left + fw * 0.27f;
        path.lineTo(zx, r.top);
        float step = fh / teeth;
        for (int i = 0; i < teeth; i++) {
            path.lineTo(zx + fw * 0.08f, r.top + (i + 0.5f) * step);
            path.lineTo(zx, r.top + (i + 1f) * step);
        }
        path.lineTo(r.left, r.bottom);
        path.close();
        p.setColor(col);
        c.drawPath(path, p);
    }

    private void drawStarOutline(Canvas c, float cx, float cy, float rad, int pts, int color) {
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(4.5f);
        p.setColor(color);
        path.reset();
        for (int i = 0; i <= pts; i++) {
            double ang = Math.toRadians(-90 + i * (360.0 / pts) * 2);
            float x = cx + (float) (Math.cos(ang) * rad);
            float y = cy + (float) (Math.sin(ang) * rad);
            if (i == 0) path.moveTo(x, y);
            else path.lineTo(x, y);
        }
        path.close();
        c.drawPath(path, p);
        p.setStyle(Paint.Style.FILL);
    }

    private void drawFilledStar(Canvas c, float cx, float cy, float outerR, int pts, int color) {
        float innerR = outerR * 0.44f;
        p.setStyle(Paint.Style.FILL);
        p.setColor(color);
        path.reset();
        for (int i = 0; i < pts * 2; i++) {
            double ang = Math.toRadians(-90 + i * (180.0 / pts));
            float rad = (i % 2 == 0) ? outerR : innerR;
            float x = cx + (float) (Math.cos(ang) * rad);
            float y = cy + (float) (Math.sin(ang) * rad);
            if (i == 0) path.moveTo(x, y);
            else path.lineTo(x, y);
        }
        path.close();
        c.drawPath(path, p);
    }
}
