package com.example.prototype;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.media.projection.MediaProjectionManager;
import android.os.Bundle;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.io.File;

public class MainActivity extends Activity {
    private static final int REQUEST_CAPTURE = 100;

    private ImageView preview;
    private TextView status;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding  (24, 24, 24, 24);

        status = new TextView(this);
        status.setTextSize(17);
        status.setText(
                "Нажми кнопку и разреши захват. " +
                "Через 5 секунд сохранится один кадр."
        );
        layout.addView(status);

        Button captureButton = new Button(this);
        captureButton.setText("Сделать тестовый кадр");
        captureButton.setOnClickListener(view -> requestCapture());
        layout.addView(captureButton);

        Button refreshButton = new Button(this);
        refreshButton.setText("Показать последний кадр");
        refreshButton.setOnClickListener(view -> showLastCapture());
        layout.addView(refreshButton);

        preview = new ImageView(this);
        preview.setAdjustViewBounds(true);
        preview.setScaleType(ImageView.ScaleType.FIT_CENTER);

        layout.addView(preview, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1
        ));

        setContentView(layout);
    }

    private void requestCapture() {
        MediaProjectionManager manager =
                (MediaProjectionManager) getSystemService(
                        MEDIA_PROJECTION_SERVICE
                );

        startActivityForResult(manager.createScreenCaptureIntent(),
