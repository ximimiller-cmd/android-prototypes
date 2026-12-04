package com.example.prototype;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.graphics.Bitmap;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.hardware.display.DisplayManager;
import android.hardware.display.VirtualDisplay;
import android.media.Image;
import android.media.ImageReader;
import android.media.projection.MediaProjection;
import android.media.projection.MediaProjectionManager;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.SystemClock;
import android.util.DisplayMetrics;
import android.view.WindowManager;
import android.widget.Toast;

import java.io.File;
import java.io.FileOutputStream;
import java.nio.ByteBuffer;

public class CaptureService extends Service {

    private static final String CHANNEL_ID = "capture_test";
    private static final int NOTIFICATION_ID = 101;

    private final Handler handler =
            new Handler(Looper.getMainLooper());

    private MediaProjection projection;
    private VirtualDisplay virtualDisplay;
    private ImageReader imageReader;

    private long captureAfter;
    private boolean saved = false;
    private boolean started = false;

    private final MediaProjection.Callback projectionCallback =
            new MediaProjection.Callback() {
                @Override
                public void onStop() {
                    stopSelf();
                }
            };

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (started) {
            return START_NOT_STICKY;
        }

        if (intent == null) {
            stopSelf();
            return START_NOT_STICKY;
        }

        int resultCode = intent.getIntExtra("resultCode", 0);

        @SuppressWarnings("deprecation")
        Intent resultData = intent.getParcelableExtra("resultData");

        if (resultData == null) {
            stopSelf();
            return START_NOT_STICKY;
        }

        started = true;

        try {
            startCaptureForeground();

            MediaProjectionManager manager =
                    (MediaProjectionManager)
                            getSystemService(MEDIA_PROJECTION_SERVICE);

            if (manager == null) {
                throw new IllegalStateException(
                        "Служба захвата недоступна"
                );
            }

            projection = manager.getMediaProjection(
                    resultCode,
                    resultData
            );

            if (projection == null) {
                throw new IllegalStateException(
                        "Не удалось получить разрешение на захват"
                );
            }

            projection.registerCallback(
                    projectionCallback,
                    handler
            );

            startProjection();

            // Останавливаем тест, если кадр не пришёл за 20 секунд.
            handler.postDelayed(() -> {
                if (!saved) {
                    Toast.makeText(
                            this,
                            "Не удалось получить кадр",
                            Toast.LENGTH_LONG
                    ).show();

                    stopSelf();
                }
            }, 20000);

        } catch (Exception e) {
            Toast.makeText(
                    this,
                    "Ошибка захвата: " + e.getMessage(),
                    Toast.LENGTH_LONG
            ).show();

            stopSelf();
        }

        return START_NOT_STICKY;
    }

    private void startCaptureForeground() {
        NotificationManager manager =
                (NotificationManager)
                        getSystemService(NOTIFICATION_SERVICE);

        NotificationChannel channel = new NotificationChannel(
                CHANNEL_ID,
                "Тест захвата экрана",
                NotificationManager.IMPORTANCE_LOW
        );

        manager.createNotificationChannel(channel);

        Notification notification = new Notification.Builder(
                this,
                CHANNEL_ID
        )
                .setContentTitle("VOSIB: тест захвата")
                .setContentText(
                        "Через несколько секунд сохранится кадр"
                )
                .setSmallIcon(android.R.drawable.ic_menu_camera)
                .setOngoing(true)
                .build();

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(
                    NOTIFICATION_ID,
                    notification,
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION
            );
        } else {
            startForeground(NOTIFICATION_ID, notification);
        }
    }

    private void startProjection() {
        WindowManager wm =
                (WindowManager) getSystemService(WINDOW_SERVICE);

        int width;
        int height;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            Rect bounds = wm.getMaximumWindowMetrics().getBounds();
            width = bounds.width();
            height = bounds.height();
        } else {
            DisplayMetrics metrics = new DisplayMetrics();

            @SuppressWarnings("deprecation")
            android.view.Display display = wm.getDefaultDisplay();

            display.getRealMetrics(metrics);
            width = metrics.widthPixels;
            height = metrics.heightPixels;
        }

        int density =
                getResources().getDisplayMetrics().densityDpi;

        imageReader = ImageReader.newInstance(
                width,
                height,
                PixelFormat.RGBA_8888,
                2
        );

        captureAfter = SystemClock.elapsedRealtime() + 5000;

        imageReader.setOnImageAvailableListener(reader -> {
            Image image = null;

            try {
                image = reader.acquireLatestImage();

                if (image == null || saved) {
                    return;
                }

                if (SystemClock.elapsedRealtime() < captureAfter) {
                    return;
                }

                saved = true;
                saveImage(image);

                Toast.makeText(
                        this,
                        "Кадр сохранён. Вернись в VOSIB Захват.",
                        Toast.LENGTH_LONG
                ).show();

                stopSelf();

            } catch (Exception e) {
                Toast.makeText(
                        this,
                        "Ошибка сохранения: " + e.getMessage(),
                        Toast.LENGTH_LONG
                ).show();

                stopSelf();

            } finally {
                if (image != null) {
                    image.close();
                }
            }
        }, handler);

        virtualDisplay = projection.createVirtualDisplay(
                "VOSIB Capture",
                width,
                height,
                density,
                DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,
                imageReader.getSurface(),
                null,
                handler
        );
    }

    private void saveImage(Image image) throws Exception {
        Image.Plane plane = image.getPlanes()[0];
        ByteBuffer buffer = plane.getBuffer();

        int width = image.getWidth();
        int height = image.getHeight();
        int pixelStride = plane.getPixelStride();
        int rowStride = plane.getRowStride();

        int paddedWidth = width
                + (rowStride - pixelStride * width) / pixelStride;

        Bitmap padded = Bitmap.createBitmap(
                paddedWidth,
                height,
                Bitmap.Config.ARGB_8888
        );

        padded.copyPixelsFromBuffer(buffer);

        Bitmap cropped = Bitmap.createBitmap(
                padded,
                0,
                0,
                width,
                height
        );

        File file = new File(getFilesDir(), "capture.png");

        try (FileOutputStream stream = new FileOutputStream(file)) {
            if (!cropped.compress(
                    Bitmap.CompressFormat.PNG,
                    100,
                    stream
            )) {
                throw new IllegalStateException("PNG не сохранён");
            }
        } finally {
            if (cropped != padded) {
                cropped.recycle();
            }

            padded.recycle();
        }
    }

    @Override
    public void onDestroy() {
        handler.removeCallbacksAndMessages(null);

        if (virtualDisplay != null) {
            virtualDisplay.release();
            virtualDisplay = null;
        }

        if (imageReader != null) {
            imageReader.close();
            imageReader = null;
        }

        if (projection != null) {
            projection.unregisterCallback(projectionCallback);
            projection.stop();
            projection = null;
        }

        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
