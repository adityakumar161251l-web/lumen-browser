package com.smartbrowser.app;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.SweepGradient;
import android.graphics.Typeface;
import android.view.View;

/**
 * iOS 26 Liquid Glass themed 0-50 MB/s analog arc speedometer dial.
 * Matches the app's Privacy Report cool-blue / cyan / emerald palette in Light, Dark, and AMOLED modes.
 */
public class CleanArcSpeedometer50View extends View {
    private float targetRatio = 0f; // 0..1 mapped non-linearly across [0, 2, 5, 10, 25, 50] MB/s
    private float currentRatio = 0f;
    private long speedBytesPerSec = 0L;
    private int activeCount = 0;
    private int pausedCount = 0;
    private final boolean isDark;

    private final Paint plateP   = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint rimP     = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint trackP   = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint arcP     = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint glowP    = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint tipP     = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint tickP    = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint txtP     = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint unitP    = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint shadowP  = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint needleP  = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pivotP   = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint indP     = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint indRing  = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF oval     = new RectF();
    private final Path needlePath = new Path();
    private final Matrix gradMatrix = new Matrix();

    private float cachedCx = -1f, cachedCy = -1f, cachedRad = -1f;
    private SweepGradient cachedArcGrad;
    private RadialGradient cachedPlateGrad;

    private static final String[] SCALE_LABELS = new String[]{"0", "2", "5", "10", "25", "50"};

    public CleanArcSpeedometer50View(Context ctx, boolean dark) {
        super(ctx);
        this.isDark = dark;

        plateP.setStyle(Paint.Style.FILL);
        rimP.setStyle(Paint.Style.STROKE);
        trackP.setStyle(Paint.Style.STROKE);
        trackP.setStrokeCap(Paint.Cap.ROUND);
        arcP.setStyle(Paint.Style.STROKE);
        arcP.setStrokeCap(Paint.Cap.ROUND);
        glowP.setStyle(Paint.Style.STROKE);
        glowP.setStrokeCap(Paint.Cap.ROUND);
        tipP.setStyle(Paint.Style.FILL);
        tickP.setStyle(Paint.Style.STROKE);
        tickP.setStrokeCap(Paint.Cap.ROUND);
        txtP.setTextAlign(Paint.Align.CENTER);
        txtP.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        unitP.setTextAlign(Paint.Align.CENTER);
        unitP.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        shadowP.setStyle(Paint.Style.FILL);
        needleP.setStyle(Paint.Style.FILL);
        pivotP.setStyle(Paint.Style.FILL);
        indP.setStyle(Paint.Style.FILL);
        indRing.setStyle(Paint.Style.STROKE);
    }

    /** App-theme harmonized color for speed readouts (iOS Blue -> Cyan -> Emerald). */
    public static int getZoneColorForSpeed(long bps, boolean dark, int idleInk) {
        if (bps <= 0L) return idleInk;
        double mbps = bps / (1024.0 * 1024.0);
        if (mbps < 5.0) return dark ? Color.parseColor("#60A5FA") : Color.parseColor("#0A7BFF");
        if (mbps < 15.0) return dark ? Color.parseColor("#38BDF8") : Color.parseColor("#0284C7");
        if (mbps < 30.0) return dark ? Color.parseColor("#34D399") : Color.parseColor("#10B981");
        return dark ? Color.parseColor("#4ADE80") : Color.parseColor("#16A34A");
    }

    private static float mapMbpsToRatio(double mbps) {
        if (mbps <= 0.0) return 0f;
        if (mbps < 2.0) return (float) (0.20 * (mbps / 2.0));
        if (mbps < 5.0) return (float) (0.20 + 0.20 * ((mbps - 2.0) / 3.0));
        if (mbps < 10.0) return (float) (0.40 + 0.20 * ((mbps - 5.0) / 5.0));
        if (mbps < 25.0) return (float) (0.60 + 0.20 * ((mbps - 10.0) / 15.0));
        if (mbps < 50.0) return (float) (0.80 + 0.20 * ((mbps - 25.0) / 25.0));
        return 1f;
    }

