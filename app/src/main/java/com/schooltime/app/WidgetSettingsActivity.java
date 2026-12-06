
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
import android.view.View;
import android.widget.*;

public class WidgetSettingsActivity extends Activity {

    SharedPreferences prefs;

    int selectedColor;
    int transparency;
    boolean glow;

    int[] colors = {
        0xFF3987FF,
        0xFF9B6BFF,
        0xFF00C8E8,
        0xFF36C98F,
        0xFFFF963D,
        0xFFFF5364,
        0xFFFF65B5,
        0xFFFFC857
    };

    String[] names = {
        "Синий", "Фиолетовый", "Голубой",
        "Зелёный", "Оранжевый", "Красный",
        "Розовый", "Золотой"
    };

    LinearLayout root;
    TextView preview;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        prefs = getSharedPreferences(
            "widget_design",
            MODE_PRIVATE
        );

        selectedColor = prefs.getInt(
            "color", colors[0]
        );

        transparency = prefs.getInt(
            "transparency", 90
        );

        glow = prefs.getBoolean("glow", true);

        buildScreen();
    }

    int dp(int value) {
        return (int) (
            value * getResources()
                .getDisplayMetrics().density
        );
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
            t.setTypeface(null, Typeface.BOLD);
        }

        return t;
    }

    void space(LinearLayout parent, int height) {
        View v = new View(this);
        parent.addView(v, new LinearLayout.LayoutParams(
            1, dp(height)
        ));
    }

    void buildScreen() {

        ScrollView scroll = new ScrollView(this);

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(22), dp(22), dp(22), dp(22));
        root.setBackground(shape(0xFF111827, 26));

        scroll.addView(root);
        setContentView(scroll);

        TextView title = makeText(
            "⚙ НАСТРОЙКИ ВИДЖЕТА",
            19, Color.WHITE, true
        );

        root.addView(title);

        space(root, 7);

        root.addView(makeText(
            "Настрой внешний вид SCHOOL TIME",
            12, 0xFF9AA8C0, false
        ));

        space(root, 20);

        root.addView(makeText(
            "ПРЕДПРОСМОТР",
            12, 0xFF9AA8C0, true
        ));

        space(root, 10);

        preview = makeText(
            "SCHOOL TIME\n\nСЕЙЧАС ИДЁТ УРОК\n\nМатематика",
            15, Color.WHITE, true
        );

        preview.setGravity(Gravity.CENTER);
        preview.setPadding(dp(15), dp(20), dp(15), dp(20));
        preview.setBackground(shape(selectedColor, 20));

        root.addView(preview,
            new LinearLayout.LayoutParams(
                -1, dp(125)
            )
        );

        space(root, 22);

        root.addView(makeText(
            "ЦВЕТ ВИДЖЕТА",
            13, Color.WHITE, true
        ));

        space(root, 10);

        for (int i = 0; i < colors.length; i++) {

            final int index = i;

            TextView colorButton = makeText(
                "●   " + names[i],
                14,
                colors[i],
                true
            );

            colorButton.setPadding(
                dp(13), dp(10), dp(13), dp(10)
            );

            colorButton.setBackground(
                shape(0xFF202D42, 13)
            );

            LinearLayout.LayoutParams p =
                new LinearLayout.LayoutParams(-1, -2);

            p.bottomMargin = dp(6);

            root.addView(colorButton, p);

            colorButton.setOnClickListener(v -> {
                selectedColor = colors[index];
                updatePreview();
            });
        }

        space(root, 17);

        root.addView(makeText(
            "ПРОЗРАЧНОСТЬ",
            13, Color.WHITE, true
        ));

        space(root, 5);

        TextView transparencyText = makeText(
            transparency + "%",
            12, 0xFF9AA8C0, false
        );

        root.addView(transparencyText);

        SeekBar transparencyBar = new SeekBar(this);
        transparencyBar.setMax(100);
        transparencyBar.setProgress(transparency);

        transparencyBar.setOnSeekBarChangeListener(
            new SeekBar.OnSeekBarChangeListener() {

                public void onProgressChanged(
                    SeekBar bar,
                    int value,
                    boolean user
                ) {
                    transparency = value;
                    transparencyText.setText(value + "%");
                    updatePreview();
                }

                public void onStartTrackingTouch(SeekBar bar) {}

                public void onStopTrackingTouch(SeekBar bar) {}
            }
        );

        root.addView(transparencyBar);

        space(root, 15);

        Switch glowSwitch = new Switch(this);
        glowSwitch.setText("Свечение");
        glowSwitch.setTextColor(Color.WHITE);
        glowSwitch.setChecked(glow);

        glowSwitch.setOnCheckedChangeListener(
            (button, checked) -> {
                glow = checked;
                updatePreview();
            }
        );

        root.addView(glowSwitch);

        space(root, 20);

        TextView apply = makeText(
            "СОХРАНИТЬ И ПРИМЕНИТЬ",
            14, Color.WHITE, true
        );

        apply.setGravity(Gravity.CENTER);
        apply.setBackground(shape(0xFF3987FF, 16));

        root.addView(apply,
            new LinearLayout.LayoutParams(-1, dp(52))
        );

        apply.setOnClickListener(v -> saveSettings());

        space(root, 9);

        TextView close = makeText(
            "Закрыть",
            13, 0xFF9AA8C0, true
        );

        close.setGravity(Gravity.CENTER);

        root.addView(close,
            new LinearLayout.LayoutParams(-1, dp(42))
        );

        close.setOnClickListener(v -> finish());

        updatePreview();
    }

    void updatePreview() {

        int alpha = (int) (255 * transparency / 100f);

        int color = Color.argb(
            alpha,
            Color.red(selectedColor),
            Color.green(selectedColor),
            Color.blue(selectedColor)
        );

        preview.setBackground(shape(color, 20));

        if (glow) {
            preview.setShadowLayer(
                dp(12), 0, 0, selectedColor
            );
        } else {
            preview.setShadowLayer(0, 0, 0, Color.TRANSPARENT);
        }
    }

    void saveSettings() {

        prefs.edit()
            .putInt("color", selectedColor)
            .putInt("transparency", transparency)
            .putBoolean("glow", glow)
            .apply();

        Intent intent = new Intent(
            this, SchoolWidget.class
        );

        intent.setAction(
            AppWidgetManager.ACTION_APPWIDGET_UPDATE
        );

        int[] ids = AppWidgetManager
            .getInstance(this)
            .getAppWidgetIds(
                new ComponentName(this, SchoolWidget.class)
            );

        intent.putExtra(
            AppWidgetManager.EXTRA_APPWIDGET_IDS,
            ids
        );

        sendBroadcast(intent);

        Toast.makeText(
            this,
            "Настройки сохранены",
            Toast.LENGTH_SHORT
        ).show();

        finish();
    }
}
