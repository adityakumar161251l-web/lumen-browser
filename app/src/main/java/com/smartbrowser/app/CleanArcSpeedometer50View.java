package com.smartbrowser.app;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.view.View;

public class CleanArcSpeedometer50View extends View {
    private float targetRatio = 0f; // 0..1 mapped non-linearly across [0, 2, 5, 10, 25, 50] MB/s
    private float currentRatio = 0f;
    private long speedBytesPerSec = 0L;
    private int activeCount = 0;
    private int pausedCount = 0;
    private boolean isDark = false;
    private final android.graphics.Paint arcP    = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
    private final android.graphics.Paint tickP   = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
    private final android.graphics.Paint txtP    = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
    private final android.graphics.Paint unitP   = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
    private final android.graphics.Paint needleP = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
    private final android.graphics.Paint pivotP  = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
    private final android.graphics.Paint indP    = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
    private final android.graphics.Paint indRing = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
    private final android.graphics.RectF oval    = new android.graphics.RectF();

    private static final int[] SEG_COLORS = new int[]{
        0xFFE5484D, // 0-2 MB/s: Red (Slow)
        0xFFF76B15, // 2-5 MB/s: Orange
        0xFFF5B700, // 5-10 MB/s: Yellow
        0xFF46B960, // 10-25 MB/s: Light Green
        0xFF168A4A  // 25-50 MB/s: Deep Green (Fast)
    };
    private static final String[] SCALE_LABELS = new String[]{"0", "2", "5", "10", "25", "50"};

    public CleanArcSpeedometer50View(android.content.Context ctx, boolean dark) {
        super(ctx);
        this.isDark = dark;
        arcP.setStyle(android.graphics.Paint.Style.STROKE);
        arcP.setStrokeCap(android.graphics.Paint.Cap.ROUND);
        tickP.setStyle(android.graphics.Paint.Style.STROKE);
        tickP.setStrokeCap(android.graphics.Paint.Cap.ROUND);
        txtP.setTextAlign(android.graphics.Paint.Align.CENTER);
        txtP.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        unitP.setTextAlign(android.graphics.Paint.Align.CENTER);
        needleP.setStyle(android.graphics.Paint.Style.FILL);
        pivotP.setStyle(android.graphics.Paint.Style.FILL);
        indP.setStyle(android.graphics.Paint.Style.FILL);
        indRing.setStyle(android.graphics.Paint.Style.STROKE);
    }

    public static int getZoneColorForSpeed(long bps, boolean dark, int idleInk) {
        if (bps <= 0L) return idleInk;
        double mbps = bps / (1024.0 * 1024.0);
        if (mbps < 2.0) return Color.parseColor("#E5484D");
        if (mbps < 5.0) return Color.parseColor("#F76B15");
        if (mbps < 10.0) return dark ? Color.parseColor("#F5B700") : Color.parseColor("#D99B00");
        if (mbps < 25.0) return dark ? Color.parseColor("#46B960") : Color.parseColor("#2E9E4B");
        return dark ? Color.parseColor("#22C55E") : Color.parseColor("#168A4A");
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
        else targetRatio = Math.max(0.02f, mapMbpsToRatio(bps / (1024.0 * 1024.0)));
        invalidate();
    }