    public void setDownloadState(long bps, int activeCnt, int pausedCnt) {
        this.speedBytesPerSec = Math.max(0L, bps);
        this.activeCount = Math.max(0, activeCnt);
        this.pausedCount = Math.max(0, pausedCnt);
        if (bps <= 0L) targetRatio = 0f;
        else targetRatio = Math.max(0.03f, mapMbpsToRatio(bps / (1024.0 * 1024.0)));
        invalidate();
    }

    private void ensureShaders(float cx, float cy, float rad) {
        if (cachedArcGrad != null && cachedPlateGrad != null
                && Math.abs(cx - cachedCx) < 0.5f
                && Math.abs(cy - cachedCy) < 0.5f
                && Math.abs(rad - cachedRad) < 0.5f) {
            return;
        }
        cachedCx = cx;
        cachedCy = cy;
        cachedRad = rad;

        int[] arcCols = isDark
            ? new int[]{
                Color.parseColor("#3B82F6"),
                Color.parseColor("#38BDF8"),
                Color.parseColor("#10B981"),
                Color.parseColor("#22C55E"),
                Color.parseColor("#3B82F6")
            }
            : new int[]{
                Color.parseColor("#60A5FA"),
                Color.parseColor("#0A7BFF"),
                Color.parseColor("#06B6D4"),
                Color.parseColor("#16A34A"),
                Color.parseColor("#60A5FA")
            };
        float[] arcPos = new float[]{ 0f, 0.22f, 0.45f, 0.67f, 1f };
        cachedArcGrad = new SweepGradient(cx, cy, arcCols, arcPos);
        gradMatrix.reset();
        gradMatrix.setRotate(148f, cx, cy);
        cachedArcGrad.setLocalMatrix(gradMatrix);

        int plateInner = isDark ? Color.argb(120, 30, 41, 59) : Color.argb(235, 255, 255, 255);
        int plateOuter = isDark ? Color.argb(150, 15, 23, 42) : Color.argb(220, 232, 240, 252);
        cachedPlateGrad = new RadialGradient(cx, cy - rad * 0.14f, rad * 1.05f, plateInner, plateOuter, Shader.TileMode.CLAMP);
    }

