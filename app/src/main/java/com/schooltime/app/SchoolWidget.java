
package com.schooltime.app;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;

public class WidgetSettingsActivity extends Activity {

    private static final int PICK_IMAGE = 101;

    private SharedPreferences prefs;

    private int selectedColor = 0xFF3987FF;
    private int glowColor = 0xFF3987FF;
    private int transparency = 90;
    private int glowIntensity = 35;

    private int leftColor = 0xCC222D45;
    private int rightColor = 0xCC222D45;
    private int leftTransparency = 80;
    private int rightTransparency = 80;

    private String backgroundUri;

    private TextView transparencyValue;
    private TextView glowValue;
    private TextView leftTransparencyValue;
    private TextView rightTransparencyValue;

    private ImageView previewImage;
    private FrameLayout preview;

    private final int[] colors = {
        0xFF3987FF, 0xFF9B6BFF, 0xFF00C8E8,
        0xFF36C98F, 0xFFFF963D, 0xFFFF5364,
        0xFFFF65B5, 0xFFFFC857, Color.WHITE,
        Color.BLACK
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        prefs = getSharedPreferences("widget_design", MODE_PRIVATE);

        selectedColor = prefs.getInt("color", 0xFF3987FF);
        transparency = prefs.getInt("transparency", 90);
        glowColor = prefs.getInt("glow_color", 0xFF3987FF);
        glowIntensity = prefs.getInt("glow_intensity", 35);
        backgroundUri = prefs.getString("background_uri", null);

        leftColor = prefs.getInt("left_card_color", 0xCC222D45);
        rightColor = prefs.getInt("right_card_color", 0xCC222D45);
        leftTransparency = prefs.getInt("left_card_transparency", 80);
        rightTransparency = prefs.getInt("right_card_transparency", 80);

        buildScreen();
    }

    private void buildScreen() {

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setVerticalScrollBarEnabled(true);
        scroll.setOverScrollMode(View.OVER_SCROLL_IF_CONTENT_SCROLLS);
        scroll.setBackgroundColor(0xFF050505);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(18), dp(20), dp(18), dp(35));
        root.setClipToPadding(false);

        scroll.addView(root, new ScrollView.LayoutParams(
                ScrollView.LayoutParams.MATCH_PARENT,
                ScrollView.LayoutParams.WRAP_CONTENT
        ));

        TextView title = text("НАСТРОЙКА ВИДЖЕТА", 23, Color.WHITE);
        title.setTypeface(null, 1);
        root.addView(title);

        TextView subtitle = text(
                "Настрой внешний вид SCHOOL TIME",
                13, 0xFF999999
        );
        subtitle.setPadding(0, dp(6), 0, dp(18));
        root.addView(subtitle);

        preview = new FrameLayout(this);
        preview.setBackground(rounded(0xFF151515, 22));

        LinearLayout.LayoutParams previewParams =
                new LinearLayout.LayoutParams(-1, dp(150));
        previewParams.bottomMargin = dp(20);
        root.addView(preview, previewParams);

        previewImage = new ImageView(this);
        previewImage.setScaleType(ImageView.ScaleType.CENTER_CROP);

        preview.addView(previewImage,
                new FrameLayout.LayoutParams(-1, -1));

        TextView previewText = text(
                "SCHOOL TIME\n\nТВОЁ РАСПИСАНИЕ",
                16, Color.WHITE
        );
        previewText.setGravity(Gravity.CENTER);
        previewText.setTypeface(null, 1);

        preview.addView(previewText,
                new FrameLayout.LayoutParams(-1, -1));

        updatePreview();

        addSection(root, "ФОНОВОЕ ИЗОБРАЖЕНИЕ");

        Button chooseImage = button("ВЫБРАТЬ ИЗ ГАЛЕРЕИ");
        root.addView(chooseImage);

        chooseImage.setOnClickListener(v -> openImagePicker());

        Button removeImage = button("УБРАТЬ ИЗОБРАЖЕНИЕ");

        LinearLayout.LayoutParams removeParams =
                new LinearLayout.LayoutParams(-1, dp(48));
        removeParams.topMargin = dp(8);

        root.addView(removeImage, removeParams);

        removeImage.setOnClickListener(v -> {
            backgroundUri = null;
            updatePreview();
        });

        addSection(root, "ЦВЕТ ВИДЖЕТА");
        addColorGrid(root, 0);

        addSection(root, "ПРОЗРАЧНОСТЬ ФОНА");

        transparencyValue = text(
                transparency + "%",
                14, Color.WHITE
        );
        root.addView(transparencyValue);

        addSlider(root, transparency, 100, progress -> {
            transparency = progress;
            transparencyValue.setText(progress + "%");
            updatePreview();
        });

        addSection(root, "ЦВЕТ СВЕЧЕНИЯ");
        addColorGrid(root, 1);

        addSection(root, "СИЛА СВЕЧЕНИЯ");

        glowValue = text(
                glowIntensity + "%",
                14, Color.WHITE
        );
        root.addView(glowValue);

        addSlider(root, glowIntensity, 100, progress -> {
            glowIntensity = progress;
            glowValue.setText(progress + "%");
            updatePreview();
        });

        addSection(root, "ЛЕВЫЙ ОВАЛ · ТЕКУЩИЙ УРОК");

        addColorGrid(root, 2);

        leftTransparencyValue = text(
                leftTransparency + "%",
                14, Color.WHITE
        );
        root.addView(leftTransparencyValue);

        addSlider(root, leftTransparency, 100, progress -> {
            leftTransparency = progress;
            leftTransparencyValue.setText(progress + "%");
        });

        addSection(root, "ПРАВЫЙ ОВАЛ · СЛЕДУЮЩИЕ УРОКИ");

