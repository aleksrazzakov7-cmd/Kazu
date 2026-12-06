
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
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;

import java.util.ArrayList;

public class WidgetSettingsActivity extends Activity {

    int selectedColor = 0xFF3987FF;
    int transparency = 90;

    SharedPreferences prefs;

    LinearLayout root;
    TextView preview;
    TextView transparencyLabel;

    ArrayList<Button> colorButtons = new ArrayList<>();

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
        "СИНИЙ", "ФИОЛЕТОВЫЙ",
        "ГОЛУБОЙ", "ЗЕЛЁНЫЙ",
        "ОРАНЖЕВЫЙ", "КРАСНЫЙ",
        "РОЗОВЫЙ", "ЗОЛОТОЙ",
        "БЕЛЫЙ", "ЧЁРНЫЙ"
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

        root.addView(v,
                new LinearLayout.LayoutParams(
                        1, dp(height)
                ));
    }

    boolean isLight(int color) {
        double brightness =
                (Color.red(color) * 0.299) +
                (Color.green(color) * 0.587) +
                (Color.blue(color) * 0.114);

        return brightness > 160;
    }

    void buildScreen() {

        LinearLayout screen = new LinearLayout(this);
        screen.setOrientation(LinearLayout.VERTICAL);
        screen.setBackgroundColor(0xFF0B1020);
        screen.setPadding(
                dp(18), dp(15), dp(18), dp(12)
        );

        setContentView(screen);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);

        screen.addView(scroll,
                new LinearLayout.LayoutParams(
                        -1, 0, 1
                ));

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);

        scroll.addView(root);

        TextView title = makeText(
                "НАСТРОЙКА ВИДЖЕТА", 23
        );
        title.setTypeface(null, Typeface.BOLD);
        root.addView(title);

        space(7);

        TextView subtitle = makeText(
                "Создай свой стиль SCHOOL TIME",
                14
        );
        subtitle.setTextColor(0xFF9AA8C0);
        root.addView(subtitle);

        space(24);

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
        preview.setTypeface(null, Typeface.BOLD);
        preview.setPadding(
                dp(15), dp(20), dp(15), dp(20)
        );

        root.addView(preview,
                new LinearLayout.LayoutParams(
                        -1, dp(155)
                ));

        updatePreview();

        space(25);

        TextView colorTitle = makeText(
                "ЦВЕТ ВИДЖЕТА", 15
        );
        colorTitle.setTypeface(null, Typeface.BOLD);
        root.addView(colorTitle);

        space(12);

        colorButtons.clear();

        LinearLayout grid = new LinearLayout(this);
        grid.setOrientation(LinearLayout.VERTICAL);
        root.addView(grid);

        for (int i = 0; i < colors.length; i += 2) {

            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);

            LinearLayout.LayoutParams rowParams =
                    new LinearLayout.LayoutParams(
                            -1, dp(55)
                    );

            rowParams.bottomMargin = dp(9);
            grid.addView(row, rowParams);

            addColorButton(row, i);

            if (i + 1 < colors.length) {
                addColorButton(row, i + 1);
            }
        }

        space(18);

        transparencyLabel = makeText(
                "ПРОЗРАЧНОСТЬ: " +
                transparency + "%",
                15
        );

        transparencyLabel.setTypeface(
                null, Typeface.BOLD
        );

        root.addView(transparencyLabel);

        space(8);

        SeekBar seekBar = new SeekBar(this);
        seekBar.setMax(100);
        seekBar.setProgress(transparency);

        root.addView(seekBar,
                new LinearLayout.LayoutParams(
                        -1, dp(45)
                ));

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

        TextView info = makeText(
                "Изменения применятся после сохранения",
                12
        );

        info.setTextColor(0xFF9AA8C0);
        info.setGravity(Gravity.CENTER);
        root.addView(info);

        // Кнопка сохранения закреплена внизу экрана

        Button save = new Button(this);
        save.setText("СОХРАНИТЬ И ПРИМЕНИТЬ");
        save.setTextColor(Color.WHITE);
        save.setTextSize(15);
        save.setTypeface(null, Typeface.BOLD);
        save.setBackground(shape(0xFF3987FF, 16));

        LinearLayout.LayoutParams saveParams =
                new LinearLayout.LayoutParams(
                        -1, dp(58)
                );

        saveParams.topMargin = dp(10);

        screen.addView(save, saveParams);

        save.setOnClickListener(v -> saveSettings());
    }

    void addColorButton(LinearLayout row, int index) {

        Button button = new Button(this);

        button.setText(names[index]);
        button.setTextSize(12);
        button.setTypeface(null, Typeface.BOLD);

        LinearLayout.LayoutParams lp =
                new LinearLayout.LayoutParams(
                        0, -1, 1
                );

        lp.setMargins(dp(4), 0, dp(4), 0);

        row.addView(button, lp);

        colorButtons.add(button);

        button.setOnClickListener(v -> {
            selectedColor = colors[index];

            updatePreview();
            updateColorButtons();
        });
    }

    void updateColorButtons() {

        for (int i = 0; i < colorButtons.size(); i++) {

            Button button = colorButtons.get(i);

            button.setText(
                    names[i] +
                    (selectedColor == colors[i] ? "  ✓" : "")
            );

            button.setTextColor(
                    isLight(colors[i])
                            ? Color.BLACK
                            : Color.WHITE
            );

            button.setBackground(
                    shape(colors[i], 13)
            );
        }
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

        Intent intent = new Intent(
                this, SchoolWidget.class
        );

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
