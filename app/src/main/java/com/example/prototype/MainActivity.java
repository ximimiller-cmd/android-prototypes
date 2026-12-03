package com.example.prototype;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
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
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(dp(24), dp(50), dp(24), dp(24));
        layout.setBackgroundColor(Color.rgb(14, 16, 23));

        TextView title = new TextView(this);
        title.setText("Тёмное меню");
        title.setTextSize(28);
        title.setTextColor(Color.WHITE);
        title.setGravity(Gravity.CENTER);
        layout.addView(title);

        TextView description = new TextView(this);
        description.setText(
                "Плавающее меню можно свернуть в маленькую кнопку. " +
                "Сначала разреши отображение поверх приложений."
        );
        description.setTextColor(Color.rgb(180, 186, 200));
        description.setTextSize(16);
        description.setPadding(0, dp(20), 0, dp(20));
        layout.addView(description);

        Button permissionButton = new Button(this);
        permissionButton.setText("Разрешение поверх приложений");
        permissionButton.setOnClickListener(v -> {
            Intent intent = new Intent(
                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:" + getPackageName())
            );
            startActivity(intent);
        });
        layout.addView(permissionButton);

        Button startButton = new Button(this);
        startButton.setText("Открыть меню");
        startButton.setOnClickListener(v -> {
            if (!Settings.canDrawOverlays(this)) {
                Toast.makeText(
                        this,
                        "Сначала выдай разрешение",
                        Toast.LENGTH_LONG
                ).show();
                return;
            }

            startService(new Intent(this, OverlayService.class));
        });
        layout.addView(startButton);

        Button stopButton = new Button(this);
        stopButton.setText("Закрыть меню");
        stopButton.setOnClickListener(v ->
                stopService(new Intent(this, OverlayService.class))
        );
        layout.addView(stopButton);

        setContentView(layout);
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }
}
