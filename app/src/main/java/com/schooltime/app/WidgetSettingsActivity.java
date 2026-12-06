
package com.schooltime.app;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.*;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

public class WidgetEditorActivity extends Activity {

    SharedPreferences prefs;

    LinearLayout root;
    LinearLayout preview;
    TextView previewLeft;
    TextView previewRight;

    int bgColor = 0xFF111827;
    int bgAlpha = 90;
    int glowColor = 0xFF3987FF;
    int glowIntensity = 50;
    int cardColor = 0xFF26334D;
    int cardAlpha = 85;
    int cardRadius = 18;

    boolean glowEnabled = true;

    String backgroundMode = "black";
    String imagePath = "";

    final int[] colors = {
        0xFF3987FF,
        0xFF9B6BFF,
        0xFF00C8E8,
        0xFF36C98F,
        0xFFFF963D,
        0xFFFF5364,
        0xFFFFFFFF,
        0xFF000000
    };

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);

        prefs = getSharedPreferences(
            "widget_design",
            MODE_PRIVATE
        );

        loadSettings();
        buildEditor();
    }

    void loadSettings() {
        backgroundMode = prefs.getString(
            "background_mode", "black"
        );

        bgColor = prefs.getInt(
            "bg_color", 0xFF111827
        );

        bgAlpha = prefs.getInt(
            "bg_alpha", 90
        );

        glowEnabled = prefs.getBoolean(
            "glow_enabled", true
        );

        glowColor = prefs.getInt(
            "glow_color", 0xFF3987FF
        );

        glowIntensity = prefs.getInt(
            "glow_intensity", 50
        );

        cardColor = prefs.getInt(
            "card_color", 0xFF26334D
        );

        cardAlpha = prefs.getInt(
            "card_alpha", 85
        );

        cardRadius = prefs.getInt(
            "card_radius", 18
        );

        imagePath = prefs.getString(
            "image_path", ""
        );
    }

    int dp(float value) {
        return (int)(value *
            getResources().getDisplayMetrics().density);
    }

    GradientDrawable shape(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        return d;
    }

    TextView makeText(
        String value,
        int size,
        int color,
        boolean bold
    ) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);

        if (bold) {
            t.setTypeface(null, 1);
        }

        return t;
    }

    void space(int height) {
        View v = new View(this);
        root.addView(v, new LinearLayout.LayoutParams(
            1, dp(height)
        ));
    }

    void section(String name) {
        space(20);

        root.addView(makeText(
            name, 15, Color.WHITE, true
        ));

        space(10);
    }

    void button(
        String name,
        Runnable action
    ) {
        TextView b = makeText(
            name, 14, Color.WHITE, true
        );

        b.setGravity(Gravity.CENTER);
        b.setPadding(dp(12), dp(14), dp(12), dp(14));
        b.setBackground(shape(0xFF202C43, 14));

        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(
                -1, -2
            );

        p.bottomMargin = dp(8);

        root.addView(b, p);

        b.setOnClickListener(v -> action.run());
    }

    void buildEditor() {

        ScrollView scroll = new ScrollView(this);

        scroll.setBackgroundColor(0xFF0B1020);

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(
            dp(20), dp(25), dp(20), dp(30)
        );

        scroll.addView(root);
        setContentView(scroll);

        root.addView(makeText(
            "WIDGET STUDIO", 25, Color.WHITE, true
        ));

        root.addView(makeText(
            "Настрой внешний вид своего виджета",
            13, 0xFF9AA8C0, false
        ));

        section("ПРЕДПРОСМОТР");

        preview = new LinearLayout(this);
        preview.setOrientation(LinearLayout.HORIZONTAL);
        preview.setPadding(dp(10), dp(10), dp(10), dp(10));
        preview.setMinimumHeight(dp(155));

        previewLeft = makeText(
            "SCHOOL TIME\n\nСЕЙЧАС УРОК\n\nМатематика",
            12, Color.WHITE, true
        );

        previewRight = makeText(
            "СЛЕДУЮЩИЕ\n\n2. Русский\n09:50 — 10:30",
            11, Color.WHITE, false
        );

        previewLeft.setGravity(Gravity.CENTER_VERTICAL);
        previewRight.setGravity(Gravity.CENTER_VERTICAL);

        previewLeft.setPadding(dp(10), dp(10), dp(10), dp(10));
        previewRight.setPadding(dp(10), dp(10), dp(10), dp(10));

        preview.addView(
            previewLeft,
            new LinearLayout.LayoutParams(
                0, dp(135), 1.15f
            )
        );

        preview.addView(
            previewRight,
            new LinearLayout.LayoutParams(
                0, dp(135), 0.85f
            )
        );

        root.addView(preview);

        section("ФОН ВИДЖЕТА");

        button("ЧЁРНЫЙ", () -> {
            backgroundMode = "black";
            bgColor = Color.BLACK;
            updatePreview();
        });

        button("БЕЛЫЙ", () -> {
            backgroundMode = "white";
            bgColor = Color.WHITE;
            updatePreview();
        });

        button("ПРОЗРАЧНЫЙ", () -> {
            backgroundMode = "transparent";
            bgColor = Color.TRANSPARENT;
            updatePreview();
        });

        button("ПОЛУПРОЗРАЧНЫЙ ЧЁРНЫЙ", () -> {
            backgroundMode = "black";
            bgColor = Color.BLACK;
            bgAlpha = 55;
            updatePreview();
        });

        button("ГРАДИЕНТ", () -> {
            backgroundMode = "gradient";
            updatePreview();
        });

        button("ВЫБРАТЬ ФОТО ИЗ ГАЛЕРЕИ", () -> {
            Intent intent = new Intent(
                Intent.ACTION_OPEN_DOCUMENT
            );

            intent.setType("image/*");
            intent.addCategory(Intent.CATEGORY_OPENABLE);

            startActivityForResult(intent, 501);
        });

        section("ПРОЗРАЧНОСТЬ ФОНА");

        addSlider(
            "Прозрачность",
            0, 100, bgAlpha,
            value -> {
                bgAlpha = value;
                updatePreview();
            }
        );

        section("СВЕЧЕНИЕ");

        Switch glowSwitch = new Switch(this);
        glowSwitch.setText("Включить свечение");
        glowSwitch.setTextColor(Color.WHITE);
        glowSwitch.setChecked(glowEnabled);

        glowSwitch.setOnCheckedChangeListener(
            (button, checked) -> {
                glowEnabled = checked;
                updatePreview();
            }
        );

        root.addView(glowSwitch);

        button("ИЗМЕНИТЬ ЦВЕТ СВЕЧЕНИЯ", () -> {
            glowColor = nextColor(glowColor);
            updatePreview();
        });

        addSlider(
            "Сила свечения",
            0, 100, glowIntensity,
            value -> {
                glowIntensity = value;
                updatePreview();
            }
        );

        section("КАРТОЧКИ РАСПИСАНИЯ");

        button("ИЗМЕНИТЬ ЦВЕТ КАРТОЧЕК", () -> {
            cardColor = nextColor(cardColor);
            updatePreview();
        });

        addSlider(
            "Прозрачность карточек",
            0, 100, cardAlpha,
            value -> {
                cardAlpha = value;
                updatePreview();
            }
        );

        addSlider(
            "Закругление углов",
            0, 40, cardRadius,
            value -> {
                cardRadius = value;
                updatePreview();
            }
        );

        space(25);

        button("СОХРАНИТЬ И ПРИМЕНИТЬ", () -> {
            saveSettings();
        });

        button("ОТМЕНА", () -> finish());
    }

    interface SliderCallback {
        void changed(int value);
    }

    void addSlider(
        String title,
        int min,
        int max,
        int current,
        SliderCallback callback
    ) {
        TextView label = makeText(
            title + ": " + current,
            13, 0xFFD7DFFF, false
        );

        root.addView(label);

        SeekBar seek = new SeekBar(this);
        seek.setMax(max - min);
        seek.setProgress(
            Math.max(0, Math.min(max - min, current - min))
        );

        seek.setOnSeekBarChangeListener(
            new SeekBar.OnSeekBarChangeListener() {

                @Override
                public void onProgressChanged(
                    SeekBar bar,
                    int progress,
                    boolean fromUser
                ) {
                    int value = progress + min;
                    label.setText(title + ": " + value);

                    if (fromUser) {
                        callback.changed(value);
                    }
                }

                @Override
                public void onStartTrackingTouch(SeekBar bar) {
                }

                @Override
                public void onStopTrackingTouch(SeekBar bar) {
                }
            }
        );

        root.addView(seek);
    }

    int nextColor(int current) {
        for (int i = 0; i < colors.length; i++) {
            if (colors[i] == current) {
                return colors[(i + 1) % colors.length];
            }
        }

        return colors[0];
    }

    int withAlpha(int color, int percent) {
        int alpha = (int)(
            255 * Math.max(0, Math.min(100, percent)) / 100f
        );

        return Color.argb(
            alpha,
            Color.red(color),
            Color.green(color),
            Color.blue(color)
        );
    }

    void updatePreview() {

        int background;

        if (backgroundMode.equals("white")) {
            background = withAlpha(Color.WHITE, bgAlpha);
        } else if (backgroundMode.equals("transparent")) {
            background = Color.TRANSPARENT;
        } else if (backgroundMode.equals("gradient")) {
            GradientDrawable g = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[] {
                    glowColor,
                    0xFF101827
                }
            );

            g.setCornerRadius(dp(20));
            preview.setBackground(g);
            background = Color.TRANSPARENT;
        } else {
            background = withAlpha(bgColor, bgAlpha);
        }

        if (!backgroundMode.equals("gradient")) {
            preview.setBackground(shape(background, 20));
        }

        int card = withAlpha(cardColor, cardAlpha);

        previewLeft.setBackground(shape(card, cardRadius));
        previewRight.setBackground(shape(card, cardRadius));

        if (backgroundMode.equals("photo") &&
                imagePath != null &&
                !imagePath.isEmpty()) {

            Bitmap bitmap = BitmapFactory.decodeFile(imagePath);

            if (bitmap != null) {
                preview.setBackground(
                    new android.graphics.drawable.BitmapDrawable(
                        getResources(), bitmap
                    )
                );
            }
        }
    }

    void saveSettings() {

        prefs.edit()
            .putString("background_mode", backgroundMode)
            .putInt("bg_color", bgColor)
            .putInt("bg_alpha", bgAlpha)
            .putBoolean("glow_enabled", glowEnabled)
            .putInt("glow_color", glowColor)
            .putInt("glow_intensity", glowIntensity)
            .putInt("card_color", cardColor)
            .putInt("card_alpha", cardAlpha)
            .putInt("card_radius", cardRadius)
            .putString("image_path", imagePath)
            .apply();

        Intent refresh = new Intent(
            this,
            SchoolWidget.class
        );

        refresh.setAction(
            "com.schooltime.app.REFRESH_WIDGET"
        );

        sendBroadcast(refresh);

        Toast.makeText(
            this,
            "Оформление виджета сохранено",
            Toast.LENGTH_SHORT
        ).show();

        finish();
    }

    @Override
    protected void onActivityResult(
        int requestCode,
        int resultCode,
        Intent data
    ) {
        super.onActivityResult(
            requestCode, resultCode, data
        );

        if (requestCode == 501 &&
                resultCode == RESULT_OK &&
                data != null &&
                data.getData() != null) {

            try {
                InputStream input = getContentResolver()
                    .openInputStream(data.getData());

                Bitmap bitmap = BitmapFactory.decodeStream(input);

                if (input != null) {
                    input.close();
                }

                if (bitmap == null) {
                    throw new Exception("Не удалось открыть фотографию");
                }

                File file = new File(
                    getFilesDir(),
                    "widget_background.png"
                );

                FileOutputStream output =
                    new FileOutputStream(file);

                bitmap.compress(
                    Bitmap.CompressFormat.PNG,
                    100,
                    output
                );

                output.close();
                bitmap.recycle();

                imagePath = file.getAbsolutePath();
                backgroundMode = "photo";

                updatePreview();

                Toast.makeText(
                    this,
                    "Фон выбран",
                    Toast.LENGTH_SHORT
                ).show();

            } catch (Exception e) {

                Toast.makeText(
                    this,
                    "Ошибка фото: " + e.getMessage(),
                    Toast.LENGTH_LONG
                ).show();
            }
        }
    }
}
