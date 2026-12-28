package com.smartbrowser.app;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.animation.OvershootInterpolator;
import android.view.animation.PathInterpolator;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/** iOS-style home page motion and the Dynamic Island pill. */
final class SmartHomeMotion {
    private SmartHomeMotion() {}

    private static int dp(View v, float d) {
        return Math.round(d * v.getResources().getDisplayMetrics().density);
    }

    static View island(Context c) {
        FrameLayout slot = new FrameLayout(c);
        TextView pill = new TextView(c);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.BLACK);
        bg.setCornerRadius(dp(slot, 24));
        pill.setBackground(bg);
        pill.setTextColor(Color.WHITE);
        pill.setTextSize(11f);
        pill.setGravity(Gravity.CENTER);
        pill.setSingleLine(true);
        pill.setText("\u25CF");
        slot.addView(pill, new FrameLayout.LayoutParams(dp(slot, 114), dp(slot, 33), Gravity.CENTER_HORIZONTAL));
        pill.setOnClickListener(v -> {
            boolean open = pill.getTag() == null;
            pill.setTag(open ? Boolean.TRUE : null);
            pill.setText(open ? "\u25CF  Smart Browser" : "\u25CF");
            ValueAnimator a = ValueAnimator.ofInt(pill.getWidth(), dp(slot, open ? 248 : 114));
            a.setDuration(360);
            a.setInterpolator(new OvershootInterpolator(1.05f));
            a.addUpdateListener(x -> {
                pill.getLayoutParams().width = (int) x.getAnimatedValue();
                pill.requestLayout();
            });
            a.start();
        });
        return slot;
    }

    /** Staggered spring rise of every visible home block. */
    static void entrance(ViewGroup column) {
        if (column == null || !ValueAnimator.areAnimatorsEnabled()) return;
        int order = 0;
        for (int i = 0; i < column.getChildCount(); i++) {
            View v = column.getChildAt(i);
            if (v.getVisibility() != View.VISIBLE) continue;
            v.animate().cancel();
            v.setAlpha(0f);
            v.setTranslationY(dp(v, 28));
            v.animate().alpha(1f).translationY(0f)
                    .setStartDelay(Math.min(order++, 6) * 45L)
                    .setDuration(520)
                    .setInterpolator(new PathInterpolator(0.22f, 1f, 0.36f, 1f))
                    .start();
        }
    }

    /** Dock shrinks on scroll down and springs back on scroll up. */
    static void dock(View dock, boolean small) {
        if (dock == null || small == Boolean.TRUE.equals(dock.getTag())) return;
        dock.setTag(small);
        dock.setPivotX(dock.getWidth() / 2f);
        dock.setPivotY(dock.getHeight());
        dock.animate().scaleX(small ? 0.92f : 1f).scaleY(small ? 0.88f : 1f)
                .setDuration(280).setInterpolator(new OvershootInterpolator(0.9f)).start();
    }

    /** Five Quick Pages per screen width; the rest stay reachable by swiping. */
    static void fiveColumns(LinearLayout row) {
        row.post(() -> {
            ViewParent p = row.getParent();
            if (!(p instanceof View)) return;
            int w = (((View) p).getWidth() - row.getPaddingLeft() - row.getPaddingRight()) / 5;
            if (w <= 0) return;
            for (int i = 0; i < row.getChildCount(); i++) {
                View child = row.getChildAt(i);
                LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) child.getLayoutParams();
                lp.width = w;
                lp.leftMargin = 0;
                lp.rightMargin = 0;
                child.setLayoutParams(lp);
            }
        });
    }
}