    @Override
    protected void onDraw(Canvas c) {
        super.onDraw(c);
        int w = getWidth(), h = getHeight();
        if (w <= 0 || h <= 0) return;

        final float d = getResources().getDisplayMetrics().density;
        boolean needsAnim = false;
        if (Math.abs(currentRatio - targetRatio) > 0.004f) {
            currentRatio += (targetRatio - currentRatio) * 0.18f;
            needsAnim = true;
        } else {
            currentRatio = targetRatio;
        }

        float rad = Math.min(w * 0.44f, h * 0.48f);
        float cx = w * 0.5f;
        float cy = h * 0.54f;
        float sw = Math.max(3.6f * d * 0.68f, rad * 0.095f);
        ensureShaders(cx, cy, rad);

        // 1. Recessed frosted circular dial face plate (clock feel matching iOS 26 Privacy Report glass)
        float plateR = rad * 0.90f;
        plateP.setShader(cachedPlateGrad);
        c.drawCircle(cx, cy, plateR, plateP);
        plateP.setShader(null);

        rimP.setStrokeWidth(Math.max(1f, 0.9f * d));
        rimP.setColor(isDark ? Color.argb(46, 255, 255, 255) : Color.argb(26, 15, 23, 42));
        c.drawCircle(cx, cy, plateR, rimP);

        // 2. Smooth 240° rounded background gauge track
        oval.set(cx - rad, cy - rad, cx + rad, cy + rad);
        trackP.setStrokeWidth(sw);
        trackP.setColor(isDark ? Color.argb(80, 148, 163, 184) : Color.parseColor("#E0E8F5"));
        c.drawArc(oval, 150f, 240f, false, trackP);

        // 3. Active glowing liquid-blue -> cyan -> emerald progress arc
        double liveMbps = speedBytesPerSec / (1024.0 * 1024.0);
        int activeTint = getZoneColorForSpeed(speedBytesPerSec, isDark, isDark ? Color.parseColor("#60A5FA") : Color.parseColor("#0A7BFF"));
        if (currentRatio > 0.006f) {
            float sweep = Math.max(3.5f, currentRatio * 240f);
            // Soft outer halo glow
            glowP.setStrokeWidth(sw * 1.95f);
            glowP.setColor(Color.argb(isDark ? 64 : 44, Color.red(activeTint), Color.green(activeTint), Color.blue(activeTint)));
            c.drawArc(oval, 150f, sweep, false, glowP);

            // Gradient arc stroke
            arcP.setStrokeWidth(sw);
            arcP.setShader(cachedArcGrad);
            c.drawArc(oval, 150f, sweep, false, arcP);
            arcP.setShader(null);

            // Glowing white-ringed tip bead at arc head
            double tipRad = Math.toRadians(150.0 + sweep);
            float tx = cx + (float) Math.cos(tipRad) * rad;
            float ty = cy + (float) Math.sin(tipRad) * rad;
            tipP.setColor(Color.WHITE);
            c.drawCircle(tx, ty, sw * 0.62f, tipP);
            tipP.setColor(activeTint);
            c.drawCircle(tx, ty, sw * 0.34f, tipP);
        }

        // 4. Clock-style ticks & crisp major scale numbers (0, 2, 5, 10, 25, 50)
        txtP.setTextSize(Math.max(8.5f * d, rad * 0.195f));
        float rOut = rad - sw * 1.05f;
        float rInMaj = rad - sw * 2.20f;
        float rInMin = rad - sw * 1.65f;
        float rLbl = rad * 0.60f;

        for (int step = 0; step <= 20; step++) {
            float frac = step / 20f;
            boolean isMaj = (step % 4 == 0);
            boolean lit = (currentRatio > 0.01f && frac <= currentRatio + 0.015f);
            double aRad = Math.toRadians(150.0 + frac * 240.0);
            float cosA = (float) Math.cos(aRad);
            float sinA = (float) Math.sin(aRad);

            if (isMaj) {
                tickP.setColor(lit ? activeTint : (isDark ? Color.argb(145, 226, 232, 240) : Color.argb(135, 71, 85, 105)));
                tickP.setStrokeWidth(Math.max(1.6f * d * 0.72f, sw * 0.34f));
            } else {
                tickP.setColor(lit
                    ? Color.argb(180, Color.red(activeTint), Color.green(activeTint), Color.blue(activeTint))
                    : (isDark ? Color.argb(60, 226, 232, 240) : Color.argb(54, 100, 116, 139)));
                tickP.setStrokeWidth(Math.max(1.0f, sw * 0.18f));
            }
            float ri = isMaj ? rInMaj : rInMin;
            c.drawLine(cx + cosA * ri, cy + sinA * ri, cx + cosA * rOut, cy + sinA * rOut, tickP);

            if (isMaj) {
                int lblIdx = step / 4;
                txtP.setColor(lit
                    ? activeTint
                    : (isDark ? Color.parseColor("#CBD5E1") : Color.parseColor("#334155")));
                float lx = cx + cosA * rLbl;
                float ly = cy + sinA * rLbl + txtP.getTextSize() * 0.35f;
                c.drawText(SCALE_LABELS[lblIdx], lx, ly, txtP);
            }
        }

        // 5. Unit badge inside lower dial cavity
        unitP.setTextSize(Math.max(7.8f * d, rad * 0.145f));
        if (liveMbps > 50.0) {
            unitP.setColor(isDark ? Color.parseColor("#4ADE80") : Color.parseColor("#16A34A"));
            c.drawText("50+ MB/s", cx, cy + rad * 0.30f, unitP);
        } else {
            unitP.setColor(isDark ? Color.parseColor("#94A3B8") : Color.parseColor("#64748B"));
            c.drawText("MB/s", cx, cy + rad * 0.30f, unitP);
        }

        // 6. Sleek tapered iOS needle with soft drop shadow
        float needleAngle = 150f + currentRatio * 240f;
        float nLen = rad * 0.67f;
        float nBase = Math.max(2.6f, rad * 0.068f);
        needlePath.reset();
        needlePath.moveTo(nLen, 0f);
        needlePath.lineTo(-nBase * 1.15f, -nBase);
        needlePath.lineTo(-nBase * 1.95f, 0f);
        needlePath.lineTo(-nBase * 1.15f, nBase);
        needlePath.close();

        // Shadow layer
        c.save();
        c.translate(cx, cy + 1.4f * d);
        c.rotate(needleAngle);
        shadowP.setColor(isDark ? Color.argb(95, 0, 0, 0) : Color.argb(44, 15, 23, 42));
        c.drawPath(needlePath, shadowP);
        c.restore();

        // Needle body
        c.save();
        c.translate(cx, cy);
        c.rotate(needleAngle);
        int idleNeedle = isDark ? Color.parseColor("#E2E8F0") : Color.parseColor("#1E293B");
        needleP.setColor(getZoneColorForSpeed(speedBytesPerSec, isDark, idleNeedle));
        c.drawPath(needlePath, needleP);
        c.restore();

        // 7. Frosted jewel pivot cap
        float pivR = Math.max(4.5f, rad * 0.125f);
        pivotP.setColor(isDark ? Color.argb(90, 0, 0, 0) : Color.argb(38, 15, 23, 42));
        c.drawCircle(cx, cy + 0.9f * d, pivR * 1.12f, pivotP);
        pivotP.setColor(isDark ? Color.parseColor("#334155") : Color.WHITE);
        c.drawCircle(cx, cy, pivR, pivotP);
        pivotP.setColor(getZoneColorForSpeed(speedBytesPerSec, isDark, isDark ? Color.parseColor("#60A5FA") : Color.parseColor("#0A7BFF")));
        c.drawCircle(cx, cy, pivR * 0.54f, pivotP);
        pivotP.setColor(Color.argb(215, 255, 255, 255));
        c.drawCircle(cx - pivR * 0.22f, cy - pivR * 0.22f, pivR * 0.20f, pivotP);

        // 8. Single priority indicator jewel directly below unit label
        float ix = cx;
        float iy = cy + rad * 0.58f;
        float ir = Math.max(3.6f, rad * 0.088f);

        indP.setColor(isDark ? Color.argb(40, 255, 255, 255) : Color.argb(32, 100, 116, 139));
        c.drawCircle(ix, iy, ir * 1.48f, indP);
        indP.setColor(isDark ? Color.argb(200, 226, 232, 240) : Color.argb(245, 255, 255, 255));
        c.drawCircle(ix, iy, ir, indP);
        indRing.setStrokeWidth(Math.max(1.1f, ir * 0.24f));
        indRing.setColor(isDark ? Color.argb(120, 255, 255, 255) : Color.argb(115, 148, 163, 184));
        c.drawCircle(ix, iy, ir, indRing);

        if (activeCount > 0) {
            if (liveMbps >= 25.0) {
                double ph = (System.currentTimeMillis() % 1250L) / 1250.0;
                float lvl;
                if (ph < 0.20) lvl = (float) (ph / 0.20);
                else if (ph < 0.52) lvl = 1f;
                else if (ph < 0.74) lvl = (float) ((0.74 - ph) / 0.22);
                else lvl = 0f;
                if (lvl > 0.01f) {
                    indP.setColor(Color.argb((int) (115 * lvl), 22, 163, 74));
                    c.drawCircle(ix, iy, ir * 2.0f, indP);
                    indP.setColor(Color.argb((int) (255 * lvl), 22, 163, 74));
                    c.drawCircle(ix, iy, ir, indP);
                }
                needsAnim = true;
            } else {
                indP.setColor(Color.argb(72, 34, 197, 94));
                c.drawCircle(ix, iy, ir * 1.80f, indP);
                indP.setColor(Color.parseColor("#22C55E"));
                c.drawCircle(ix, iy, ir, indP);
            }
        } else if (pausedCount > 0) {
            indP.setColor(Color.argb(74, 245, 158, 11));
            c.drawCircle(ix, iy, ir * 1.80f, indP);
            indP.setColor(Color.parseColor("#F59E0B"));
            c.drawCircle(ix, iy, ir, indP);
        }
        indP.setColor(Color.argb(205, 255, 255, 255));
        c.drawCircle(ix - ir * 0.26f, iy - ir * 0.26f, ir * 0.25f, indP);

        if (needsAnim) {
            postInvalidateOnAnimation();
        }
    }
}
