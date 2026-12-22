package com.smartbrowser.app;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.function.IntConsumer;

/**
 * Premium Optical Liquid Glass Sheet Popups (Confirm, Choice, Form).
 * Uses SmartPremiumDesign for gradient CTAs, optical glass secondary pills,
 * tinted icon pods, refined typography, and tactile spring press feedback.
 */
public final class SmartIosSheets {
    private SmartIosSheets() {}

    public interface SheetFactory {
        Dialog createSheet(boolean isDark, String title, String doneLabel, LinearLayout[] bodyRef);
    }

    public static int dp(Context ctx, int value) {
        return SmartPremiumDesign.dp(ctx, value);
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

    private static void stylePrimaryCta(Context ctx, TextView btn, int accentColor, String label) {
        btn.setText(label);
        btn.setTextColor(Color.WHITE);
        btn.setTextSize(14.5f);
        SmartPremiumDesign.applyBodyLabel(btn, true);
        btn.setGravity(Gravity.CENTER);
        btn.setPadding(dp(ctx, 16), dp(ctx, 13), dp(ctx, 16), dp(ctx, 13));
        btn.setBackground(SmartPremiumDesign.accentPill(ctx, accentColor, 16));
        SmartPremiumDesign.applyColoredElevation(btn, ctx, 5, SmartPremiumDesign.withAlpha(accentColor, 110));
        SmartPremiumDesign.attachPremiumPress(btn);
    }

    private static void styleSecondaryCta(Context ctx, TextView btn, boolean isDark, int accentColor, String label) {
        btn.setText(label);
        btn.setTextColor(isDark ? Color.parseColor("#E8EEF7") : Color.parseColor("#1E293B"));
        btn.setTextSize(14.5f);
        SmartPremiumDesign.applyBodyLabel(btn, true);
        btn.setGravity(Gravity.CENTER);
        btn.setPadding(dp(ctx, 16), dp(ctx, 13), dp(ctx, 16), dp(ctx, 13));
        btn.setBackground(SmartPremiumDesign.glassPill(ctx, isDark, 16, accentColor));
        SmartPremiumDesign.attachPremiumPress(btn);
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
                msgTv.setTextSize(14.2f);
                SmartPremiumDesign.applyBodyLabel(msgTv, false);
                msgTv.setLineSpacing(dp(act, 4), 1.04f);
                LinearLayout.LayoutParams mlp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                mlp.bottomMargin = dp(act, 18);
                body.addView(msgTv, mlp);
            }

            LinearLayout btnRow = new LinearLayout(act);
            btnRow.setOrientation(LinearLayout.HORIZONTAL);
            if (negText != null && !negText.isEmpty()) {
                TextView negBtn = new TextView(act);
                styleSecondaryCta(act, negBtn, isDark, accentColor, negText);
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
            stylePrimaryCta(act, posBtn, acc, posText != null ? posText : "OK");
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
            final int ink1 = isDark ? Color.parseColor("#F8FAFC") : Color.parseColor("#0F172A");

            for (int i = 0; i < options.length; i++) {
                final int idx = i;
                LinearLayout row = new LinearLayout(act);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setGravity(Gravity.CENTER_VERTICAL);
                row.setBackground(SmartPremiumDesign.innerCard(act, isDark, false, 16));
                row.setPadding(dp(act, 12), dp(act, 11), dp(act, 14), dp(act, 11));
                if (iconNames != null && idx < iconNames.length && iconNames[idx] != null) {
                    boolean isDest = "close".equals(iconNames[idx]) || "trash".equals(iconNames[idx]);
                    int icCol = isDest ? Color.parseColor("#EF4444") : accentColor;
                    FrameLayout pod = new FrameLayout(act);
                    pod.setBackground(SmartPremiumDesign.iconPod(act, icCol, isDark, 11));
                    NativeLineIconView iv = new NativeLineIconView(act, iconNames[idx], icCol, 1.9f);
                    FrameLayout.LayoutParams ilp = new FrameLayout.LayoutParams(dp(act, 17), dp(act, 17), Gravity.CENTER);
                    pod.addView(iv, ilp);
                    LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(dp(act, 34), dp(act, 34));
                    plp.rightMargin = dp(act, 12);
                    row.addView(pod, plp);
                }
                TextView tv = new TextView(act);
                tv.setText(options[idx]);
                tv.setTextColor(ink1);
                tv.setTextSize(14.5f);
                SmartPremiumDesign.applyBodyLabel(tv, true);
                row.addView(tv, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

                NativeLineIconView chev = new NativeLineIconView(
                    act, "fwd",
                    isDark ? Color.argb(120, 203, 213, 225) : Color.argb(120, 71, 85, 105),
                    1.7f
                );
                row.addView(chev, new LinearLayout.LayoutParams(dp(act, 14), dp(act, 14)));

                SmartPremiumDesign.attachPremiumPress(row);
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
                clp.bottomMargin = dp(act, 16);
                body.addView(contentView, clp);
            }

            LinearLayout btnRow = new LinearLayout(act);
            btnRow.setOrientation(LinearLayout.HORIZONTAL);
            TextView negBtn = new TextView(act);
            styleSecondaryCta(act, negBtn, isDark, accentColor, negText != null ? negText : "Cancel");
            negBtn.setOnClickListener(v -> dlg.dismiss());
            LinearLayout.LayoutParams nlp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            nlp.rightMargin = dp(act, 10);
            btnRow.addView(negBtn, nlp);

            TextView posBtn = new TextView(act);
            stylePrimaryCta(act, posBtn, accentColor, posText != null ? posText : "Save");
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
