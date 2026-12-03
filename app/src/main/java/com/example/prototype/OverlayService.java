package com.example.prototype;

import android.app.Service;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.IBinder;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

public class OverlayService extends Service {

    private static final int BLACK = Color.rgb(10, 10, 10);
    private static final int DARK = Color.rgb(22, 22, 22);
    private static final int BORDER = Color.rgb(65, 65, 65);
    private static final int ACCENT = Color.rgb(140, 155, 255);
    private static final int MUTED = Color.rgb(160, 160, 160);

    private WindowManager windowManager;
    private SharedPreferences prefs;
    private FovOverlay fovOverlay;

    private LinearLayout root;
    private LinearLayout panel;
    private LinearLayout content;

    private TextView openButton;
    private TextView aimTab;
    private TextView espTab;

    private boolean menuAttached = false;

    @Override
    public void onCreate() {
        super.onCreate();

        if (!Settings.canDrawOverlays(this)) {
            Toast.makeText(
                    this,
                    "Сначала разреши показ поверх приложений",
                    Toast.LENGTH_LONG
            ).show();

            stopSelf();
            return;
        }

        prefs = getSharedPreferences("menu_settings", MODE_PRIVATE);

        windowManager = (WindowManager)
                getSystemService(WINDOW_SERVICE);

        fovOverlay = new FovOverlay(this, prefs);

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);

        createCollapsedButton();
        createPanel();

        WindowManager.LayoutParams params =
                new WindowManager.LayoutParams(
                        WindowManager.LayoutParams.WRAP_CONTENT,
                        WindowManager.LayoutParams.WRAP_CONTENT,
                        WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                        PixelFormat.TRANSLUCENT
                );

        params.gravity = Gravity.TOP | Gravity.START;
        params.x = dp(12);
        params.y = dp(85);