    @Override
    protected void onDraw(android.graphics.Canvas c) {
        super.onDraw(c);
        int w = getWidth(), h = getHeight();
        if (w <= 0 || h <= 0) return;

        boolean needsAnim = false;
        if (Math.abs(currentRatio - targetRatio) > 0.005f) {
            currentRatio += (targetRatio - currentRatio) * 0.22f;
            needsAnim = true;
        } else {
            currentRatio = targetRatio;
        }

        float rad = Math.min(w * 0.45f, h * 0.49f);
        float cx = w * 0.5f;
        float cy = h * 0.55f;
        float sw = Math.max(3.2f, rad * 0.056f);
        oval.set(cx - rad, cy - rad, cx + rad, cy + rad);

        // 5 equal colored segments (240 deg / 5 = 48 deg each: Red -> Orange -> Yellow -> Light Green -> Deep Green)
        double liveMbps = speedBytesPerSec / (1024.0 * 1024.0);
        int activeSeg = -1;
        if (speedBytesPerSec > 0L) {
            if (liveMbps < 2.0) activeSeg = 0;
            else if (liveMbps < 5.0) activeSeg = 1;
            else if (liveMbps < 10.0) activeSeg = 2;
            else if (liveMbps < 25.0) activeSeg = 3;
            else activeSeg = 4;
        }
        float segSweep = 48f;
        float gap = 3.2f;
        for (int seg = 0; seg < 5; seg++) {
            float stA = 150f + seg * segSweep + (seg == 0 ? 0f : gap * 0.5f);
            float swA = segSweep - (seg == 0 || seg == 4 ? gap * 0.5f : gap);
            int baseCol = SEG_COLORS[seg];
            if (activeSeg >= 0 && seg == activeSeg) {
                // Subtle outer glow on active speed zone
                arcP.setStrokeWidth(sw * 2.1f);
                arcP.setColor(Color.argb(58, Color.red(baseCol), Color.green(baseCol), Color.blue(baseCol)));
                c.drawArc(oval, stA, swA, false, arcP);
                arcP.setStrokeWidth(sw * 1.18f);
                arcP.setColor(baseCol);
                c.drawArc(oval, stA, swA, false, arcP);
            } else {
                arcP.setStrokeWidth(sw);
                int alpha = (activeSeg >= 0) ? 105 : 225;
                arcP.setColor(Color.argb(alpha, Color.red(baseCol), Color.green(baseCol), Color.blue(baseCol)));
                c.drawArc(oval, stA, swA, false, arcP);
            }
        }

        // Ticks (20 steps: 4 per segment) & 6 Major Labels (0, 2, 5, 10, 25, 50)
        txtP.setTextSize(Math.max(11f, rad * 0.20f));
        txtP.setColor(isDark ? Color.parseColor("#E2E8F0") : Color.parseColor("#1E293B"));
        float rOut = rad - sw * 1.15f;
        float rInMaj = rad - sw * 2.95f;
        float rInMin = rad - sw * 2.15f;
        float rLbl = rad * 0.67f;

        for (int step = 0; step <= 20; step++) {
            boolean isMaj = (step % 4 == 0);
            double aDeg = 150.0 + (step / 20.0) * 240.0;
            double aRad = Math.toRadians(aDeg);
            float cosA = (float) Math.cos(aRad);
            float sinA = (float) Math.sin(aRad);
            int segIdx = Math.min(4, step / 4);
            if (isMaj) {
                tickP.setColor(SEG_COLORS[step == 20 ? 4 : segIdx]);
                tickP.setStrokeWidth(Math.max(2.0f, sw * 0.50f));
            } else {
                tickP.setColor(isDark ? Color.argb(85, 226, 232, 240) : Color.argb(72, 100, 116, 139));
                tickP.setStrokeWidth(Math.max(1.1f, sw * 0.28f));
            }
            float ri = isMaj ? rInMaj : rInMin;
            c.drawLine(cx + cosA * ri, cy + sinA * ri, cx + cosA * rOut, cy + sinA * rOut, tickP);
            if (isMaj) {
                int lblIdx = step / 4;
                float lx = cx + cosA * rLbl;
                float ly = cy + sinA * rLbl + txtP.getTextSize() * 0.35f;
                c.drawText(SCALE_LABELS[lblIdx], lx, ly, txtP);
            }
        }

        // Small "MB/s" unit label inside lower-right (+ "50+" badge when above 50 MB/s)
        unitP.setTextSize(Math.max(9.5f, rad * 0.145f));
        if (liveMbps > 50.0) {
            unitP.setColor(Color.parseColor("#168A4A"));
            c.drawText("50+ MB/s", cx + rad * 0.30f, cy + rad * 0.22f, unitP);
        } else {
            unitP.setColor(isDark ? Color.parseColor("#94A3B8") : Color.parseColor("#64748B"));
            c.drawText("MB/s", cx + rad * 0.34f, cy + rad * 0.22f, unitP);
        }

        // Sleek tapered needle pointing from 150 deg + currentRatio * 240 deg
        float needleAngle = 150f + currentRatio * 240f;
        float nLen = rad * 0.66f;
        float nBase = Math.max(2.6f, rad * 0.056f);
        c.save();
        c.translate(cx, cy);
        c.rotate(needleAngle);
        android.graphics.Path np = new android.graphics.Path();
        np.moveTo(nLen, 0f);
        np.lineTo(-nBase * 1.4f, -nBase);
        np.lineTo(-nBase * 2.1f, 0f);
        np.lineTo(-nBase * 1.4f, nBase);
        np.close();
        int idleNeedle = isDark ? Color.parseColor("#F1F5F9") : Color.parseColor("#334155");
        needleP.setColor(getZoneColorForSpeed(speedBytesPerSec, isDark, idleNeedle));
        c.drawPath(np, needleP);
        c.restore();

        // Clean center pivot hub
        pivotP.setColor(isDark ? Color.parseColor("#CBD5E1") : Color.parseColor("#475569"));
        c.drawCircle(cx, cy, Math.max(4.5f, rad * 0.115f), pivotP);
        pivotP.setColor(isDark ? Color.parseColor("#334155") : Color.parseColor("#94A3B8"));
        c.drawCircle(cx, cy, Math.max(2.0f, rad * 0.048f), pivotP);

        // Single Priority Indicator Light directly below center pivot:
        // Priority 1: Active Downloading ->
        //   >= 25 MB/s : Deep Green Slow Car-Indicator ON->OFF Blink (1.25s cycle)
        //   <  25 MB/s : Steady Green
        // Priority 2: No active downloads & paused files exist -> Steady Yellow
        // Priority 3: Idle -> White Light Glass jewel
        float ix = cx;
        float iy = cy + rad * 0.48f;
        float ir = Math.max(4.2f, rad * 0.092f);
        double mbps = speedBytesPerSec / (1024.0 * 1024.0);

        // Always draw subtle White Light Glass bulb housing underneath
        indP.setColor(isDark ? Color.argb(42, 255, 255, 255) : Color.argb(38, 148, 163, 184));
        c.drawCircle(ix, iy, ir * 1.48f, indP);
        indP.setColor(isDark ? Color.argb(210, 241, 245, 249) : Color.argb(245, 255, 255, 255));
        c.drawCircle(ix, iy, ir, indP);
        indRing.setStrokeWidth(Math.max(1.2f, ir * 0.24f));
        indRing.setColor(isDark ? Color.argb(130, 255, 255, 255) : Color.argb(135, 148, 163, 184));
        c.drawCircle(ix, iy, ir, indRing);

        if (activeCount > 0) {
            if (mbps >= 25.0) {
                // High Speed (25+ MB/s): Deep Green Slow Car-Indicator ON -> fade OFF -> pause OFF -> ramp ON
                double ph = (System.currentTimeMillis() % 1250L) / 1250.0;
                float lvl;
                if (ph < 0.20) lvl = (float) (ph / 0.20);
                else if (ph < 0.52) lvl = 1f;
                else if (ph < 0.74) lvl = (float) ((0.74 - ph) / 0.22);
                else lvl = 0f;
                if (lvl > 0.01f) {
                    indP.setColor(Color.argb((int) (118 * lvl), 22, 138, 74));
                    c.drawCircle(ix, iy, ir * 2.0f, indP);
                    indP.setColor(Color.argb((int) (255 * lvl), 22, 138, 74));
                    c.drawCircle(ix, iy, ir, indP);
                }
                needsAnim = true;
            } else {
                // Steady Green
                indP.setColor(Color.argb(68, 34, 197, 94));
                c.drawCircle(ix, iy, ir * 1.75f, indP);
                indP.setColor(Color.parseColor("#22C55E"));
                c.drawCircle(ix, iy, ir, indP);
            }
        } else if (pausedCount > 0) {
            // Steady Yellow (paused files only, no active downloads)
            indP.setColor(Color.argb(72, 250, 204, 21));
            c.drawCircle(ix, iy, ir * 1.75f, indP);
            indP.setColor(Color.parseColor("#EAB308"));
            c.drawCircle(ix, iy, ir, indP);
        }
        // Glass specular highlight dot on top-left of bulb
        indP.setColor(Color.argb(200, 255, 255, 255));
        c.drawCircle(ix - ir * 0.28f, iy - ir * 0.28f, ir * 0.26f, indP);

        if (needsAnim) {
            postInvalidateOnAnimation();
        }
    }
}
