package com.smartbrowser.app;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.os.Build;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.TextView;

/**
 * Smart Browser Premium Visual Design System (Optical Liquid Glass Edition).
 * Centralizes tonal math, multi-layer optical glass drawables, accent-aware CTAs,
 * refined typography, fading hairline dividers, and tactile micro-interactions.
 */
public final class SmartPremiumDesign {
    private SmartPremiumDesign() {}

    public static int dp(Context ctx, int value) {
        if (ctx == null) return value;
        return Math.round(value * ctx.getResources().getDisplayMetrics().density);
    }

    public static int withAlpha(int color, int alpha) {
        int a = Math.max(0, Math.min(255, alpha));
        return Color.argb(a, Color.red(color), Color.green(color), Color.blue(color));
    }

    public static int blend(int c1, int c2, float ratio) {
        float r = Math.max(0f, Math.min(1f, ratio));
        float inv = 1f - r;
        return Color.argb(
            Math.round(Color.alpha(c1) * inv + Color.alpha(c2) * r),
            Math.round(Color.red(c1) * inv + Color.red(c2) * r),
            Math.round(Color.green(c1) * inv + Color.green(c2) * r),
            Math.round(Color.blue(c1) * inv + Color.blue(c2) * r)
        );
    }

    public static int lighten(int color, float amount) {
        return blend(color, Color.WHITE, amount);
    }

    public static int darken(int color, float amount) {
        return blend(color, Color.BLACK, amount);
    }

    /**
     * Multi-layer optical glass card surface with subtle directional depth gradient,
     * delicate top specular highlight, and razor-thin 1px luminance hairline rim.
     */
    public static Drawable glassCard(Context ctx, boolean isDark, boolean amoled, int radiusDp, boolean isDock) {
        float r = dp(ctx, radiusDp);
        int topFill;
        int botFill;
        int outerRim;
        int topSheen;
        if (isDark) {
            if (amoled) {
                topFill = isDock ? Color.argb(214, 16, 18, 26) : Color.argb(182, 14, 16, 24);
                botFill = isDock ? Color.argb(226, 6, 7, 11) : Color.argb(196, 5, 6, 10);
                outerRim = Color.argb(isDock ? 58 : 46, 255, 255, 255);
                topSheen = Color.argb(isDock ? 30 : 20, 255, 255, 255);
            } else {
                topFill = isDock ? Color.argb(214, 28, 34, 52) : Color.argb(168, 26, 32, 50);
                botFill = isDock ? Color.argb(224, 15, 19, 31) : Color.argb(184, 13, 17, 29);
                outerRim = Color.argb(isDock ? 64 : 50, 255, 255, 255);
                topSheen = Color.argb(isDock ? 34 : 24, 255, 255, 255);
            }
        } else {
            topFill = isDock ? Color.argb(240, 255, 255, 255) : Color.argb(228, 255, 255, 255);
            botFill = isDock ? Color.argb(226, 242, 246, 253) : Color.argb(206, 243, 247, 254);
            outerRim = Color.argb(isDock ? 225 : 195, 255, 255, 255);
            topSheen = Color.argb(isDock ? 140 : 110, 255, 255, 255);
        }

        GradientDrawable base = new GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            new int[]{ topFill, botFill }
        );
        base.setCornerRadius(r);
        base.setStroke(1, outerRim);