        try {
            windowManager.addView(root, params);
            menuAttached = true;

            fovOverlay.refresh();
        } catch (RuntimeException e) {
            Toast.makeText(
                    this,
                    "Не удалось открыть меню. Проверь разрешение.",
                    Toast.LENGTH_LONG
            ).show();

            stopSelf();
        }
    }

    private void createCollapsedButton() {
        openButton = text("☰", 21, Color.WHITE);
        openButton.setGravity(Gravity.CENTER);
        openButton.setBackground(box(BLACK, BORDER));
        openButton.setVisibility(View.GONE);

        openButton.setOnClickListener(v -> {
            openButton.setVisibility(View.GONE);
            panel.setVisibility(View.VISIBLE);
        });

        root.addView(
                openButton,
                new LinearLayout.LayoutParams(dp(48), dp(48))
        );
    }

    private void createPanel() {
        panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(12), dp(10), dp(12), dp(10));
        panel.setBackground(box(BLACK, BORDER));

        root.addView(
                panel,
                new LinearLayout.LayoutParams(
                        dp(270),
                        LinearLayout.LayoutParams.WRAP_CONTENT
                )
        );

        // Верхняя строка.
        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);

        TextView title = text("VOSIB  /  MENU", 16, Color.WHITE);
        title.setTypeface(null, Typeface.BOLD);

        header.addView(
                title,
                new LinearLayout.LayoutParams(0, dp(36), 1)
        );

        TextView hide = text("—", 22, Color.WHITE);
        hide.setGravity(Gravity.CENTER);
        hide.setOnClickListener(v -> {
            panel.setVisibility(View.GONE);
            openButton.setVisibility(View.VISIBLE);
        });

        header.addView(
                hide,
                new LinearLayout.LayoutParams(dp(40), dp(36))
        );

        TextView close = text("×", 22, Color.WHITE);
        close.setGravity(Gravity.CENTER);
        close.setOnClickListener(v -> stopSelf());

        header.addView(
                close,
                new LinearLayout.LayoutParams(dp(40), dp(36))
        );

        panel.addView(header);

        TextView status = text(
                "ПРОТОТИП · работает только круг FOV",
                11,
                MUTED
        );
        status.setPadding(0, 0, 0, dp(8));
        panel.addView(status);

        // Вкладки.
        LinearLayout tabs = new LinearLayout(this);
        tabs.setOrientation(LinearLayout.HORIZONTAL);

        aimTab = tab("AIM");
        espTab = tab("ESP");

        tabs.addView(
                aimTab,
                new LinearLayout.LayoutParams(0, dp(40), 1)
        );

        tabs.addView(
                espTab,
                new LinearLayout.LayoutParams(0, dp(40), 1)
        );

        aimTab.setOnClickListener(v -> showAim());
        espTab.setOnClickListener(v -> showEsp());

        panel.addView(tabs);

        ScrollView scroll = new ScrollView(this);

        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(0, dp(8), 0, dp(8));

        scroll.addView(content);

        panel.addView(
                scroll,
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        dp(220)
                )
        );

        TextView telegram = text("TG: @vosib ↗", 12, ACCENT);
        telegram.setGravity(Gravity.CENTER);
        telegram.setPadding(dp(8), dp(10), dp(8), dp(8));
        telegram.setBackground(box(DARK, BORDER));
        telegram.setOnClickListener(v -> openTelegram());

        panel.addView(telegram);

        showAim();
    }

    private void showAim() {
        selectTab(true);
        content.removeAllViews();

        addHeading("AIM — настройки");

        addSwitch("Показать круг FOV", "fov_enabled");
        addSlider("Радиус FOV", "fov_radius", 40);

        addNote(
                "Круг работает. Автоматическое наведение " +
                "пока не реализовано."
        );
    }

    private void showEsp() {
        selectTab(false);
        content.removeAllViews();

        addHeading("ESP — настройки");

        addSwitch("Включить ESP", "esp_enabled");
        addSwitch("Рамки", "esp_boxes");
        addSwitch("Линии", "esp_lines");

        addNote(
                "Настройки сохраняются, но подсветка " +
                "пока не реализована."
        );
    }

    private void selectTab(boolean aimSelected) {
        aimTab.setBackground(
                box(aimSelected ? DARK : BLACK, BORDER)
        );

        espTab.setBackground(
                box(aimSelected ? BLACK : DARK, BORDER)
        );

        aimTab.setTextColor(aimSelected ? ACCENT : MUTED);
        espTab.setTextColor(aimSelected ? MUTED : ACCENT);
    }

    private void addHeading(String title) {
        TextView heading = text(title, 15, Color.WHITE);
        heading.setTypeface(null, Typeface.BOLD);
        heading.setPadding(0, dp(4), 0, dp(6));

        content.addView(heading);
    }

    private void addSwitch(String label, String key) {
        Switch toggle = new Switch(this);
        toggle.setText(label);
        toggle.setTextSize(14);
        toggle.setTextColor(Color.WHITE);
        toggle.setPadding(0, dp(8), 0, dp(8));
        toggle.setChecked(prefs.getBoolean(key, false));

        toggle.setOnCheckedChangeListener((button, checked) -> {
            prefs.edit().putBoolean(key, checked).apply();

            if (key.equals("fov_enabled") && fovOverlay != null) {
                fovOverlay.refresh();
            }
        });

        content.addView(toggle);
    }

    private void addSlider(String label, String key, int defaultValue) {
        int value = prefs.getInt(key, defaultValue);

        TextView valueLabel = text(
                label + ": " + value,
                13,
                Color.WHITE
        );
        valueLabel.setPadding(0, dp(8), 0, 0);

        content.addView(valueLabel);

        SeekBar slider = new SeekBar(this);
        slider.setMax(100);
        slider.setProgress(value);

        slider.setOnSeekBarChangeListener(
                new SeekBar.OnSeekBarChangeListener() {
                    @Override
                    public void onProgressChanged(
                            SeekBar seekBar,
                            int progress,
                            boolean fromUser
                    ) {
                        valueLabel.setText(label + ": " + progress);

                        if (fromUser) {
                            prefs.edit().putInt(key, progress).apply();

                            if (key.equals("fov_radius")
                                    && fovOverlay != null) {
                                fovOverlay.refresh();
                            }
                        }
                    }

                    @Override
                    public void onStartTrackingTouch(SeekBar seekBar) {
                    }

                    @Override
                    public void onStopTrackingTouch(SeekBar seekBar) {
                    }
                }
        );

        content.addView(slider);
    }

    private void addNote(String message) {
        TextView note = text(message, 12, MUTED);
        note.setPadding(0, dp(8), 0, dp(8));

        content.addView(note);
    }

    private void openTelegram() {
        try {
            Intent intent = new Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse("https://t.me/vosib")
            );
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
        } catch (RuntimeException e) {
            Toast.makeText(
                    this,
                    "Не удалось открыть ссылку",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    private TextView tab(String label) {
        TextView view = text(label, 14, Color.WHITE);
        view.setGravity(Gravity.CENTER);
        view.setTypeface(null, Typeface.BOLD);

        return view;
    }

    private TextView text(String value, int size, int color) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);

        return view;
    }

    private GradientDrawable box(int color, int borderColor) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setStroke(dp(1), borderColor);
        drawable.setCornerRadius(0);

        return drawable;
    }

    private int dp(int value) {
        return (int) (
                value * getResources().getDisplayMetrics().density + 0.5f
        );
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        return START_NOT_STICKY;
    }

    @Override
    public void onDestroy() {
        if (fovOverlay != null) {
            fovOverlay.close();
        }

        if (windowManager != null && root != null && menuAttached) {
            try {
                windowManager.removeView(root);
            } catch (RuntimeException ignored) {
            }

            menuAttached = false;
        }

        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
