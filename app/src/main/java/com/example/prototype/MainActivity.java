package com.example.prototype;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(dp(24), dp(48), dp(24), dp(24));
        layout.setBackgroundColor(Color.rgb(10, 10, 10));

        TextView title = new TextView(this);
        title.setText("VOSIB");
        title.setTextColor(Color.WHITE);
        title.setTextSize(32);
        title.setGravity(Gravity.CENTER);
        layout.addView(title);

        TextView description = new TextView(this);
        description.setText(
                "Плавающее меню и тестовый круг FOV.\n\n" +
                "Перед первым запуском разреши показ поверх приложений."
        );
        description.setTextColor(Color.LTGRAY);
        description.setTextSize(16);
        description.setPadding(0, dp(24), 0, dp(24));
        layout.addView(description);

        Button permission = new Button(this);
        permission.setText("Разрешить поверх приложений");
        permission.setOnClickListener(v -> {
            Intent intent = new Intent(
                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:" + getPackageName())
            );
            startActivity(intent);
        });
        layout.addView(permission);

        Button play = new Button(this);
        play.setText("Играть");
        play.setOnClickListener(v -> {
            if (!checkOverlayPermission()) {
                return;
            }

            chooseGame();
        });
        layout.addView(play);

        Button openMenu = new Button(this);
        openMenu.setText("Открыть только меню");
        openMenu.setOnClickListener(v -> {
            if (checkOverlayPermission()) {
                startService(new Intent(this, OverlayService.class));
            }
        });
        layout.addView(openMenu);

        Button closeMenu = new Button(this);
        closeMenu.setText("Закрыть меню");
        closeMenu.setOnClickListener(v ->
                stopService(new Intent(this, OverlayService.class))
        );
        layout.addView(closeMenu);

        TextView note = new TextView(this);
        note.setText(
                "Меню можно передвигать за верхнюю строку. " +
                "Кнопку ☰ тоже можно перетаскивать."
        );
        note.setTextColor(Color.GRAY);
        note.setTextSize(14);
        note.setPadding(0, dp(20), 0, 0);
        layout.addView(note);

        setContentView(layout);
    }

    private boolean checkOverlayPermission() {
        if (Settings.canDrawOverlays(this)) {
            return true;
        }

        Toast.makeText(
                this,
                "Сначала разреши показ поверх приложений",
                Toast.LENGTH_LONG
        ).show();

        return false;
    }

    private void chooseGame() {
        PackageManager pm = getPackageManager();

        Intent launcherIntent = new Intent(Intent.ACTION_MAIN);
        launcherIntent.addCategory(Intent.CATEGORY_LAUNCHER);

        List<ResolveInfo> results =
                pm.queryIntentActivities(launcherIntent, 0);

        List<ResolveInfo> apps = new ArrayList<>();

        for (ResolveInfo info : results) {
            if (!info.activityInfo.packageName.equals(getPackageName())) {
                apps.add(info);
            }
        }

        apps.sort((a, b) ->
                a.loadLabel(pm).toString().compareToIgnoreCase(
                        b.loadLabel(pm).toString()
                )
        );

        if (apps.isEmpty()) {
            Toast.makeText(
                    this,
                    "Не удалось найти приложения для запуска",
                    Toast.LENGTH_LONG
            ).show();
            return;
        }

        String[] names = new String[apps.size()];

        for (int i = 0; i < apps.size(); i++) {
            names[i] = apps.get(i).loadLabel(pm).toString();
        }

        new AlertDialog.Builder(this)
                .setTitle("Выбери игру")
                .setItems(names, (dialog, which) -> {
                    ResolveInfo selected = apps.get(which);

                    Intent launch = new Intent(Intent.ACTION_MAIN);
                    launch.addCategory(Intent.CATEGORY_LAUNCHER);
                    launch.setClassName(
                            selected.activityInfo.packageName,
                            selected.activityInfo.name
                    );
                    launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);

                    try {
                        startService(
                                new Intent(this, OverlayService.class)
                        );
                        startActivity(launch);
                    } catch (RuntimeException e) {
                        Toast.makeText(
                                this,
                                "Не удалось запустить приложение",
                                Toast.LENGTH_LONG
                        ).show();
                    }
                })
                .setNegativeButton("Отмена", null)
                .show();
    }

    private int dp(int value) {
        return (int) (
                value * getResources().getDisplayMetrics().density + 0.5f
        );
    }
                    }