        // Subtle inner upper specular edge (fades out within top 30% for crisp glass, zero milky fog)
        GradientDrawable sheen = new GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            new int[]{ topSheen, Color.TRANSPARENT, Color.TRANSPARENT, Color.TRANSPARENT }
        );
        sheen.setCornerRadius(Math.max(0f, r - 1f));

        LayerDrawable ld = new LayerDrawable(new Drawable[]{ base, sheen });
        ld.setLayerInset(1, 1, 1, 1, 1);
        return ld;
    }

    /**
     * Optical frosted sheet surface with delicate top-rim ambient accent tint.
     */
    public static Drawable sheetSurface(Context ctx, boolean isDark, boolean amoled, int radiusDp, int accentColor) {
        float r = dp(ctx, radiusDp);
        int topFill;
        int midFill;
        int botFill;
        int rim;
        int ambientTop;
        if (isDark) {
            if (amoled) {
                topFill = Color.argb(252, 12, 14, 21);
                midFill = Color.argb(252, 6, 7, 11);
                botFill = Color.argb(255, 3, 4, 6);
                rim = Color.argb(56, 255, 255, 255);
                ambientTop = withAlpha(lighten(accentColor, 0.25f), 26);
            } else {
                topFill = Color.argb(248, 25, 31, 46);
                midFill = Color.argb(250, 19, 24, 36);
                botFill = Color.argb(252, 15, 19, 29);
                rim = Color.argb(52, 255, 255, 255);
                ambientTop = withAlpha(lighten(accentColor, 0.2f), 30);
            }
        } else {
            topFill = Color.argb(252, 252, 253, 255);
            midFill = Color.argb(250, 244, 247, 252);
            botFill = Color.argb(252, 238, 242, 250);
            rim = Color.argb(245, 255, 255, 255);
            ambientTop = withAlpha(accentColor, 18);
        }

        GradientDrawable base = new GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            new int[]{ topFill, midFill, botFill }
        );
        base.setCornerRadius(r);
        base.setStroke(1, rim);

        // Very subtle ambient accent glow across the top lip of the sheet
        GradientDrawable glow = new GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            new int[]{ ambientTop, Color.TRANSPARENT, Color.TRANSPARENT, Color.TRANSPARENT }
        );
        glow.setCornerRadius(Math.max(0f, r - 1f));

        LayerDrawable ld = new LayerDrawable(new Drawable[]{ base, glow });
        ld.setLayerInset(1, 1, 1, 1, 1);
        return ld;
    }

    /**
     * Refined inner grouped card container for Settings, Menus, and Bottom Sheets.
     */
    public static Drawable innerCard(Context ctx, boolean isDark, boolean amoled, int radiusDp) {
        float r = dp(ctx, radiusDp);
        int topFill;
        int botFill;
        int rim;
        if (isDark) {
            if (amoled) {
                topFill = Color.argb(38, 255, 255, 255);
                botFill = Color.argb(22, 255, 255, 255);
                rim = Color.argb(42, 255, 255, 255);
            } else {
                topFill = Color.argb(34, 255, 255, 255);
                botFill = Color.argb(18, 255, 255, 255);
                rim = Color.argb(40, 255, 255, 255);
            }
        } else {
            topFill = Color.argb(255, 255, 255, 255);
            botFill = Color.argb(246, 248, 250, 255);
            rim = Color.argb(26, 15, 23, 42);
        }
        GradientDrawable gd = new GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            new int[]{ topFill, botFill }
        );
        gd.setCornerRadius(r);
        gd.setStroke(1, rim);
        return gd;
    }

    /**
     * Glossy accent gradient CTA pill with subtle luminous top rim.
     */
    public static Drawable accentPill(Context ctx, int accentColor, int radiusDp) {
        int topCol = lighten(accentColor, 0.16f);
        int botCol = darken(accentColor, 0.10f);
        return layeredButton(ctx, topCol, botCol, radiusDp, Color.argb(115, 255, 255, 255), Color.argb(72, 255, 255, 255));
    }

    /**
     * Secondary frosted pill button (Cancel, Done, Filter, etc.).
     */
    public static Drawable glassPill(Context ctx, boolean isDark, int radiusDp, int accentHint) {
        int topCol = isDark ? blend(Color.argb(230, 42, 50, 68), accentHint, 0.10f) : Color.argb(250, 242, 245, 251);
        int botCol = isDark ? Color.argb(236, 30, 36, 52) : Color.argb(248, 229, 235, 245);
        int rim = isDark ? Color.argb(54, 255, 255, 255) : Color.argb(24, 15, 23, 42);
        int sheen = isDark ? Color.argb(30, 255, 255, 255) : Color.argb(180, 255, 255, 255);
        return layeredButton(ctx, topCol, botCol, radiusDp, rim, sheen);
    }

    private static Drawable layeredButton(Context ctx, int topFill, int botFill, int radiusDp, int rim, int topSheen) {
        float r = dp(ctx, radiusDp);
        GradientDrawable base = new GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            new int[]{ topFill, botFill }
        );
        base.setCornerRadius(r);
        base.setStroke(1, rim);

        GradientDrawable sheen = new GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            new int[]{ topSheen, Color.TRANSPARENT, Color.TRANSPARENT }
        );
        sheen.setCornerRadius(Math.max(0f, r - 1f));

        LayerDrawable ld = new LayerDrawable(new Drawable[]{ base, sheen });
        ld.setLayerInset(1, 1, 1, 1, 1);
        return ld;
    }

    /**
     * Sleek dark-pearl (dark/AMOLED) or crisp-ivory (light) badge pod for search engine logo in dock.
     */
    public static Drawable omniPodSurface(Context ctx, boolean isDark, boolean amoled, boolean incognito, int accentColor) {
        float r = dp(ctx, 99);
        int topCol;
        int botCol;
        int rim;
        if (incognito) {
            topCol = Color.argb(235, 58, 40, 96);
            botCol = Color.argb(240, 38, 25, 68);
            rim = Color.argb(120, 192, 132, 252);
        } else if (isDark) {
            topCol = amoled ? Color.argb(240, 30, 32, 42) : Color.argb(240, 44, 52, 72);
            botCol = amoled ? Color.argb(245, 18, 20, 28) : Color.argb(245, 29, 35, 52);
            rim = withAlpha(lighten(accentColor, 0.35f), 74);
        } else {
            topCol = Color.argb(255, 255, 255, 255);
            botCol = Color.argb(252, 242, 246, 253);
            rim = Color.argb(30, 15, 23, 42);
        }
        GradientDrawable gd = new GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            new int[]{ topCol, botCol }
        );
        gd.setCornerRadius(r);
        gd.setStroke(1, rim);
        return gd;
    }

    /**
     * Soft horizontal gradient divider that fades gracefully at left/right edges.
     */
    public static Drawable insetHairlineDivider(boolean isDark) {
        int mid = isDark ? Color.argb(46, 255, 255, 255) : Color.argb(30, 15, 23, 42);
        return new GradientDrawable(
            GradientDrawable.Orientation.LEFT_RIGHT,
            new int[]{ Color.TRANSPARENT, mid, mid, Color.TRANSPARENT }
        );
    }

    /**
     * Circular or rounded-square tinted icon pod for choice sheets and cards.
     */
    public static Drawable iconPod(Context ctx, int tintColor, boolean isDark, int radiusDp) {
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(withAlpha(tintColor, isDark ? 42 : 24));
        gd.setCornerRadius(dp(ctx, radiusDp));
        gd.setStroke(1, withAlpha(tintColor, isDark ? 68 : 42));
        return gd;
    }

    public static void applyDisplayTitle(TextView tv) {
        if (tv == null) return;
        tv.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        if (Build.VERSION.SDK_INT >= 21) {
            tv.setLetterSpacing(-0.022f);
        }
    }

    public static void applyBodyLabel(TextView tv, boolean medium) {
        if (tv == null) return;
        tv.setTypeface(Typeface.create(medium ? "sans-serif-medium" : "sans-serif", Typeface.NORMAL));
        if (Build.VERSION.SDK_INT >= 21) {
            tv.setLetterSpacing(-0.006f);
        }
    }

    /**
     * Interruptible spring press-scale + subtle alpha micro-interaction (never consumes clicks).
     */
    public static void attachPremiumPress(final View target) {
        if (target == null) return;
        target.setOnTouchListener((v, ev) -> {
            int act = ev.getActionMasked();
            if (act == MotionEvent.ACTION_DOWN) {
                v.animate().cancel();
                v.animate()
                    .scaleX(0.955f)
                    .scaleY(0.955f)
                    .alpha(0.88f)
                    .setDuration(85L)
                    .setInterpolator(new DecelerateInterpolator(1.8f))
                    .start();
            } else if (act == MotionEvent.ACTION_UP || act == MotionEvent.ACTION_CANCEL) {
                v.animate().cancel();
                v.animate()
                    .scaleX(1f)
                    .scaleY(1f)
                    .alpha(1f)
                    .setDuration(240L)
                    .setInterpolator(new OvershootInterpolator(1.2f))
                    .start();
            }
            return false;
        });
    }

    public static void applyColoredElevation(View v, Context ctx, int elevDp, int glowColor) {
        if (v == null || Build.VERSION.SDK_INT < 21) return;
        v.setElevation(dp(ctx, elevDp));
        if (Build.VERSION.SDK_INT >= 28 && glowColor != 0) {
            try {
                v.setOutlineAmbientShadowColor(withAlpha(glowColor, Math.min(180, Color.alpha(glowColor))));
                v.setOutlineSpotShadowColor(glowColor);
            } catch (Throwable ignored) {}
        }
    }
}
