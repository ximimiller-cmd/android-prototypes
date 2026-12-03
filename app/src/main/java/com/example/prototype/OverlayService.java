package com.example.prototype;

import android.app.Service;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.drawable.GradientDrawable;
import android.os.IBinder;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.TextView;

public class OverlayService extends Service {

    private WindowManager windowManager;
    private LinearLayout root;
    private LinearLayout panel;
    private TextView openButton;

    @Override
    public void onCreate() {
        super.onCreate();

        if (!Settings.canDrawOverlays(this)) {
            stopSelf();
            return;
        }

        windowManager = (WindowManager) getSystemService(WINDOW_SERVICE);

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);

        // Кнопка, которая остаётся после сворачивания.
        openButton = makeItem("☰", 22);
        openButton.setGravity(Gravity.CENTER);
        openButton.setBackground(rounded(Color.rgb(75, 87, 195), 14));
        openButton.setOnClickListener(v -> {
            openButton.setVisibility(View.GONE);
            panel.setVisibility(View.VISIBLE);
        });

        LinearLayout.LayoutParams openParams =
                new LinearLayout.LayoutParams(dp(52), dp(52));
        root.addView(openButton, openParams);
        openButton.setVisibility(View.GONE);

        // Развёрнутое меню.
        panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(16), dp(14), dp(16), dp(14));
        panel.setBackground(rounded(Color.rgb(25, 28, 39), 18));

        TextView title = makeItem("ПЛАВАЮЩЕЕ МЕНЮ", 16);
        title.setTextColor(Color.rgb(165, 175, 255));
        panel.addView(title);

        TextView info = makeItem("Пока здесь только интерфейс", 14);
        info.setTextColor(Color.rgb(180, 186, 200));
        info.setPadding(0, dp(12), 0, dp(12));
        panel.addView(info);

        TextView hideButton = makeItem("Свернуть", 16);
        hideButton.setGravity(Gravity.CENTER);
        hideButton.setPadding(dp(12), dp(10), dp(12), dp(10));
        hideButton.setBackground(rounded(Color.rgb(75, 87, 195), 10));
        hideButton.setOnClickListener(v -> {
            panel.setVisibility(View.GONE);
            openButton.setVisibility(View.VISIBLE);
        });
        panel.addView(hideButton);

        TextView closeButton = makeItem("Закрыть меню", 15);
        closeButton.setGravity(Gravity.CENTER);
        closeButton.setPadding(dp(12), dp(12), dp(12), 0);
        closeButton.setTextColor(Color.rgb(235, 150, 150));
        closeButton.setOnClickListener(v -> stopSelf());
        panel.addView(closeButton);

        root.addView(panel, new LinearLayout.LayoutParams(
                dp(240),
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));

        WindowManager.LayoutParams params =
                new WindowManager.LayoutParams(
                        WindowManager.LayoutParams.WRAP_CONTENT,
                        WindowManager.LayoutParams.WRAP_CONTENT,
                        WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                        PixelFormat.TRANSLUCENT
                );

        params.gravity = Gravity.TOP | Gravity.START;
        params.x = dp(20);
        params.y = dp(120);

        try {
            windowManager.addView(root, params);
        } catch (RuntimeException e) {
            root = null;
            stopSelf();
        }
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        return START_NOT_STICKY;
    }

    @Override
    public void onDestroy() {
        if (windowManager != null && root != null) {
            windowManager.removeView(root);
            root = null;
        }
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    private TextView makeItem(String text, int size) {
        TextView view = new TextView(this);
        view.setText(text);
        view.setTextSize(size);
        view.setTextColor(Color.WHITE);
        return view;
    }

    private GradientDrawable rounded(int color, int radiusDp) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(dp(radiusDp));
        return drawable;
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }
}
