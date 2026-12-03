package com.example.prototype;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(dp(24), dp(60), dp(24), dp(24));
        layout.setBackgroundColor(Color.rgb(14, 16, 23));

        TextView title = new TextView(this);
        title.setText("Тёмное меню");
        title.setTextSize(28);
        title.setTextColor(Color.WHITE);
        title.setGravity(Gravity.CENTER);
        layout.addView(title);

        TextView description = new TextView(this);
        description.setText(
                "Плавающее меню можно свернуть в кнопку. " +
                "Для работы нужно разрешение на отображение поверх приложений."
        );
        description.setTextColor(Color.rgb(170, 177, 195));
        description.setTextSize(16);
        description.setPadding(0, dp(18), 0, dp(24));
        layout.addView(description);

        Button permissionButton = makeButton("Разрешить поверх приложений");
        permissionButton.setOnClickListener(v -> {
            Intent intent = new Intent(
                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:" + getPackageName())
            );
            startActivity(intent);
        });
        layout.addView(permissionButton);

        Button startButton = makeButton("Открыть меню");
        startButton.setOnClickListener(v -> {
            if (!Settings.canDrawOverlays(this)) {
                Toast.makeText(
                        this,
                        "Сначала разреши отображение поверх приложений",
                        Toast.LENGTH_LONG
                ).show();
                return;
            }

            startService(new Intent(this, OverlayService.class));
            Toast.makeText(this, "Меню открыто", Toast.LENGTH_SHORT).show();
        });

        LinearLayout.LayoutParams startParams =
                new LinearLayout.LayoutParams(-1, -2);
        startParams.topMargin = dp(12);
        layout.addView(startButton, startParams);

        Button stopButton = makeButton("Закрыть меню");
        stopButton.setOnClickListener(v
