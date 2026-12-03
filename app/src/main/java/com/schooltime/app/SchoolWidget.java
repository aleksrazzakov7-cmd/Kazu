
package com.schooltime.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.content.SharedPreferences;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.widget.*;

public class MainActivity extends Activity {

    LinearLayout root;
    int accent;
    boolean gradient;
    boolean light;
    SharedPreferences prefs;

    String[] themeNames = {
        "Синий", "Фиолетовый", "Голубой",
        "Зелёный", "Оранжевый", "Красный",
        "Розовый", "Золотой", "Ледяной",
        "Монохром"
    };

    int[] colors = {
        0xFF3987FF, 0xFF9B6BFF, 0xFF00C8E8,
        0xFF36C98F, 0xFFFF963D, 0xFFFF5364,
        0xFFFF65B5, 0xFFFFC857, 0xFF8DEBFF,
        0xFFB8B8C8
    };

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);

        prefs = getSharedPreferences("design", MODE_PRIVATE);

        accent = prefs.getInt("accent", colors[0]);
        gradient = prefs.getBoolean("gradient", true);
        light = prefs.getBoolean("light", false);

        getWindow().setStatusBarColor(bg());
        getWindow().setNavigationBarColor(bg());

        buildScreen();
    }

    int bg() {
        return light ? 0xFFF1F4FA : 0xFF0B1020;
    }

    int cardColor() {
        return light ? 0xFFFFFFFF : 0xFF151D32;
    }

    int textColor() {
        return light ? 0xFF172033 : Color.WHITE;
    }

    int mutedColor() {
        return light ? 0xFF68758A : 0xFF9AA8C0;
    }

    int dp(float v) {
        return (int)(v * getResources()
            .getDisplayMetrics().density);
    }

    GradientDrawable shape(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        return d;
    }

    GradientDrawable gradientShape() {
        GradientDrawable d = new GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            new int[] { accent, darken(accent) }
        );
        d.setCornerRadius(dp(25));
        return d;
    }

    int darken(int color) {
        return Color.rgb(
            (int)(Color.red(color) * 0.55),
            (int)(Color.green(color) * 0.55),
            (int)(Color.blue(color) * 0.55)
        );
    }

    TextView text(String value, int size,
                  int color, boolean bold) {

        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);

        if (bold) {
            t.setTypeface(null, Typeface.BOLD);
        }

        return t;
    }

    LinearLayout column() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }

    LinearLayout.LayoutParams params(int width, int height) {
        return new LinearLayout.LayoutParams(width, height);
    }

    void buildScreen() {

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(bg());

        root = column();
        root.setPadding(dp(20), dp(24), dp(20), dp(30));

        scroll.addView(root);
        setContentView(scroll);

        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);

        LinearLayout titles = column();

        titles.addView(text(
            "SCHOOL TIME", 25, textColor(), true
        ));

        TextView subtitle = text(
            "ТВОЙ ШКОЛЬНЫЙ ПОМОЩНИК",
            10, mutedColor(), true
        );

        subtitle.setPadding(0, dp(4), 0, 0);
        titles.addView(subtitle);

        header.addView(titles,
            new LinearLayout.LayoutParams(0, -2, 1));

        TextView settings = text("⚙", 27, accent, true);
        settings.setGravity(Gravity.CENTER);
        settings.setBackground(shape(cardColor(), 16));
        settings.setOnClickListener(v -> showSettings());

        header.addView(settings, params(dp(52), dp(52)));
        root.addView(header);

        addSpace(25);

        LinearLayout hero = column();
        hero.setPadding(dp(22), dp(22), dp(22), dp(22));

        hero.setBackground(
            gradient ? gradientShape() : shape(accent, 25)
        );

        hero.addView(text(
            "СЕГОДНЯ", 12, 0xFFE5EDFF, true
        ));

        TextView time = text(
            "09:00 — 15:10", 27, Color.WHITE, true
        );

        time.setPadding(0, dp(10), 0, dp(6));
        hero.addView(time);

        hero.addView(text(
            "Расписание на день",
            13, 0xFFE5EDFF, false
        ));

        root.addView(hero, params(-1, -2));

        addSpace(20);

        TextView importButton = text(
            "＋  ИМПОРТИРОВАТЬ РАСПИСАНИЕ",
            14, Color.WHITE, true
        );

        importButton.setGravity(Gravity.CENTER);
        importButton.setBackground(shape(accent, 17));

        importButton.setOnClickListener(
            v -> ScheduleImport.open(this)
        );

        root.addView(importButton, params(-1, dp(55)));

        addSpace(24);

        LinearLayout section = new LinearLayout(this);
        section.setGravity(Gravity.CENTER_VERTICAL);

        section.addView(
            text("РАСПИСАНИЕ", 16, textColor(), true),
            new LinearLayout.LayoutParams(0, -2, 1)
        );

        section.addView(text("УРОКИ", 11, accent, true));
        root.addView(section);

        addSpace(12);

        SharedPreferences schedule = getSharedPreferences(
            "schedule", MODE_PRIVATE
        );

        String saved = schedule.getString("schedule_data", "");

        if (!saved.isEmpty()) {

            String[] lines = saved.split("\n");

            for (String line : lines) {

                String[] parts = line.split("\\|", -1);

                if (parts.length >= 5) {

                    addLessonCard(
                        parts[1],
                        parts[2],
                        parts[3],
                        parts[4]
                    );
                }
            }

        } else {

            String[][] lessons = {
                {"1", "09:00", "09:40"},
                {"2", "09:50", "10:30"},
                {"3", "10:50", "11:30"},
                {"4", "11:50", "12:30"},
                {"5", "12:50", "13:30"},
                {"6", "13:40", "14:20"},
                {"7", "14:30", "15:10"}
            };

            for (String[] lesson : lessons) {
                addLessonCard(
                    lesson[0],
                    "Урок " + lesson[0],
                    lesson[1],
                    lesson[2]
                );
            }
        }

        addSpace(18);

        TextView design = text(
            "⚙  НАСТРОИТЬ ОФОРМЛЕНИЕ",
            14, Color.WHITE, true
        );

        design.setGravity(Gravity.CENTER);
        design.setBackground(shape(accent, 17));
        design.setOnClickListener(v -> showSettings());

        root.addView(design, params(-1, dp(55)));
    }

    void addLessonCard(
        String numberText,
        String subject,
        String start,
        String end
    ) {

        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(15), dp(13), dp(15), dp(13));
        row.setBackground(shape(cardColor(), 17));

        TextView number = text(
            numberText, 17, accent, true
        );

        number.setGravity(Gravity.CENTER);
        number.setBackground(
            shape(light ? 0xFFE7EEFF : 0xFF202D49, 12)
        );

        row.addView(number, params(dp(39), dp(39)));

        LinearLayout info = column();
        info.setPadding(dp(13), 0, 0, 0);

        info.addView(text(
            subject, 15, textColor(), true
        ));

        info.addView(text(
            start + " — " + end,
            12, mutedColor(), false
        ));

        row.addView(
            info,
            new LinearLayout.LayoutParams(0, -2, 1)
        );

        row.addView(text("●", 10, accent, true));

        LinearLayout.LayoutParams rp = params(-1, -2);
        rp.bottomMargin = dp(9);

        root.addView(row, rp);
    }

    void addSpace(int height) {
        View space = new View(this);
        root.addView(space, params(1, dp(height)));
    }

    void showSettings() {

        LinearLayout panel = column();

        panel.setPadding(dp(20), dp(12), dp(20), dp(12));
        panel.setBackgroundColor(bg());

        panel.addView(text(
            "Цветовая тема", 17, textColor(), true
        ));

        addDialogSpace(panel, 12);

        for (int i = 0; i < themeNames.length; i++) {

            final int index = i;

            LinearLayout item = new LinearLayout(this);
            item.setGravity(Gravity.CENTER_VERTICAL);
            item.setPadding(dp(10), dp(9), dp(10), dp(9));

            View dot = new View(this);
            dot.setBackground(shape(colors[i], 30));

            item.addView(dot, params(dp(28), dp(28)));

            TextView name = text(
                themeNames[i], 15, textColor(), false
            );

            name.setPadding(dp(12), 0, 0, 0);

            item.addView(
                name,
                new LinearLayout.LayoutParams(0, -2, 1)
            );

            if (accent == colors[i]) {
                item.addView(text("✓", 18, accent, true));
            }

            item.setOnClickListener(v -> {
                accent = colors[index];

                prefs.edit()
                    .putInt("accent", accent)
                    .apply();

                buildScreen();
                updateWidget();
            });

            panel.addView(item);
        }

        addDialogSpace(panel, 15);

        Switch gradientSwitch = new Switch(this);
        gradientSwitch.setText("Градиент");
        gradientSwitch.setTextColor(textColor());
        gradientSwitch.setChecked(gradient);

        gradientSwitch.setOnCheckedChangeListener(
            (button, checked) -> {
                gradient = checked;

                prefs.edit()
                    .putBoolean("gradient", gradient)
                    .apply();

                buildScreen();
                updateWidget();
            }
        );

        panel.addView(gradientSwitch);

        addDialogSpace(panel, 12);

        Switch lightSwitch = new Switch(this);
        lightSwitch.setText("Светлая тема");
        lightSwitch.setTextColor(textColor());
        lightSwitch.setChecked(light);

        lightSwitch.setOnCheckedChangeListener(
            (button, checked) -> {
                light = checked;

                prefs.edit()
                    .putBoolean("light", light)
                    .apply();

                getWindow().setStatusBarColor(bg());
                getWindow().setNavigationBarColor(bg());

                buildScreen();
                updateWidget();
            }
        );

        panel.addView(lightSwitch);

        ScrollView sc = new ScrollView(this);
        sc.addView(panel);

        new AlertDialog.Builder(this)
            .setTitle("Оформление")
            .setView(sc)
            .setPositiveButton("Готово", null)
            .show();
    }

    void addDialogSpace(LinearLayout panel, int height) {
        View v = new View(this);
        panel.addView(v, params(1, dp(height)));
    }

    void updateWidget() {

        int[] ids = AppWidgetManager
            .getInstance(this)
            .getAppWidgetIds(
                new ComponentName(this, SchoolWidget.class)
            );

        Intent intent = new Intent(
            this, SchoolWidget.class
        );

        intent.setAction(
            AppWidgetManager.ACTION_APPWIDGET_UPDATE
        );

        intent.putExtra(
            AppWidgetManager.EXTRA_APPWIDGET_IDS,
            ids
        );

        sendBroadcast(intent);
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

        if (requestCode == ScheduleImport.REQUEST_CODE
                && resultCode == RESULT_OK
                && data != null) {

            try {

                String result = ScheduleImport.read(
                    this, data.getData()
                );

                SharedPreferences schedule =
                    getSharedPreferences(
                        "schedule", MODE_PRIVATE
                    );

                schedule.edit()
                    .putString("schedule_data", result)
                    .apply();

                buildScreen();
                updateWidget();

                new AlertDialog.Builder(this)
                    .setTitle("Расписание загружено")
                    .setMessage(
                        "Расписание сохранено. Виджет обновлён!"
                    )
                    .setPositiveButton("ОК", null)
                    .show();

            } catch (Exception e) {

                new AlertDialog.Builder(this)
                    .setTitle("Ошибка импорта")
                    .setMessage(e.getMessage())
                    .setPositiveButton("ОК", null)
                    .show();
            }
        }
    }
}
