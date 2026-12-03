package com.example.prototype;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.view.View;
import android.view.WindowManager;

public class FovOverlay {

    private final WindowManager windowManager;
    private final SharedPreferences prefs;
    private final CircleView circleView;

    private boolean attached = false;

    public FovOverlay(Context context, SharedPreferences prefs) {
        this.prefs = prefs;

        windowManager = (WindowManager)
                context.getSystemService(Context.WINDOW_SERVICE);

        circleView = new CircleView(context);
    }

    public void refresh() {
        boolean enabled = prefs.getBoolean("aim_enabled", false);

        if (enabled && !attached) {
            WindowManager.LayoutParams params =
                    new WindowManager.LayoutParams(
                            WindowManager.LayoutParams.MATCH_PARENT,
                            WindowManager.LayoutParams.MATCH_PARENT,
                            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                                    | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
                                    | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                            PixelFormat.TRANSLUCENT
                    );

            // Android ограничивает непрозрачность окон,
            // через которые проходят касания.
            params.alpha = 0.7f;

            try {
                windowManager.addView(circleView, params);
                attached = true;
            } catch (RuntimeException e) {
                attached = false;
            }
        } else if (!enabled) {
            close();
        }

        circleView.invalidate();
    }

    public void close() {
        if (attached) {
            try {
                windowManager.removeView(circleView);
            } catch (RuntimeException ignored) {
            }

            attached = false;
        }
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

            int value = prefs.getInt("aim_radius", 40);

            // Значение ползунка 0–100 = радиус 20–220 dp.
            float radius = dp(20 + value * 2);

            canvas.drawCircle(
                    getWidth() / 2f,
                    getHeight() / 2f,
                    radius,
                    paint
            );
        }

        private float dp(float value) {
            return value * getResources().getDisplayMetrics().density;
        }
    }
              }
