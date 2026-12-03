package com.example.prototype;

import android.app.Activity;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.TextView;

public class MainActivity extends Activity {
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        TextView text = new TextView(this);
        text.setText("Приложение запущено!\n\nСледующий шаг — захват экрана.");
        text.setTextSize(22);
        text.setGravity(Gravity.CENTER);
        text.setPadding(32, 32, 32, 32);

        setContentView(text);
    }
}
