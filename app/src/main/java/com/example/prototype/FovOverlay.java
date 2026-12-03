package com.example.prototype;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.Toast;

public class FovOverlay {

    private final Context context;
    private final SharedPreferences prefs;
    private final WindowManager windowManager;
    private final CircleView circleView;

    private boolean attached = false;

    public FovOverlay(Context context, SharedPreferences prefs) {
        this.context = context;
        this.prefs = prefs;

        windowManager = (WindowManager)
                context.getSystemService(Context.WINDOW_SERVICE);

        circleView = new CircleView(context);
    }

    public void refresh() {
        boolean enabled = prefs.getBoolean("fov_enabled", false);

        if (!enabled) {
            close();
            return;
        }

        int value = prefs.getInt("fov_radius", 40);

        int requestedSize = dp((20 + value * 2) * 2 + 8);

        int screenWidth =
                context.getResources().getDisplayMetrics().widthPixels;
        int screenHeight =
                context.getResources().getDisplayMetrics().heightPixels;

        int maxSize = Math.min(screenWidth, screenHeight);
        int size = Math.max(dp(48), Math.min(requestedSize, maxSize));

        WindowManager.LayoutParams params =
                new WindowManager.LayoutParams(
                        size,
                        size,
                        WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                                | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
                                | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                        PixelFormat.TRANSLUCENT
                );

        params.gravity = Gravity.CENTER;

        // На Android 12+ прозрачность важна для прохождения касаний.
        params.alpha = 0.7f;

        try {
            if (attached) {
                windowManager.updateViewLayout(circleView, params);
            } else {
                windowManager.addView(circleView, params);
                attached = true;
            }

            circleView.invalidate();
        } catch (RuntimeException e) {
            Toast.makeText(
                    context,
                    "Не удалось показать круг FOV",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    public void close() {
        if (!attached) {
            return;
        }

        try {
            windowManager.removeView(circleView);
        } catch (RuntimeException ignored) {
        }

        attached = false;
    }

    private class CircleView extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

        CircleView(Context context) {
            super(context);

            paint.setColor(Color.WHITE);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(dp(2));
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);

            float radius =
                    Math.min(getWidth(), getHeight()) / 2f - dp(4);

            canvas.drawCircle(
                    getWidth() / 2f,
                    getHeight() / 2f,
                    Math.max(0, radius),
                    paint
            );
        }
    }

    private int dp(int value) {
        return (int) (
                value * context.getResources()
                        .getDisplayMetrics().density + 0.5f
        );
    }
}
