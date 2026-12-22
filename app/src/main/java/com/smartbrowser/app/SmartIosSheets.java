package com.smartbrowser.app;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.function.IntConsumer;

/**
 * Modular iOS Liquid Glass Sheet Popups (Confirm, Choice, Form) (v1.0.73 Step 4).
 */
public final class SmartIosSheets {
    private SmartIosSheets() {}

    public interface SheetFactory {
        Dialog createSheet(boolean isDark, String title, String doneLabel, LinearLayout[] bodyRef);
    }

    public static int dp(Context ctx, int value) {
        return Math.round(value * ctx.getResources().getDisplayMetrics().density);
    }

    public static GradientDrawable roundBg(Context ctx, int fillColor, int radiusDp, int strokeColor, int strokeDp) {
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(fillColor);
        gd.setCornerRadius(dp(ctx, radiusDp));
        if (strokeDp > 0) {
            gd.setStroke(dp(ctx, strokeDp), strokeColor);
        }
        return gd;
    }

    public static void showConfirm(
            final Activity act, final boolean isDark, final int accentColor,
            final SheetFactory factory,
            final String title, final String message,
            final String posText, final String negText, final boolean destructive,
            final Runnable onPos, final Runnable onNeg) {
        if (act == null || factory == null) return;
        try {
            final LinearLayout[] bodyRef = new LinearLayout[1];
            final Dialog dlg = factory.createSheet(isDark, title, null, bodyRef);
            final LinearLayout body = bodyRef[0];
            final int ink2 = isDark ? Color.parseColor("#CBD5E1") : Color.parseColor("#334155");
            final int acc = destructive ? Color.parseColor("#EF4444") : accentColor;
            final boolean[] handled = new boolean[]{ false };

            if (message != null && !message.isEmpty()) {
                TextView msgTv = new TextView(act);
                msgTv.setText(message);
                msgTv.setTextColor(ink2);
                msgTv.setTextSize(14f);
                msgTv.setLineSpacing(dp(act, 3), 1.0f);
                LinearLayout.LayoutParams mlp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                mlp.bottomMargin = dp(act, 16);
                body.addView(msgTv, mlp);
            }

            LinearLayout btnRow = new LinearLayout(act);
            btnRow.setOrientation(LinearLayout.HORIZONTAL);
            if (negText != null && !negText.isEmpty()) {
                TextView negBtn = new TextView(act);
                negBtn.setText(negText);
                negBtn.setTextColor(isDark ? Color.parseColor("#E2E8F0") : Color.parseColor("#1E293B"));
                negBtn.setTextSize(14.5f);
                negBtn.setTypeface(null, Typeface.BOLD);
                negBtn.setGravity(Gravity.CENTER);
                negBtn.setPadding(dp(act, 14), dp(act, 12), dp(act, 14), dp(act, 12));
                negBtn.setBackground(roundBg(act, isDark ? Color.argb(34, 255, 255, 255) : Color.argb(18, 15, 23, 42), 14, 0, 0));
                negBtn.setOnClickListener(v -> {
                    handled[0] = true;
                    dlg.dismiss();
                    if (onNeg != null) onNeg.run();
                });
                LinearLayout.LayoutParams nlp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                nlp.rightMargin = dp(act, 10);
                btnRow.addView(negBtn, nlp);
            }

            TextView posBtn = new TextView(act);
            posBtn.setText(posText != null ? posText : "OK");
            posBtn.setTextColor(Color.WHITE);
            posBtn.setTextSize(14.5f);
            posBtn.setTypeface(null, Typeface.BOLD);
            posBtn.setGravity(Gravity.CENTER);
            posBtn.setPadding(dp(act, 14), dp(act, 12), dp(act, 14), dp(act, 12));
            posBtn.setBackground(roundBg(act, acc, 14, 0, 0));
            posBtn.setOnClickListener(v -> {
                handled[0] = true;
                dlg.dismiss();
                if (onPos != null) onPos.run();
            });
            btnRow.addView(posBtn, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            body.addView(btnRow);

            dlg.setOnDismissListener(d -> {
                if (!handled[0] && onNeg != null) onNeg.run();
            });
            dlg.show();
        } catch (Throwable t) {
            Log.w("SmartIosSheets", "showConfirm failed", t);
            if (onNeg != null) onNeg.run();
        }
    }

    public static void showChoice(
            final Activity act, final boolean isDark, final int accentColor,
            final SheetFactory factory,
            final String title, final String[] options, final String[] iconNames, final IntConsumer onPick) {
        if (act == null || factory == null || options == null) return;
        try {
            final LinearLayout[] bodyRef = new LinearLayout[1];
            final Dialog dlg = factory.createSheet(isDark, title, "Cancel", bodyRef);
            final LinearLayout body = bodyRef[0];
            final int ink1 = isDark ? Color.WHITE : Color.parseColor("#0F172A");
            final int cardBg = isDark ? Color.argb(30, 255, 255, 255) : Color.argb(14, 15, 23, 42);

            for (int i = 0; i < options.length; i++) {
                final int idx = i;
                LinearLayout row = new LinearLayout(act);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setGravity(Gravity.CENTER_VERTICAL);
                row.setBackground(roundBg(act, cardBg, 15, 0, 0));
                row.setPadding(dp(act, 14), dp(act, 13), dp(act, 14), dp(act, 13));
                if (iconNames != null && idx < iconNames.length && iconNames[idx] != null) {
                    boolean isDest = "close".equals(iconNames[idx]) || "trash".equals(iconNames[idx]);
                    int icCol = isDest ? Color.parseColor("#EF4444") : accentColor;
                    NativeLineIconView iv = new NativeLineIconView(act, iconNames[idx], icCol, 1.9f);
                    LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(dp(act, 19), dp(act, 19));
                    ilp.rightMargin = dp(act, 12);
                    row.addView(iv, ilp);
                }
                TextView tv = new TextView(act);
                tv.setText(options[idx]);
                tv.setTextColor(ink1);
                tv.setTextSize(14.5f);
                tv.setTypeface(null, Typeface.BOLD);
                row.addView(tv, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                row.setOnClickListener(v -> {
                    dlg.dismiss();
                    if (onPick != null) onPick.accept(idx);
                });
                LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                rlp.bottomMargin = dp(act, 9);
                body.addView(row, rlp);
            }
            dlg.show();
        } catch (Throwable ignored) {}
    }

    public static void showForm(
            final Activity act, final boolean isDark, final int accentColor,
            final SheetFactory factory,
            final String title, final View contentView, final String posText, final String negText, final Runnable onPos) {
        if (act == null || factory == null) return;
        try {
            final LinearLayout[] bodyRef = new LinearLayout[1];
            final Dialog dlg = factory.createSheet(isDark, title, null, bodyRef);
            final LinearLayout body = bodyRef[0];

            if (contentView != null) {
                if (contentView.getParent() instanceof ViewGroup) {
                    ((ViewGroup) contentView.getParent()).removeView(contentView);
                }
                LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                clp.bottomMargin = dp(act, 14);
                body.addView(contentView, clp);
            }

            LinearLayout btnRow = new LinearLayout(act);
            btnRow.setOrientation(LinearLayout.HORIZONTAL);
            TextView negBtn = new TextView(act);
            negBtn.setText(negText != null ? negText : "Cancel");
            negBtn.setTextColor(isDark ? Color.parseColor("#E2E8F0") : Color.parseColor("#1E293B"));
            negBtn.setTextSize(14.5f);
            negBtn.setTypeface(null, Typeface.BOLD);
            negBtn.setGravity(Gravity.CENTER);
            negBtn.setPadding(dp(act, 14), dp(act, 12), dp(act, 14), dp(act, 12));
            negBtn.setBackground(roundBg(act, isDark ? Color.argb(34, 255, 255, 255) : Color.argb(18, 15, 23, 42), 14, 0, 0));
            negBtn.setOnClickListener(v -> dlg.dismiss());
            LinearLayout.LayoutParams nlp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            nlp.rightMargin = dp(act, 10);
            btnRow.addView(negBtn, nlp);

            TextView posBtn = new TextView(act);
            posBtn.setText(posText != null ? posText : "Save");
            posBtn.setTextColor(Color.WHITE);
            posBtn.setTextSize(14.5f);
            posBtn.setTypeface(null, Typeface.BOLD);
            posBtn.setGravity(Gravity.CENTER);
            posBtn.setPadding(dp(act, 14), dp(act, 12), dp(act, 14), dp(act, 12));
            posBtn.setBackground(roundBg(act, accentColor, 14, 0, 0));
            posBtn.setOnClickListener(v -> {
                dlg.dismiss();
                if (onPos != null) onPos.run();
            });
            btnRow.addView(posBtn, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            body.addView(btnRow);
            dlg.show();
        } catch (Throwable ignored) {}
    }
}
