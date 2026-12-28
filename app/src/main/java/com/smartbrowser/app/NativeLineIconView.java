package com.smartbrowser.app;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.view.View;

public class NativeLineIconView extends View {
    final String kind;
    final android.graphics.Paint p = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);
    final android.graphics.Paint fillP = new android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG);

    public NativeLineIconView(android.content.Context ctx, String kind, int color, float strokeDp) {
        super(ctx);
        this.kind = kind;
        p.setColor(color);
        p.setStyle(android.graphics.Paint.Style.STROKE);
        p.setStrokeWidth(Math.max(2f, strokeDp * getResources().getDisplayMetrics().density));
        p.setStrokeCap(android.graphics.Paint.Cap.ROUND);
        p.setStrokeJoin(android.graphics.Paint.Join.ROUND);
        fillP.setColor(color);
        fillP.setStyle(android.graphics.Paint.Style.FILL);
    }

    @Override
    protected void onDraw(android.graphics.Canvas c) {
        super.onDraw(c);
        float w = getWidth(), h = getHeight();
        float s = Math.min(w, h) / 24f;
        float ox = (w - 24f * s) * 0.5f;
        float oy = (h - 24f * s) * 0.5f;
        c.save();
        c.translate(ox, oy);
        android.graphics.Path path = new android.graphics.Path();
        switch (kind) {
            case "plus":
                c.drawLine(12*s, 5*s, 12*s, 19*s, p);
                c.drawLine(5*s, 12*s, 19*s, 12*s, p);
                break;
            case "shield":
                path.moveTo(12*s, 3*s);
                path.lineTo(19*s, 6*s);
                path.lineTo(19*s, 12*s);
                path.cubicTo(19*s, 16.5f*s, 16*s, 19.6f*s, 12*s, 21*s);
                path.cubicTo(8*s, 19.6f*s, 5*s, 16.5f*s, 5*s, 12*s);
                path.lineTo(5*s, 6*s);
                path.close();
                c.drawPath(path, p);
                break;
            case "bookmark":
                path.moveTo(7*s, 4*s);
                path.lineTo(17*s, 4*s);
                path.lineTo(17*s, 20*s);
                path.lineTo(12*s, 16*s);
                path.lineTo(7*s, 20*s);
                path.close();
                c.drawPath(path, p);
                break;
            case "clock":
                c.drawCircle(12*s, 12*s, 8.5f*s, p);
                c.drawLine(12*s, 7.5f*s, 12*s, 12*s, p);
                c.drawLine(12*s, 12*s, 15.2f*s, 14*s, p);
                break;
            case "download":
                // v150: Modern rounded-tray download icon with crisp arrow & chevron
                p.setStrokeCap(android.graphics.Paint.Cap.ROUND);
                p.setStrokeJoin(android.graphics.Paint.Join.ROUND);
                c.drawLine(12*s, 3.8f*s, 12*s, 14.5f*s, p);
                path.moveTo(7.2f*s, 10.2f*s);
                path.lineTo(12*s, 15.0f*s);
                path.lineTo(16.8f*s, 10.2f*s);
                c.drawPath(path, p);
                path.reset();
                path.moveTo(4.2f*s, 15.0f*s);
                path.lineTo(4.2f*s, 17.8f*s);
                path.quadTo(4.2f*s, 20.0f*s, 6.4f*s, 20.0f*s);
                path.lineTo(17.6f*s, 20.0f*s);
                path.quadTo(19.8f*s, 20.0f*s, 19.8f*s, 17.8f*s);
                path.lineTo(19.8f*s, 15.0f*s);
                c.drawPath(path, p);
                break;
            case "more": {
                c.drawCircle(12f * s, 5.5f * s, 1.55f * s, fillP);
                c.drawCircle(12f * s, 12f * s, 1.55f * s, fillP);
                c.drawCircle(12f * s, 18.5f * s, 1.55f * s, fillP);
                break;
            }
            case "audio_wave": {
                c.drawLine(4.5f * s, 10.0f * s, 4.5f * s, 14.0f * s, p);
                c.drawLine(8.2f * s, 7.0f * s, 8.2f * s, 17.0f * s, p);
                c.drawLine(12.0f * s, 4.5f * s, 12.0f * s, 19.5f * s, p);
                c.drawLine(15.8f * s, 7.5f * s, 15.8f * s, 16.5f * s, p);
                c.drawLine(19.5f * s, 10.0f * s, 19.5f * s, 14.0f * s, p);
                break;
            }
            case "more_h": {
                c.drawCircle(6.0f * s, 12f * s, 1.45f * s, fillP);
                c.drawCircle(12.0f * s, 12f * s, 1.45f * s, fillP);
                c.drawCircle(18.0f * s, 12f * s, 1.45f * s, fillP);
                break;
            }
            case "video_cam": {
                c.drawRoundRect(new android.graphics.RectF(3.2f * s, 6.2f * s, 15.2f * s, 17.8f * s), 2.4f * s, 2.4f * s, p);
                android.graphics.Path vp = new android.graphics.Path();
                vp.moveTo(15.4f * s, 10.2f * s);
                vp.lineTo(20.6f * s, 7.2f * s);
                vp.lineTo(20.6f * s, 16.8f * s);
                vp.lineTo(15.4f * s, 13.8f * s);
                vp.close();
                c.drawPath(vp, p);
                break;
            }
            case "grid": {
                c.drawRoundRect(new android.graphics.RectF(4f*s, 4f*s, 10.5f*s, 10.5f*s), 2f*s, 2f*s, p);
                c.drawRoundRect(new android.graphics.RectF(13.5f*s, 4f*s, 20f*s, 10.5f*s), 2f*s, 2f*s, p);
                c.drawRoundRect(new android.graphics.RectF(4f*s, 13.5f*s, 10.5f*s, 20f*s), 2f*s, 2f*s, p);
                c.drawRoundRect(new android.graphics.RectF(13.5f*s, 13.5f*s, 20f*s, 20f*s), 2f*s, 2f*s, p);
                break;
            }
            case "list": {
                c.drawLine(8f*s, 7f*s, 20f*s, 7f*s, p);
                c.drawLine(8f*s, 12f*s, 20f*s, 12f*s, p);
                c.drawLine(8f*s, 17f*s, 20f*s, 17f*s, p);
                c.drawCircle(4.8f*s, 7f*s, 0.9f*s, fillP);
                c.drawCircle(4.8f*s, 12f*s, 0.9f*s, fillP);
                c.drawCircle(4.8f*s, 17f*s, 0.9f*s, fillP);
                break;
            }
            case "storage": {
                // Clean vector hard-drive / storage icon
                android.graphics.RectF drv = new android.graphics.RectF(s * 3f, s * 13.2f, s * 21f, s * 19.8f);
                c.drawRoundRect(drv, s * 2.2f, s * 2.2f, p);
                android.graphics.Path topP = new android.graphics.Path();
                topP.moveTo(s * 3.4f, s * 14.0f);
                topP.lineTo(s * 6.0f, s * 5.8f);
                topP.lineTo(s * 18.0f, s * 5.8f);
                topP.lineTo(s * 20.6f, s * 14.0f);
                c.drawPath(topP, p);
                c.drawLine(s * 6.5f, s * 16.5f, s * 9.5f, s * 16.5f, p);
                c.drawCircle(s * 17.4f, s * 16.5f, s * 0.9f, p);
                break;
            }
            case "lens": {
                // iOS 26 Visual Search / Lens viewfinder icon (4 rounded corners + center circle)
                float r = 2.6f * s;
                // Top-left corner
                path.moveTo(4.2f*s, 8.6f*s);
                path.lineTo(4.2f*s, 4.2f*s + r);
                path.quadTo(4.2f*s, 4.2f*s, 4.2f*s + r, 4.2f*s);
                path.lineTo(8.6f*s, 4.2f*s);
                // Top-right corner
                path.moveTo(15.4f*s, 4.2f*s);
                path.lineTo(19.8f*s - r, 4.2f*s);
                path.quadTo(19.8f*s, 4.2f*s, 19.8f*s, 4.2f*s + r);
                path.lineTo(19.8f*s, 8.6f*s);
                // Bottom-right corner
                path.moveTo(19.8f*s, 15.4f*s);
                path.lineTo(19.8f*s, 19.8f*s - r);
                path.quadTo(19.8f*s, 19.8f*s, 19.8f*s - r, 19.8f*s);
                path.lineTo(15.4f*s, 19.8f*s);
                // Bottom-left corner
                path.moveTo(8.6f*s, 19.8f*s);
                path.lineTo(4.2f*s + r, 19.8f*s);
                path.quadTo(4.2f*s, 19.8f*s, 4.2f*s, 19.8f*s - r);
                path.lineTo(4.2f*s, 15.4f*s);
                c.drawPath(path, p);
                c.drawCircle(12f*s, 12f*s, 3.1f*s, p);
                break;
            }
            case "qr":
                // v151: Clean vector QR code scanner icon
                c.drawRoundRect(new android.graphics.RectF(4f*s, 4f*s, 9.8f*s, 9.8f*s), 1.4f*s, 1.4f*s, p);
                c.drawRoundRect(new android.graphics.RectF(14.2f*s, 4f*s, 20f*s, 9.8f*s), 1.4f*s, 1.4f*s, p);
                c.drawRoundRect(new android.graphics.RectF(4f*s, 14.2f*s, 9.8f*s, 20f*s), 1.4f*s, 1.4f*s, p);
                c.drawRect(new android.graphics.RectF(14.5f*s, 14.5f*s, 16.8f*s, 16.8f*s), fillP);
                c.drawRect(new android.graphics.RectF(17.8f*s, 17.8f*s, 20.2f*s, 20.2f*s), fillP);
                c.drawLine(14.5f*s, 19.6f*s, 16.8f*s, 19.6f*s, p);
                c.drawLine(19.4f*s, 14.5f*s, 19.4f*s, 16.8f*s, p);
                break;
            case "compass":
                c.drawCircle(12*s, 12*s, 8.5f*s, p);
                path.moveTo(15.8f*s, 8.2f*s);
                path.lineTo(13.8f*s, 13.8f*s);
                path.lineTo(8.2f*s, 15.8f*s);
                path.lineTo(10.2f*s, 10.2f*s);
                path.close();
                c.drawPath(path, fillP);
                break;
            case "search":
                c.drawCircle(11*s, 11*s, 6.5f*s, p);
                c.drawLine(16*s, 16*s, 20*s, 20*s, p);
                break;
            case "book":
                c.drawRect(4*s, 6*s, 11.5f*s, 18.5f*s, p);
                c.drawRect(12.5f*s, 6*s, 20*s, 18.5f*s, p);
                break;
            case "monitor":
                c.drawRoundRect(new android.graphics.RectF(3.5f*s, 4.5f*s, 20.5f*s, 15.5f*s), 2f*s, 2f*s, p);
                c.drawLine(12*s, 15.5f*s, 12*s, 19.5f*s, p);
                c.drawLine(8*s, 19.5f*s, 16*s, 19.5f*s, p);
                break;
            case "moon":
                path.moveTo(19.5f*s, 13.5f*s);
                path.cubicTo(18.2f*s, 17.6f*s, 14.3f*s, 20.5f*s, 10f*s, 20*s);
                path.cubicTo(5.6f*s, 19.5f*s, 2.8f*s, 15.6f*s, 3.5f*s, 11.2f*s);
                path.cubicTo(4.1f*s, 7.2f*s, 7.4f*s, 4.2f*s, 11.4f*s, 4*s);
                path.cubicTo(9.4f*s, 7.4f*s, 10.4f*s, 11.8f*s, 13.8f*s, 13.7f*s);
                path.cubicTo(15.6f*s, 14.7f*s, 17.7f*s, 14.6f*s, 19.5f*s, 13.5f*s);
                path.close();
                c.drawPath(path, p);
                break;
            case "bolt":
                path.moveTo(13*s, 3*s);
                path.lineTo(5*s, 13.5f*s);
                path.lineTo(11.5f*s, 13.5f*s);
                path.lineTo(10.5f*s, 21*s);
                path.lineTo(19*s, 10.5f*s);
                path.lineTo(12.5f*s, 10.5f*s);
                path.close();
                c.drawPath(path, p);
                break;
            case "image":
                c.drawRoundRect(new android.graphics.RectF(3.5f*s, 4*s, 20.5f*s, 20*s), 3f*s, 3f*s, p);
                c.drawCircle(8.5f*s, 9*s, 1.5f*s, fillP);
                path.moveTo(4.5f*s, 19*s);
                path.lineTo(14.5f*s, 10.5f*s);
                path.lineTo(20*s, 16*s);
                c.drawPath(path, p);
                break;
            case "trash":
                c.drawLine(4*s, 6.5f*s, 20*s, 6.5f*s, p);
                c.drawLine(9*s, 4*s, 15*s, 4*s, p);
                c.drawLine(6.5f*s, 6.5f*s, 7.5f*s, 19.5f*s, p);
                c.drawLine(17.5f*s, 6.5f*s, 16.5f*s, 19.5f*s, p);
                c.drawLine(7.5f*s, 19.5f*s, 16.5f*s, 19.5f*s, p);
                break;
            case "gear":
                c.drawCircle(12*s, 12*s, 3.4f*s, p);
                c.drawCircle(12*s, 12*s, 7.2f*s, p);
                for (int a = 0; a < 360; a += 45) {
                    double rad = Math.toRadians(a);
                    float x1 = (float)(12 + 7.2 * Math.cos(rad)) * s;
                    float y1 = (float)(12 + 7.2 * Math.sin(rad)) * s;
                    float x2 = (float)(12 + 9.4 * Math.cos(rad)) * s;
                    float y2 = (float)(12 + 9.4 * Math.sin(rad)) * s;
                    c.drawLine(x1, y1, x2, y2, p);
                }
                break;
            case "close":
                c.drawLine(7*s, 7*s, 17*s, 17*s, p);
                c.drawLine(17*s, 7*s, 7*s, 17*s, p);
                break;
            case "globe":
                c.drawCircle(12*s, 12*s, 8.5f*s, p);
                c.drawLine(3.5f*s, 12*s, 20.5f*s, 12*s, p);
                c.drawOval(new android.graphics.RectF(8.5f*s, 3.5f*s, 15.5f*s, 20.5f*s), p);
                break;
            case "link":
                c.save();
                c.rotate(-45f, 12*s, 12*s);
                c.drawRoundRect(new android.graphics.RectF(4*s, 8.8f*s, 13.5f*s, 15.2f*s), 3.2f*s, 3.2f*s, p);
                c.drawRoundRect(new android.graphics.RectF(10.5f*s, 8.8f*s, 20*s, 15.2f*s), 3.2f*s, 3.2f*s, p);
                c.restore();
                break;
            case "shield_globe":
                path.moveTo(12*s, 3*s);
                path.lineTo(19.5f*s, 6*s);
                path.lineTo(19.5f*s, 11.8f*s);
                path.cubicTo(19.5f*s, 16.4f*s, 16.2f*s, 19.8f*s, 12*s, 21.2f*s);
                path.cubicTo(7.8f*s, 19.8f*s, 4.5f*s, 16.4f*s, 4.5f*s, 11.8f*s);
                path.lineTo(4.5f*s, 6*s);
                path.close();
                c.drawPath(path, p);
                c.drawCircle(12*s, 11.8f*s, 4.2f*s, p);
                c.drawLine(7.8f*s, 11.8f*s, 16.2f*s, 11.8f*s, p);
                c.drawOval(new android.graphics.RectF(10.1f*s, 7.6f*s, 13.9f*s, 16.0f*s), p);
                break;
            case "back":
                c.drawLine(15*s, 5.5f*s, 8.5f*s, 12*s, p);
                c.drawLine(8.5f*s, 12*s, 15*s, 18.5f*s, p);
                break;
            case "fwd":
                c.drawLine(9*s, 5.5f*s, 15.5f*s, 12*s, p);
                c.drawLine(15.5f*s, 12*s, 9*s, 18.5f*s, p);
                break;
            case "share":
                c.drawLine(12*s, 3.5f*s, 12*s, 14.5f*s, p);
                c.drawLine(8.5f*s, 7*s, 12*s, 3.5f*s, p);
                c.drawLine(15.5f*s, 7*s, 12*s, 3.5f*s, p);
                path.moveTo(6*s, 11*s);
                path.lineTo(6*s, 19.5f*s);
                path.lineTo(18*s, 19.5f*s);
                path.lineTo(18*s, 11*s);
                c.drawPath(path, p);
                break;
            case "home":
                path.moveTo(4.5f*s, 11.5f*s);
                path.lineTo(12*s, 4.5f*s);
                path.lineTo(19.5f*s, 11.5f*s);
                c.drawPath(path, p);
                path.reset();
                path.moveTo(6.5f*s, 10.5f*s);
                path.lineTo(6.5f*s, 19.5f*s);
                path.lineTo(17.5f*s, 19.5f*s);
                path.lineTo(17.5f*s, 10.5f*s);
                c.drawPath(path, p);
                break;
            case "dots_v":
                fillP.setColor(p.getColor());
                c.drawCircle(12f*s, 5.5f*s, 1.8f*s, fillP);
                c.drawCircle(12f*s, 12f*s, 1.8f*s, fillP);
                c.drawCircle(12f*s, 18.5f*s, 1.8f*s, fillP);
                break;
            case "pause":
                fillP.setColor(p.getColor());
                c.drawRoundRect(new android.graphics.RectF(6.5f*s, 5f*s, 10.2f*s, 19f*s), 1.3f*s, 1.3f*s, fillP);
                c.drawRoundRect(new android.graphics.RectF(13.8f*s, 5f*s, 17.5f*s, 19f*s), 1.3f*s, 1.3f*s, fillP);
                break;
            case "home_filled":
                fillP.setColor(p.getColor());
                path.moveTo(12f*s, 3.5f*s);
                path.lineTo(3.5f*s, 10.8f*s);
                path.lineTo(6f*s, 10.8f*s);
                path.lineTo(6f*s, 20f*s);
                path.lineTo(10.2f*s, 20f*s);
                path.lineTo(10.2f*s, 14.5f*s);
                path.lineTo(13.8f*s, 14.5f*s);
                path.lineTo(13.8f*s, 20f*s);
                path.lineTo(18f*s, 20f*s);
                path.lineTo(18f*s, 10.8f*s);
                path.lineTo(20.5f*s, 10.8f*s);
                path.close();
                c.drawPath(path, fillP);
                break;
            case "file_doc":
                c.drawRoundRect(new android.graphics.RectF(5.5f*s, 3.5f*s, 18.5f*s, 20.5f*s), 2f*s, 2f*s, p);
                c.drawLine(8.5f*s, 8.5f*s, 15.5f*s, 8.5f*s, p);
                c.drawLine(8.5f*s, 12.2f*s, 15.5f*s, 12.2f*s, p);
                c.drawLine(8.5f*s, 15.8f*s, 13f*s, 15.8f*s, p);
                break;
            case "file_apk":
                c.drawRoundRect(new android.graphics.RectF(5f*s, 8f*s, 19f*s, 19.5f*s), 2.5f*s, 2.5f*s, p);
                c.drawLine(8.5f*s, 4.5f*s, 10.2f*s, 7.5f*s, p);
                c.drawLine(15.5f*s, 4.5f*s, 13.8f*s, 7.5f*s, p);
                fillP.setColor(p.getColor());
                c.drawCircle(9.5f*s, 12.5f*s, 1.1f*s, fillP);
                c.drawCircle(14.5f*s, 12.5f*s, 1.1f*s, fillP);
                break;
            case "menu":
                c.drawLine(4.5f*s, 7*s, 19.5f*s, 7*s, p);
                c.drawLine(4.5f*s, 12*s, 19.5f*s, 12*s, p);
                c.drawLine(4.5f*s, 17*s, 14.5f*s, 17*s, p);
                break;
            case "reload":
                c.drawArc(new android.graphics.RectF(5*s, 5*s, 19*s, 19*s), 40f, 290f, false, p);
                c.drawLine(16.5f*s, 4.5f*s, 19*s, 8.5f*s, p);
                c.drawLine(15f*s, 8.5f*s, 19*s, 8.5f*s, p);
                break;
            case "swap":
                c.drawLine(12*s, 5*s, 12*s, 19*s, p);
                c.drawLine(8.5f*s, 8.5f*s, 12*s, 5*s, p);
                c.drawLine(15.5f*s, 8.5f*s, 12*s, 5*s, p);
                c.drawLine(8.5f*s, 15.5f*s, 12*s, 19*s, p);
                c.drawLine(15.5f*s, 15.5f*s, 12*s, 19*s, p);
                break;
            case "mic":
                c.drawRoundRect(new android.graphics.RectF(9*s, 3.5f*s, 15*s, 13.5f*s), 3f*s, 3f*s, p);
                c.drawArc(new android.graphics.RectF(6*s, 7*s, 18*s, 16.5f*s), 0f, 180f, false, p);
                c.drawLine(12*s, 16.5f*s, 12*s, 20.5f*s, p);
                c.drawLine(9*s, 20.5f*s, 15*s, 20.5f*s, p);
                break;
            case "tabs_stack":
                c.drawRoundRect(new android.graphics.RectF(4.5f*s, 7.5f*s, 16.5f*s, 19.5f*s), 2.8f*s, 2.8f*s, p);
                path.moveTo(8.5f*s, 7.5f*s);
                path.lineTo(8.5f*s, 5.8f*s);
                path.quadTo(8.5f*s, 4.2f*s, 10.2f*s, 4.2f*s);
                path.lineTo(18.2f*s, 4.2f*s);
                path.quadTo(19.8f*s, 4.2f*s, 19.8f*s, 5.8f*s);
                path.lineTo(19.8f*s, 14.5f*s);
                path.quadTo(19.8f*s, 16f*s, 18.2f*s, 16f*s);
                path.lineTo(16.5f*s, 16f*s);
                c.drawPath(path, p);
                break;
            case "trend_up":
                path.moveTo(3.5f*s, 16.5f*s);
                path.lineTo(9.5f*s, 10.5f*s);
                path.lineTo(13.5f*s, 14.5f*s);
                path.lineTo(20.5f*s, 7.5f*s);
                c.drawPath(path, p);
                c.drawLine(15.5f*s, 7.5f*s, 20.5f*s, 7.5f*s, p);
                c.drawLine(20.5f*s, 7.5f*s, 20.5f*s, 12.5f*s, p);
                break;
            case "sun":
                c.drawCircle(12*s, 12*s, 4.2f*s, p);
                for (int a = 0; a < 360; a += 45) {
                    double rad = Math.toRadians(a);
                    float x1 = (float)(12 + 6.6 * Math.cos(rad)) * s;
                    float y1 = (float)(12 + 6.6 * Math.sin(rad)) * s;
                    float x2 = (float)(12 + 9.2 * Math.cos(rad)) * s;
                    float y2 = (float)(12 + 9.2 * Math.sin(rad)) * s;
                    c.drawLine(x1, y1, x2, y2, p);
                }
                break;
            case "sun_filled":
                c.drawCircle(12*s, 12*s, 4.8f*s, fillP);
                for (int a = 0; a < 360; a += 45) {
                    double rad = Math.toRadians(a);
                    float x1 = (float)(12 + 7.2 * Math.cos(rad)) * s;
                    float y1 = (float)(12 + 7.2 * Math.sin(rad)) * s;
                    float x2 = (float)(12 + 9.8 * Math.cos(rad)) * s;
                    float y2 = (float)(12 + 9.8 * Math.sin(rad)) * s;
                    c.drawLine(x1, y1, x2, y2, p);
                }
                break;
            case "scores_plus":
                c.drawCircle(12*s, 12*s, 8.2f*s, p);
                c.drawLine(12*s, 8.2f*s, 12*s, 15.8f*s, p);
                c.drawLine(8.2f*s, 12*s, 15.8f*s, 12*s, p);
                break;
            case "shield_check":
                path.moveTo(12*s, 2.8f*s);
                path.lineTo(19.5f*s, 5.8f*s);
                path.lineTo(19.5f*s, 12*s);
                path.cubicTo(19.5f*s, 16.8f*s, 16.3f*s, 20f*s, 12*s, 21.4f*s);
                path.cubicTo(7.7f*s, 20f*s, 4.5f*s, 16.8f*s, 4.5f*s, 12*s);
                path.lineTo(4.5f*s, 5.8f*s);
                path.close();
                c.drawPath(path, fillP);
                android.graphics.Paint chkP = new android.graphics.Paint(p);
                chkP.setColor(Color.WHITE);
                chkP.setStrokeWidth(Math.max(2f, 2.2f * s));
                c.drawLine(8.5f*s, 12.2f*s, 11f*s, 14.8f*s, chkP);
                c.drawLine(11f*s, 14.8f*s, 15.8f*s, 9.6f*s, chkP);
                break;
            case "play_filled":
                path.moveTo(8.5f*s, 6.2f*s);
                path.lineTo(18.5f*s, 12*s);
                path.lineTo(8.5f*s, 17.8f*s);
                path.close();
                c.drawPath(path, fillP);
                break;
            case "wave":
                path.moveTo(3.5f*s, 15.5f*s);
                path.cubicTo(7*s, 10*s, 11*s, 6.5f*s, 16*s, 8.5f*s);
                path.cubicTo(13*s, 9.5f*s, 12*s, 12.5f*s, 15.5f*s, 13.5f*s);
                path.cubicTo(17.5f*s, 14f*s, 19.5f*s, 13.5f*s, 20.5f*s, 12.8f*s);
                path.cubicTo(19f*s, 17.2f*s, 14.5f*s, 18.8f*s, 9.5f*s, 18.5f*s);
                path.cubicTo(6.5f*s, 18.3f*s, 4.5f*s, 17f*s, 3.5f*s, 15.5f*s);
                path.close();
                c.drawPath(path, fillP);
                break;
            case "newspaper":
                c.drawRoundRect(new android.graphics.RectF(4*s, 5*s, 20*s, 19*s), 2f*s, 2f*s, p);
                c.drawLine(7*s, 9*s, 17*s, 9*s, p);
                c.drawLine(7*s, 12.5f*s, 12*s, 12.5f*s, p);
                c.drawLine(7*s, 15.8f*s, 12*s, 15.8f*s, p);
                c.drawRect(14*s, 12*s, 17.2f*s, 16f*s, fillP);
                break;
            case "menu_compass":
                c.drawCircle(12*s, 12*s, 8.6f*s, p);
                path.moveTo(15.6f*s, 8.4f*s);
                path.lineTo(13.7f*s, 13.7f*s);
                path.lineTo(8.4f*s, 15.6f*s);
                path.lineTo(10.3f*s, 10.3f*s);
                path.close();
                c.drawPath(path, p);
                break;
            case "menu_book":
                c.drawRoundRect(new android.graphics.RectF(4.8f*s, 6.2f*s, 19.2f*s, 17.8f*s), 2f*s, 2f*s, p);
                c.drawLine(12*s, 6.2f*s, 12*s, 17.8f*s, p);
                break;
            case "menu_gear":
                c.drawCircle(12*s, 12*s, 3.6f*s, p);
                for (int a = 0; a < 360; a += 45) {
                    double rad = Math.toRadians(a);
                    float x1 = (float)(12 + 6.4 * Math.cos(rad)) * s;
                    float y1 = (float)(12 + 6.4 * Math.sin(rad)) * s;
                    float x2 = (float)(12 + 9.2 * Math.cos(rad)) * s;
                    float y2 = (float)(12 + 9.2 * Math.sin(rad)) * s;
                    c.drawLine(x1, y1, x2, y2, p);
                }
                break;
            case "lock":
                c.drawRoundRect(new android.graphics.RectF(5.5f*s, 10.5f*s, 18.5f*s, 20f*s), 2.5f*s, 2.5f*s, p);
                c.drawArc(new android.graphics.RectF(8.2f*s, 4.5f*s, 15.8f*s, 12.2f*s), 180f, 180f, false, p);
                c.drawLine(8.2f*s, 8.4f*s, 8.2f*s, 10.5f*s, p);
                c.drawLine(15.8f*s, 8.4f*s, 15.8f*s, 10.5f*s, p);
                break;
            case "cookie":
                c.drawCircle(12*s, 12*s, 8.5f*s, p);
                c.drawCircle(9.2f*s, 9.5f*s, 1.15f*s, fillP);
                c.drawCircle(14.8f*s, 9.2f*s, 1.15f*s, fillP);
                c.drawCircle(9.8f*s, 14.8f*s, 1.15f*s, fillP);
                c.drawCircle(14.5f*s, 14.5f*s, 1.15f*s, fillP);
                break;
            case "copy":
                c.drawRoundRect(new android.graphics.RectF(8.5f*s, 8.5f*s, 19.5f*s, 19.5f*s), 2.4f*s, 2.4f*s, p);
                path.moveTo(15.5f*s, 8.5f*s);
                path.lineTo(15.5f*s, 6.2f*s);
                path.quadTo(15.5f*s, 4.5f*s, 13.8f*s, 4.5f*s);
                path.lineTo(6.2f*s, 4.5f*s);
                path.quadTo(4.5f*s, 4.5f*s, 4.5f*s, 6.2f*s);
                path.lineTo(4.5f*s, 13.8f*s);
                path.quadTo(4.5f*s, 15.5f*s, 6.2f*s, 15.5f*s);
                path.lineTo(8.5f*s, 15.5f*s);
                c.drawPath(path, p);
                break;
            case "share_nodes":
                c.drawCircle(17.5f*s, 6*s, 2.4f*s, p);
                c.drawCircle(6.5f*s, 12*s, 2.4f*s, p);
                c.drawCircle(17.5f*s, 18*s, 2.4f*s, p);
                c.drawLine(8.7f*s, 10.8f*s, 15.3f*s, 7.2f*s, p);
                c.drawLine(8.7f*s, 13.2f*s, 15.3f*s, 16.8f*s, p);
                break;
            case "zoom_in":
                c.drawCircle(11*s, 11*s, 6.6f*s, p);
                c.drawLine(15.8f*s, 15.8f*s, 20f*s, 20f*s, p);
                c.drawLine(11*s, 8.2f*s, 11*s, 13.8f*s, p);
                c.drawLine(8.2f*s, 11*s, 13.8f*s, 11*s, p);
                break;
            case "expand":
                c.drawLine(14.5f*s, 5.5f*s, 18.5f*s, 5.5f*s, p);
                c.drawLine(18.5f*s, 5.5f*s, 18.5f*s, 9.5f*s, p);
                c.drawLine(18.5f*s, 5.5f*s, 13.5f*s, 10.5f*s, p);
                c.drawLine(9.5f*s, 18.5f*s, 5.5f*s, 18.5f*s, p);
                c.drawLine(5.5f*s, 18.5f*s, 5.5f*s, 14.5f*s, p);
                c.drawLine(5.5f*s, 18.5f*s, 10.5f*s, 13.5f*s, p);
                break;
            case "music":
                c.drawCircle(8*s, 17.2f*s, 2.5f*s, p);
                c.drawCircle(17*s, 15.4f*s, 2.5f*s, p);
                c.drawLine(10.4f*s, 17f*s, 10.4f*s, 6.8f*s, p);
                c.drawLine(19.4f*s, 15.2f*s, 19.4f*s, 5f*s, p);
                c.drawLine(10.4f*s, 6.8f*s, 19.4f*s, 5f*s, p);
                break;
            case "incognito_hat":
                c.drawLine(4.5f*s, 12.2f*s, 19.5f*s, 12.2f*s, p);
                path.moveTo(7f*s, 12.2f*s);
                path.lineTo(8.5f*s, 6.5f*s);
                path.lineTo(15.5f*s, 6.5f*s);
                path.lineTo(17f*s, 12.2f*s);
                c.drawPath(path, p);
                c.drawCircle(8.6f*s, 16.5f*s, 2.3f*s, p);
                c.drawCircle(15.4f*s, 16.5f*s, 2.3f*s, p);
                c.drawLine(10.9f*s, 16.5f*s, 13.1f*s, 16.5f*s, p);
                break;
            case "tab_square":
                c.drawRoundRect(new android.graphics.RectF(5.5f*s, 5.5f*s, 18.5f*s, 18.5f*s), 3.2f*s, 3.2f*s, p);
                break;
            case "sparkle":
                path.moveTo(12*s, 3.2f*s);
                path.quadTo(12.8f*s, 11.2f*s, 20.8f*s, 12*s);
                path.quadTo(12.8f*s, 12.8f*s, 12*s, 20.8f*s);
                path.quadTo(11.2f*s, 12.8f*s, 3.2f*s, 12*s);
                path.quadTo(11.2f*s, 11.2f*s, 12*s, 3.2f*s);
                path.close();
                c.drawPath(path, fillP);
                break;
            case "contrast_half":
                c.drawCircle(12*s, 12*s, 7.6f*s, p);
                path.addArc(new android.graphics.RectF(4.4f*s, 4.4f*s, 19.6f*s, 19.6f*s), 90f, 180f);
                path.close();
                c.drawPath(path, fillP);
                break;
            case "currency":
                // Crisp Indian Rupee (₹) symbol matching iOS 26 Currency chip
                c.drawLine(7.0f*s, 6.2f*s, 17.2f*s, 6.2f*s, p);
                c.drawLine(7.0f*s, 10.0f*s, 17.2f*s, 10.0f*s, p);
                path.moveTo(9.2f*s, 6.2f*s);
                path.quadTo(14.8f*s, 6.2f*s, 14.8f*s, 9.8f*s);
                path.quadTo(14.8f*s, 13.4f*s, 8.4f*s, 13.6f*s);
                path.lineTo(14.6f*s, 18.8f*s);
                c.drawPath(path, p);
                break;
            case "sliders":
                c.drawLine(4*s, 7*s, 20*s, 7*s, p);
                c.drawCircle(9*s, 7*s, 2.1f*s, fillP);
                c.drawLine(4*s, 12*s, 20*s, 12*s, p);
                c.drawCircle(15*s, 12*s, 2.1f*s, fillP);
                c.drawLine(4*s, 17*s, 20*s, 17*s, p);
                c.drawCircle(10*s, 17*s, 2.1f*s, fillP);
                break;
            case "arrow_left":
                c.drawLine(19*s, 12*s, 5.5f*s, 12*s, p);
                path.moveTo(11.5f*s, 6*s);
                path.lineTo(5.2f*s, 12*s);
                path.lineTo(11.5f*s, 18*s);
                c.drawPath(path, p);
                break;
            case "arrow_right":
                c.drawLine(5*s, 12*s, 18.5f*s, 12*s, p);
                path.moveTo(12.5f*s, 6*s);
                path.lineTo(18.8f*s, 12*s);
                path.lineTo(12.5f*s, 18*s);
                c.drawPath(path, p);
                break;
            case "chevron_right":
                path.moveTo(9.2f*s, 6.2f*s);
                path.lineTo(15.2f*s, 12*s);
                path.lineTo(9.2f*s, 17.8f*s);
                c.drawPath(path, p);
                break;
            case "info":
                c.drawCircle(12*s, 12*s, 8.6f*s, p);
                c.drawLine(12*s, 11.2f*s, 12*s, 16.2f*s, p);
                c.drawCircle(12*s, 7.8f*s, 0.9f*s, fillP);
                break;
            case "minus":
                c.drawLine(5.5f*s, 12*s, 18.5f*s, 12*s, p);
                break;
            case "check":
                path.moveTo(5.5f*s, 12.6f*s);
                path.lineTo(10.0f*s, 17.0f*s);
                path.lineTo(18.8f*s, 7.6f*s);
                c.drawPath(path, p);
                break;
            case "palette":
                path.moveTo(12*s, 3.6f*s);
                path.cubicTo(6.9f*s, 3.6f*s, 3.5f*s, 7.2f*s, 3.5f*s, 12f*s);
                path.cubicTo(3.5f*s, 16.8f*s, 7.1f*s, 20.4f*s, 11.8f*s, 20.4f*s);
                path.cubicTo(13.6f*s, 20.4f*s, 14.5f*s, 19.3f*s, 14.5f*s, 18.1f*s);
                path.cubicTo(14.5f*s, 17.1f*s, 13.9f*s, 16.2f*s, 14.6f*s, 15.2f*s);
                path.cubicTo(15.2f*s, 14.4f*s, 16.3f*s, 14.4f*s, 17.5f*s, 14.4f*s);
                path.cubicTo(19.4f*s, 14.4f*s, 20.6f*s, 13.1f*s, 20.6f*s, 11.3f*s);
                path.cubicTo(20.6f*s, 6.8f*s, 16.8f*s, 3.6f*s, 12*s, 3.6f*s);
                path.close();
                c.drawPath(path, p);
                c.drawCircle(8.2f*s, 10.6f*s, 1.25f*s, fillP);
                c.drawCircle(11.3f*s, 7.8f*s, 1.25f*s, fillP);
                c.drawCircle(15.4f*s, 8.8f*s, 1.25f*s, fillP);
                c.drawCircle(8.8f*s, 15.0f*s, 1.25f*s, fillP);
                break;
            case "cloud_filled":
                path.moveTo(7.2f*s, 17.4f*s);
                path.lineTo(17.2f*s, 17.4f*s);
                path.cubicTo(19.6f*s, 17.4f*s, 21.2f*s, 15.7f*s, 21.2f*s, 13.6f*s);
                path.cubicTo(21.2f*s, 11.7f*s, 19.9f*s, 10.2f*s, 18.1f*s, 9.9f*s);
                path.cubicTo(17.6f*s, 7.1f*s, 15.2f*s, 5.2f*s, 12.2f*s, 5.2f*s);
                path.cubicTo(9.1f*s, 5.2f*s, 6.7f*s, 7.3f*s, 6.3f*s, 10.2f*s);
                path.cubicTo(4.3f*s, 10.5f*s, 2.8f*s, 12.1f*s, 2.8f*s, 14.0f*s);
                path.cubicTo(2.8f*s, 15.9f*s, 4.7f*s, 17.4f*s, 7.2f*s, 17.4f*s);
                path.close();
                c.drawPath(path, fillP);
                break;
            case "users":
                c.drawCircle(9.1f*s, 8.6f*s, 2.5f*s, fillP);
                c.drawCircle(15.2f*s, 9.4f*s, 2.1f*s, fillP);
                path.moveTo(4.6f*s, 17.6f*s);
                path.cubicTo(4.6f*s, 14.3f*s, 6.6f*s, 12.6f*s, 9.1f*s, 12.6f*s);
                path.cubicTo(11.6f*s, 12.6f*s, 13.6f*s, 14.3f*s, 13.6f*s, 17.6f*s);
                path.close();
                c.drawPath(path, fillP);
                android.graphics.Path p2 = new android.graphics.Path();
                p2.moveTo(13.4f*s, 17.6f*s);
                p2.cubicTo(13.5f*s, 14.9f*s, 14.5f*s, 13.3f*s, 16.0f*s, 13.1f*s);
                p2.cubicTo(17.9f*s, 12.9f*s, 19.6f*s, 14.6f*s, 19.6f*s, 17.6f*s);
                p2.close();
                c.drawPath(p2, fillP);
                break;
            case "location_pin":
                path.moveTo(12*s, 20.6f*s);
                path.cubicTo(12*s, 20.6f*s, 6.0f*s, 14.8f*s, 6.0f*s, 10.2f*s);
                path.cubicTo(6.0f*s, 6.7f*s, 8.7f*s, 4.0f*s, 12*s, 4.0f*s);
                path.cubicTo(15.3f*s, 4.0f*s, 18.0f*s, 6.7f*s, 18.0f*s, 10.2f*s);
                path.cubicTo(18.0f*s, 14.8f*s, 12*s, 20.6f*s, 12*s, 20.6f*s);
                path.close();
                c.drawPath(path, p);
                c.drawCircle(12*s, 10.1f*s, 2.3f*s, p);
                break;
            case "opendns_shield":
                c.drawCircle(12*s, 12*s, 7.6f*s, p);
                c.drawCircle(12*s, 12*s, 3.3f*s, p);
                c.drawLine(12*s, 4.4f*s, 12*s, 8.7f*s, p);
                c.drawLine(12*s, 15.3f*s, 12*s, 19.6f*s, p);
                c.drawLine(4.4f*s, 12*s, 8.7f*s, 12*s, p);
                c.drawLine(15.3f*s, 12*s, 19.6f*s, 12*s, p);
                c.drawLine(6.8f*s, 6.8f*s, 9.7f*s, 9.7f*s, p);
                c.drawLine(14.3f*s, 14.3f*s, 17.2f*s, 17.2f*s, p);
                c.drawLine(17.2f*s, 6.8f*s, 14.3f*s, 9.7f*s, p);
                c.drawLine(9.7f*s, 14.3f*s, 6.8f*s, 17.2f*s, p);
                break;
            case "eye":
                path.moveTo(2.6f*s, 12f*s);
                path.cubicTo(5.6f*s, 6.6f*s, 18.4f*s, 6.6f*s, 21.4f*s, 12f*s);
                path.cubicTo(18.4f*s, 17.4f*s, 5.6f*s, 17.4f*s, 2.6f*s, 12f*s);
                path.close();
                c.drawPath(path, p);
                c.drawCircle(12*s, 12*s, 2.7f*s, p);
                break;
            case "eye_off":
                path.moveTo(2.8f*s, 12f*s);
                path.cubicTo(5.8f*s, 6.8f*s, 18.2f*s, 6.8f*s, 21.2f*s, 12f*s);
                path.cubicTo(18.2f*s, 17.2f*s, 5.8f*s, 17.2f*s, 2.8f*s, 12f*s);
                path.close();
                c.drawPath(path, p);
                c.drawCircle(12*s, 12*s, 2.5f*s, p);
                c.drawLine(4.5f*s, 4.5f*s, 19.5f*s, 19.5f*s, p);
                break;
            case "send":
                path.moveTo(20.5f*s, 3.8f*s);
                path.lineTo(10.0f*s, 14.0f*s);
                c.drawPath(path, p);
                android.graphics.Path sp2 = new android.graphics.Path();
                sp2.moveTo(20.5f*s, 3.8f*s);
                sp2.lineTo(13.8f*s, 20.5f*s);
                sp2.lineTo(10.0f*s, 14.0f*s);
                sp2.lineTo(3.5f*s, 10.2f*s);
                sp2.close();
                c.drawPath(sp2, fillP);
                break;
            case "speaker":
                path.moveTo(5*s, 9.2f*s);
                path.lineTo(9*s, 9.2f*s);
                path.lineTo(13.5f*s, 5.6f*s);
                path.lineTo(13.5f*s, 18.4f*s);
                path.lineTo(9*s, 14.8f*s);
                path.lineTo(5*s, 14.8f*s);
                path.close();
                c.drawPath(path, fillP);
                c.drawArc(new RectF(13.5f*s, 8.2f*s, 18.0f*s, 15.8f*s), -52f, 104f, false, p);
                c.drawArc(new RectF(14.5f*s, 5.5f*s, 21.0f*s, 18.5f*s), -48f, 96f, false, p);
                break;
            case "key":
                c.drawCircle(8.4f*s, 12.2f*s, 4.1f*s, p);
                c.drawLine(12.5f*s, 12.2f*s, 20.4f*s, 12.2f*s, p);
                c.drawLine(17.5f*s, 12.2f*s, 17.5f*s, 16.0f*s, p);
                c.drawLine(20.2f*s, 12.2f*s, 20.2f*s, 15.2f*s, p);
                break;
            case "edit":
                path.moveTo(15.2f*s, 4.5f*s);
                path.lineTo(19.5f*s, 8.8f*s);
                path.lineTo(8.8f*s, 19.5f*s);
                path.lineTo(4.2f*s, 19.8f*s);
                path.lineTo(4.5f*s, 15.2f*s);
                path.close();
                c.drawPath(path, p);
                break;
            case "thumbs_up":
                path.moveTo(7.2f*s, 10.8f*s);
                path.lineTo(11.4f*s, 4.4f*s);
                path.cubicTo(12.8f*s, 4.4f*s, 13.4f*s, 5.8f*s, 13.0f*s, 7.6f*s);
                path.lineTo(12.4f*s, 10.0f*s);
                path.lineTo(18.2f*s, 10.0f*s);
                path.cubicTo(19.8f*s, 10.0f*s, 20.4f*s, 11.4f*s, 19.9f*s, 13.0f*s);
                path.lineTo(18.5f*s, 18.0f*s);
                path.cubicTo(18.1f*s, 19.2f*s, 17.2f*s, 19.8f*s, 15.8f*s, 19.8f*s);
                path.lineTo(7.2f*s, 19.8f*s);
                path.close();
                c.drawPath(path, p);
                c.drawLine(4.2f*s, 10.8f*s, 4.2f*s, 19.8f*s, p);
                break;
            case "thumbs_down":
                path.moveTo(7.2f*s, 13.2f*s);
                path.lineTo(11.4f*s, 19.6f*s);
                path.cubicTo(12.8f*s, 19.6f*s, 13.4f*s, 18.2f*s, 13.0f*s, 16.4f*s);
                path.lineTo(12.4f*s, 14.0f*s);
                path.lineTo(18.2f*s, 14.0f*s);
                path.cubicTo(19.8f*s, 14.0f*s, 20.4f*s, 12.6f*s, 19.9f*s, 11.0f*s);
                path.lineTo(18.5f*s, 6.0f*s);
                path.cubicTo(18.1f*s, 4.8f*s, 17.2f*s, 4.2f*s, 15.8f*s, 4.2f*s);
                path.lineTo(7.2f*s, 4.2f*s);
                path.close();
                c.drawPath(path, p);
                c.drawLine(4.2f*s, 4.2f*s, 4.2f*s, 13.2f*s, p);
                break;
            case "undo_arrow":
                path.moveTo(8.5f*s, 6.5f*s);
                path.lineTo(4.2f*s, 10.8f*s);
                path.lineTo(8.5f*s, 15.1f*s);
                c.drawPath(path, p);
                android.graphics.Path up = new android.graphics.Path();
                up.moveTo(4.8f*s, 10.8f*s);
                up.lineTo(14.0f*s, 10.8f*s);
                up.cubicTo(18.0f*s, 10.8f*s, 19.8f*s, 13.0f*s, 19.8f*s, 15.6f*s);
                up.cubicTo(19.8f*s, 18.0f*s, 18.0f*s, 19.4f*s, 15.2f*s, 19.4f*s);
                c.drawPath(up, p);
                break;
        }
        c.restore();
    }
}