        addColorGrid(root, 3);

        rightTransparencyValue = text(
                rightTransparency + "%",
                14, Color.WHITE
        );
        root.addView(rightTransparencyValue);

        addSlider(root, rightTransparency, 100, progress -> {
            rightTransparency = progress;
            rightTransparencyValue.setText(progress + "%");
        });

        Button save = button("СОХРАНИТЬ ИЗМЕНЕНИЯ");

        LinearLayout.LayoutParams saveParams =
                new LinearLayout.LayoutParams(-1, dp(55));
        saveParams.topMargin = dp(25);
        saveParams.bottomMargin = dp(20);

        root.addView(save, saveParams);

        save.setOnClickListener(v -> saveSettings());

        setContentView(scroll);
    }

    private interface SliderChange {
        void onChange(int progress);
    }

    private void addSlider(
            LinearLayout root,
            int value,
            int max,
            SliderChange callback
    ) {
        SeekBar bar = new SeekBar(this);
        bar.setMax(max);
        bar.setProgress(value);

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(-1, dp(45));

        params.topMargin = dp(4);
        params.bottomMargin = dp(4);

        root.addView(bar, params);

        bar.setOnSeekBarChangeListener(
                new SeekBar.OnSeekBarChangeListener() {

                    @Override
                    public void onProgressChanged(
                            SeekBar seekBar,
                            int progress,
                            boolean fromUser
                    ) {
                        callback.onChange(progress);
                    }

                    @Override
                    public void onStartTrackingTouch(SeekBar seekBar) {}

                    @Override
                    public void onStopTrackingTouch(SeekBar seekBar) {}
                }
        );
    }

    // 0 — фон
    // 1 — свечение
    // 2 — левый овал
    // 3 — правый овал

    private void addColorGrid(LinearLayout root, int target) {

        LinearLayout grid = new LinearLayout(this);
        grid.setOrientation(LinearLayout.HORIZONTAL);
        grid.setGravity(Gravity.CENTER_VERTICAL);
        grid.setPadding(0, dp(8), 0, dp(8));

        root.addView(grid);

        for (int color : colors) {

            View colorButton = new View(this);

            GradientDrawable shape = new GradientDrawable();
            shape.setShape(GradientDrawable.OVAL);
            shape.setColor(color);
            shape.setStroke(dp(2), Color.WHITE);

            colorButton.setBackground(shape);

            LinearLayout.LayoutParams params =
                    new LinearLayout.LayoutParams(0, dp(34), 1);

            params.setMargins(dp(3), dp(3), dp(3), dp(3));

            grid.addView(colorButton, params);

            colorButton.setOnClickListener(v -> {

                if (target == 0) {
                    selectedColor = color;
                } else if (target == 1) {
                    glowColor = color;
                } else if (target == 2) {
                    leftColor = color;
                } else {
                    rightColor = color;
                }

                updatePreview();
            });
        }
    }

    private void openImagePicker() {

        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.setType("image/*");
        intent.addCategory(Intent.CATEGORY_OPENABLE);

        intent.addFlags(
                Intent.FLAG_GRANT_READ_URI_PERMISSION |
                Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION
        );

        startActivityForResult(intent, PICK_IMAGE);
    }

    @Override
    protected void onActivityResult(
            int requestCode,
            int resultCode,
            Intent data
    ) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PICK_IMAGE &&
                resultCode == RESULT_OK &&
                data != null &&
                data.getData() != null) {

            Uri uri = data.getData();

            try {
                getContentResolver().takePersistableUriPermission(
                        uri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION
                );
            } catch (Exception ignored) {}

            backgroundUri = uri.toString();
            updatePreview();
        }
    }

    private void updatePreview() {

        if (preview == null) return;

        preview.setBackground(rounded(selectedColor, 22));

        if (backgroundUri != null) {

            try {
                previewImage.setImageURI(Uri.parse(backgroundUri));
                previewImage.setVisibility(View.VISIBLE);
                previewImage.setAlpha(transparency / 100f);

            } catch (Exception e) {
                previewImage.setImageDrawable(null);
            }

        } else {

            previewImage.setImageDrawable(null);
            previewImage.setVisibility(View.GONE);
        }

        int alpha = (int) (glowIntensity * 1.8f);

        preview.setForeground(rounded(
                (glowColor & 0x00FFFFFF) | (alpha << 24),
                22
        ));
    }

    private void saveSettings() {

        prefs.edit()
                .putInt("color", selectedColor)
                .putInt("transparency", transparency)
                .putInt("glow_color", glowColor)
                .putInt("glow_intensity", glowIntensity)
                .putString("background_uri", backgroundUri)
                .putInt("left_card_color", leftColor)
                .putInt("right_card_color", rightColor)
                .putInt("left_card_transparency", leftTransparency)
                .putInt("right_card_transparency", rightTransparency)
                .apply();

        SchoolWidget.updateAll(this);

        finish();
    }

    private void addSection(LinearLayout root, String name) {

        TextView section = text(name, 13, 0xFFAAAAAA);
        section.setTypeface(null, 1);

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(-1, -2);

        params.topMargin = dp(20);
        params.bottomMargin = dp(5);

        root.addView(section, params);
    }

    private TextView text(String value, int size, int color) {

        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);

        return view;
    }

    private Button button(String value) {

        Button button = new Button(this);
        button.setText(value);
        button.setTextColor(Color.WHITE);
        button.setTextSize(12);
        button.setAllCaps(false);
        button.setBackground(rounded(0xFF202020, 16));

        return button;
    }

    private GradientDrawable rounded(int color, int radius) {

        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(dp(radius));

        return drawable;
    }

    private int dp(int value) {

        return (int) (value * getResources()
                .getDisplayMetrics().density);
    }
}
