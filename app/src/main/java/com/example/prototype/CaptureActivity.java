package com.example.prototype;

import android.app.Activity;
import android.content.Intent;
import android.graphics.BitmapFactory;
import android.media.projection.MediaProjectionManager;
import android.os.Bundle;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.io.File;

public class CaptureActivity extends Activity {

    private static final int REQUEST_CAPTURE = 100;

    private TextView status;
    private ImageView preview;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(24, 24, 24, 24);

        status = new TextView(this);
        status.setTextSize(16);
        status.setText(
                "Тест захвата одного кадра.\n" +
                "После разрешения открой игру за 5 секунд."
        );
        layout.addView(status);

        Button start = new Button(this);
        start.setText("Начать тест захвата");
        start.setOnClickListener(v -> requestCapture());
        layout.addView(start);

        Button refresh = new Button(this);
        refresh.setText("Показать последний кадр");
        refresh.setOnClickListener(v -> showLastCapture());
        layout.addView(refresh);

        preview = new ImageView(this);
        preview.setAdjustViewBounds(true);
        preview.setScaleType(ImageView.ScaleType.FIT_CENTER);

        layout.addView(
                preview,
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        0,
                        1
                )
        );

        setContentView(layout);
    }

    @Override
    protected void onResume() {
        super.onResume();
        showLastCapture();
    }

    private void requestCapture() {
        MediaProjectionManager manager =
                (MediaProjectionManager)
                        getSystemService(MEDIA_PROJECTION_SERVICE);

        if (manager == null) {
            status.setText("Служба захвата недоступна.");
            return;
        }

        startActivityForResult(
                manager.createScreenCaptureIntent(),
                REQUEST_CAPTURE
        );
    }

    @Override
    protected void onActivityResult(
            int requestCode,
            int resultCode,
            Intent data
    ) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode != REQUEST_CAPTURE) {
            return;
        }

        if (resultCode != RESULT_OK || data == null) {
            status.setText("Разрешение на захват не получено.");
            return;
        }

        // Удаляем старый кадр, чтобы не перепутать его с новым.
        new File(getFilesDir(), "capture.png").delete();
        preview.setImageDrawable(null);

        Intent service = new Intent(this, CaptureService.class);
        service.putExtra("resultCode", resultCode);
        service.putExtra("resultData", data);

        try {
            startForegroundService(service);
            status.setText(
                    "Захват запущен. Открой игру, подожди " +
                    "несколько секунд и вернись сюда."
            );
        } catch (RuntimeException e) {
            status.setText(
                    "Не удалось запустить захват: " + e.getMessage()
            );
        }
    }

    private void showLastCapture() {
        File file = new File(getFilesDir(), "capture.png");

        if (!file.exists()) {
            return;
        }

        preview.setImageBitmap(
                BitmapFactory.decodeFile(file.getAbsolutePath())
        );

        status.setText(
                "Последний кадр сохранён. " +
                "Проверь, видно ли на нём игру."
        );
    }
}
