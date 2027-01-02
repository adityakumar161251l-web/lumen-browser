package com.smartbrowser.app;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.view.View;
import java.util.Locale;

/**
 * Clean minimal iOS 26 semicircular arc speed gauge (no needle, no tick marks).
 * Matches the Privacy Report soft glass card style with a glossy white-rimmed blue progress arc
 * and centered live speed readout (B/s, KB/s, MB/s, GB/s) inside the arch.
 */
public class CleanArcSpeedometer50View extends View {
    private float targetRatio = 0f;
    private float currentRatio = 0f;
    private long speedBytesPerSec = 0L;
    private int activeCount = 0;
    private int pausedCount = 0;
    private final boolean isDark;

    private final Paint outerTrackP = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint trackP      = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint glowP       = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint rimP        = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint fillP       = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint numP        = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint unitP       = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint subP        = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint dotP        = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF oval        = new RectF();

    private float cachedCx = -1f, cachedCy = -1f, cachedRad = -1f;
    private LinearGradient cachedFillGrad;

    public CleanArcSpeedometer50View(Context ctx, boolean dark) {
        super(ctx);
        this.isDark = dark;

        outerTrackP.setStyle(Paint.Style.STROKE);
        outerTrackP.setStrokeCap(Paint.Cap.ROUND);
        trackP.setStyle(Paint.Style.STROKE);
        trackP.setStrokeCap(Paint.Cap.ROUND);
        glowP.setStyle(Paint.Style.STROKE);
        glowP.setStrokeCap(Paint.Cap.ROUND);
        rimP.setStyle(Paint.Style.STROKE);
        rimP.setStrokeCap(Paint.Cap.ROUND);
        fillP.setStyle(Paint.Style.STROKE);
        fillP.setStrokeCap(Paint.Cap.ROUND);

        numP.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        numP.setTextAlign(Paint.Align.LEFT);
        unitP.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        unitP.setTextAlign(Paint.Align.LEFT);
        subP.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.NORMAL));
        subP.setTextAlign(Paint.Align.CENTER);
        dotP.setStyle(Paint.Style.FILL);
    }

    /** App-theme harmonized color for speed readouts. */
    public static int getZoneColorForSpeed(long bps, boolean dark, int idleInk) {
        if (bps <= 0L) return idleInk;
        double mbps = bps / (1024.0 * 1024.0);
        if (mbps < 5.0) return dark ? Color.parseColor("#60A5FA") : Color.parseColor("#0A7BFF");
        if (mbps < 15.0) return dark ? Color.parseColor("#38BDF8") : Color.parseColor("#0284C7");
        if (mbps < 30.0) return dark ? Color.parseColor("#34D399") : Color.parseColor("#10B981");
        return dark ? Color.parseColor("#4ADE80") : Color.parseColor("#16A34A");
    }

    /** Non-linear mapping so KB/s and low MB/s speeds visibly animate the arc cleanly. */
    private static float mapBpsToRatio(long bps) {
        if (bps <= 0L) return 0f;
        double mbps = bps / (1024.0 * 1024.0);
        if (mbps < 1.0) return (float) (0.28 * Math.sqrt(Math.max(0.0, mbps)));
        if (mbps < 5.0) return (float) (0.28 + 0.22 * ((mbps - 1.0) / 4.0));
        if (mbps < 15.0) return (float) (0.50 + 0.22 * ((mbps - 5.0) / 10.0));
        if (mbps < 50.0) return (float) (0.72 + 0.22 * ((mbps - 15.0) / 35.0));
        double extra = Math.min(1.0, (mbps - 50.0) / 50.0);
        return (float) (0.94 + 0.06 * extra);
    }

    public void setDownloadState(long bps, int activeCnt, int pausedCnt) {
        this.speedBytesPerSec = Math.max(0L, bps);
        this.activeCount = Math.max(0, activeCnt);
        this.pausedCount = Math.max(0, pausedCnt);
        if (bps <= 0L) targetRatio = 0f;
        else targetRatio = Math.max(0.04f, mapBpsToRatio(bps));
        invalidate();
    }

    private void ensureGrad(float cx, float cy, float rad) {
        if (cachedFillGrad != null
                && Math.abs(cx - cachedCx) < 0.5f
                && Math.abs(cy - cachedCy) < 0.5f
                && Math.abs(rad - cachedRad) < 0.5f) {
            return;
        }
        cachedCx = cx;
        cachedCy = cy;
        cachedRad = rad;
        int[] cols = isDark
            ? new int[]{
                Color.parseColor("#2563EB"),
                Color.parseColor("#3B82F6"),
                Color.parseColor("#7DD3FC")
            }
            : new int[]{
                Color.parseColor("#0A7BFF"),
                Color.parseColor("#4DA3FF"),
                Color.parseColor("#93C5FD")
            };
        cachedFillGrad = new LinearGradient(cx - rad, cy, cx + rad * 0.45f, cy - rad, cols, new float[]{ 0f, 0.55f, 1f }, Shader.TileMode.CLAMP);
    }

    private static String[] splitSpeedText(long bps) {
        if (bps <= 0L) return new String[]{ "0", " KB/s" };
        if (bps < 1024L) return new String[]{ String.valueOf(bps), " B/s" };
        double kb = bps / 1024.0;
        if (kb < 1024.0) {
            if (kb < 10.0) return new String[]{ String.format(Locale.US, "%.1f", kb), " KB/s" };
            return new String[]{ String.valueOf(Math.round(kb)), " KB/s" };
        }
        double mb = kb / 1024.0;
        if (mb < 1024.0) {
            if (mb >= 100.0) return new String[]{ String.valueOf(Math.round(mb)), " MB/s" };
            return new String[]{ String.format(Locale.US, "%.1f", mb), " MB/s" };
        }
        double gb = mb / 1024.0;
        return new String[]{ String.format(Locale.US, "%.2f", gb), " GB/s" };
    }

    @Override
    protected void onDraw(Canvas c) {
        super.onDraw(c);
        int w = getWidth(), h = getHeight();
        if (w <= 0 || h <= 0) return;

        final float d = getResources().getDisplayMetrics().density;
        boolean needsAnim = false;
        if (Math.abs(currentRatio - targetRatio) > 0.004f) {
            currentRatio += (targetRatio - currentRatio) * 0.16f;
            needsAnim = true;
        } else {
            currentRatio = targetRatio;
        }

        // Clean semicircle geometry centered generously inside the Bento card
        float rad = Math.min(w * 0.41f, h * 0.56f);
        float sw = Math.max(6.8f * d, rad * 0.145f);
        float cx = w * 0.5f;
        float cy = h * 0.64f;
        oval.set(cx - rad, cy - rad, cx + rad, cy + rad);
        ensureGrad(cx, cy, rad);

        // 1. Soft outer recessed groove + clean rounded 180° background track (NO ticks, NO needle)
        outerTrackP.setStrokeWidth(sw + 4.2f * d);
        outerTrackP.setColor(isDark ? Color.argb(95, 7, 12, 24) : Color.argb(120, 212, 222, 238));
        c.drawArc(oval, 180f, 180f, false, outerTrackP);

        trackP.setStrokeWidth(sw);
        trackP.setColor(isDark ? Color.argb(115, 51, 65, 85) : Color.parseColor("#E8EEF7"));
        c.drawArc(oval, 180f, 180f, false, trackP);

        // 2. Active glossy white-rimmed blue progress pill arc with soft ambient glow
        if (currentRatio > 0.004f) {
            float sweep = Math.max(2f, currentRatio * 180f);

            glowP.setStrokeWidth(sw + 9.0f * d);
            glowP.setColor(isDark ? Color.argb(66, 56, 189, 248) : Color.argb(56, 59, 130, 246));
            c.drawArc(oval, 180f, sweep, false, glowP);

            rimP.setStrokeWidth(sw + 3.0f * d);
            rimP.setColor(isDark ? Color.argb(235, 226, 232, 240) : Color.WHITE);
            c.drawArc(oval, 180f, sweep, false, rimP);

            fillP.setStrokeWidth(Math.max(4f * d, sw - 0.8f * d));
            fillP.setShader(cachedFillGrad);
            c.drawArc(oval, 180f, sweep, false, fillP);
            fillP.setShader(null);
        }

        // 3. Large crisp speed value + unit centered directly inside the arch (e.g. "6.1 MB/s", "245 KB/s")
        String[] parts = splitSpeedText(speedBytesPerSec);
        String numTxt = parts[0];
        String unitTxt = parts[1];

        float maxTextW = rad * 1.48f;
        float numSize = Math.min(26f * d, Math.max(17f * d, rad * 0.43f));
        float unitSize = numSize * 0.54f;
        numP.setTextSize(numSize);
        unitP.setTextSize(unitSize);
        float totalW = numP.measureText(numTxt) + unitP.measureText(unitTxt);
        if (totalW > maxTextW && totalW > 0f) {
            float sc = maxTextW / totalW;
            numSize *= sc;
            unitSize *= sc;
            numP.setTextSize(numSize);
            unitP.setTextSize(unitSize);
            totalW = numP.measureText(numTxt) + unitP.measureText(unitTxt);
        }
        float startX = cx - totalW * 0.5f;
        float baseY = cy - rad * 0.04f;
        numP.setColor(isDark ? Color.parseColor("#F8FAFC") : Color.parseColor("#0F172A"));
        unitP.setColor(isDark ? Color.parseColor("#CBD5E1") : Color.parseColor("#1E293B"));
        c.drawText(numTxt, startX, baseY, numP);
        c.drawText(unitTxt, startX + numP.measureText(numTxt), baseY, unitP);

        // 4. Clean status subtitle directly below readout ("Current Speed" / "Paused")
        String subLabel = (activeCount > 0 || speedBytesPerSec > 0L)
            ? "Current Speed"
            : (pausedCount > 0 ? "Paused" : "Current Speed");
        subP.setTextSize(Math.max(9.8f * d, rad * 0.195f));
        subP.setColor(isDark ? Color.parseColor("#94A3B8") : Color.parseColor("#64748B"));
        float subY = baseY + Math.max(14f * d, rad * 0.28f);

        if (activeCount > 0 || speedBytesPerSec > 0L || pausedCount > 0) {
            float labelW = subP.measureText(subLabel);
            float dotR = Math.max(2.6f * d, rad * 0.045f);
            float gap = 5.0f * d;
            float groupStart = cx - (dotR * 2f + gap + labelW) * 0.5f;
            int dotCol = (activeCount > 0 || speedBytesPerSec > 0L)
                ? Color.parseColor("#22C55E")
                : Color.parseColor("#F59E0B");
            dotP.setColor(Color.argb(65, Color.red(dotCol), Color.green(dotCol), Color.blue(dotCol)));
            c.drawCircle(groupStart + dotR, subY - dotR * 1.1f, dotR * 1.8f, dotP);
            dotP.setColor(dotCol);
            c.drawCircle(groupStart + dotR, subY - dotR * 1.1f, dotR, dotP);
            subP.setTextAlign(Paint.Align.LEFT);
            c.drawText(subLabel, groupStart + dotR * 2f + gap, subY, subP);
            subP.setTextAlign(Paint.Align.CENTER);
        } else {
            c.drawText(subLabel, cx, subY, subP);
        }

        if (needsAnim) {
            postInvalidateOnAnimation();
        }
    }
}
