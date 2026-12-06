
package com.schooltime.app;

import android.app.Activity;
import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;

public class WidgetSettingsActivity extends Activity {

    int selectedColor = 0xFF3987FF;
    int transparency = 90;

    SharedPreferences prefs;
    LinearLayout root;
    TextView preview;
    TextView transparencyLabel;

    int[] colors = {
        0xFF3987FF,
        0xFF9B6BFF,
        0xFF00C8E8,
        0xFF36C98F,
        0xFFFF963D,
        0xFFFF5364,
        0xFFFF65B5,
        0xFFFFC857,
        0xFFFFFFFF,
        0xFF111111
    };

    String[] names = {
        "Синий", "Фиолетовый", "Голубой",
        "Зелёный", "Оранжевый", "Красный",
        "Розовый", "Золотой", "Белый", "Чёрный"
    };

    int dp(float value) {
        return (int) (value *
                getResources().getDisplayMetrics().density);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        prefs = getSharedPreferences(
                "widget_design",
                MODE_PRIVATE
        );

        selectedColor = prefs.getInt(
                "color", 0xFF3987FF
        );

        transparency = prefs.getInt(
                "transparency", 90
        );

        getWindow().setStatusBarColor(0xFF0B1020);
        getWindow().setNavigationBarColor(0xFF0B1020);

        buildScreen();
    }

    GradientDrawable shape(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        return d;
    }

    TextView makeText(String value, int size) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(Color.WHITE);
        return t;
    }

    void space(int height) {
        TextView v = new TextView(this);
        root.addView(v, new LinearLayout.LayoutParams(
                1, dp(height)
        ));
    }

    void buildScreen() {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20), dp(25), dp(20), dp(25));
        root.setBackgroundColor(0xFF0B1020);

        setContentView(root);

        TextView title = makeText(
                "НАСТРОЙКА ВИДЖЕТА", 23
        );
        title.setTypeface(null, Typeface.BOLD);
        root.addView(title);

        space(7);

        TextView subtitle = makeText(
                "Измени внешний вид SCHOOL TIME",
                13
        );
        subtitle.setTextColor(0xFF9AA8C0);
        root.addView(subtitle);

        space(25);

        TextView previewTitle = makeText(
                "ПРЕДПРОСМОТР", 13
        );
        previewTitle.setTextColor(0xFF9AA8C0);
        root.addView(previewTitle);

        space(10);

        preview = makeText(
                "SCHOOL TIME\n\n" +
                "СЕЙЧАС ИДЁТ УРОК\n\n" +
                "Математика\n\n" +
                "09:00 — 09:45",
                16
        );

        preview.setGravity(Gravity.CENTER);
        preview.setPadding(
                dp(15), dp(20), dp(15), dp(20)
        );

        updatePreview();

        root.addView(preview,
                new LinearLayout.LayoutParams(
                        -1, dp(155)
                ));

        space(25);

        TextView colorTitle = makeText(
                "ЦВЕТ ВИДЖЕТА", 15
        );
        colorTitle.setTypeface(null, Typeface.BOLD);
        root.addView(colorTitle);

        space(12);

        for (int i = 0; i < colors.length; i++) {
            final int index = i;

            Button colorButton = new Button(this);
            colorButton.setText(
                    names[i] +
                    (selectedColor == colors[i] ? "  ✓" : "")
            );

            colorButton.setTextColor(Color.WHITE);
            colorButton.setBackgroundColor(colors[i]);

            LinearLayout.LayoutParams lp =
                    new LinearLayout.LayoutParams(-1, dp(48));

            lp.bottomMargin = dp(7);

            root.addView(colorButton, lp);

            colorButton.setOnClickListener(v -> {
                selectedColor = colors[index];
                updatePreview();
                buildScreen();
            });
        }

        space(20);

        transparencyLabel = makeText(
                "ПРОЗРАЧНОСТЬ: " + transparency + "%",
                15
        );
        transparencyLabel.setTypeface(null, Typeface.BOLD);
        root.addView(transparencyLabel);

        SeekBar seekBar = new SeekBar(this);
        seekBar.setMax(100);
        seekBar.setProgress(transparency);

        root.addView(seekBar);

        seekBar.setOnSeekBarChangeListener(
                new SeekBar.OnSeekBarChangeListener() {
                    @Override
                    public void onProgressChanged(
                            SeekBar bar,
                            int progress,
                            boolean fromUser
                    ) {
                        transparency = progress;
                        transparencyLabel.setText(
                                "ПРОЗРАЧНОСТЬ: " +
                                transparency + "%"
                        );
                        updatePreview();
                    }

                    @Override
                    public void onStartTrackingTouch(
                            SeekBar bar
                    ) {}

                    @Override
                    public void onStopTrackingTouch(
                            SeekBar bar
                    ) {}
                }
        );

        space(25);

        Button save = new Button(this);
        save.setText("СОХРАНИТЬ И ПРИМЕНИТЬ");
        save.setTextColor(Color.WHITE);
        save.setBackgroundColor(0xFF3987FF);

        root.addView(save,
                new LinearLayout.LayoutParams(
                        -1, dp(55)
                ));

        save.setOnClickListener(v -> saveSettings());
    }

    void updatePreview() {
        if (preview == null) return;

        int alpha = (int) (
                255 * transparency / 100f
        );

        int color = Color.argb(
                alpha,
                Color.red(selectedColor),
                Color.green(selectedColor),
                Color.blue(selectedColor)
        );

        preview.setBackground(shape(color, 24));
    }

    void saveSettings() {
        prefs.edit()
                .putInt("color", selectedColor)
                .putInt("transparency", transparency)
                .apply();

        Intent intent = new Intent(this, SchoolWidget.class);

        intent.setAction(
                AppWidgetManager.ACTION_APPWIDGET_UPDATE
        );

        int[] ids = AppWidgetManager
                .getInstance(this)
                .getAppWidgetIds(
                        new ComponentName(
                                this, SchoolWidget.class
                        )
                );

        intent.putExtra(
                AppWidgetManager.EXTRA_APPWIDGET_IDS,
                ids
        );

        sendBroadcast(intent);

        finish();
    }
}
