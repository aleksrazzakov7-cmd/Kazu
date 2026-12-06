
package com.schooltime.app;

import android.app.Activity;
import android.appwidget.AppWidgetManager;
import android.app.AlertDialog;
import android.os.Bundle;
import android.content.SharedPreferences;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.*;

import java.util.ArrayList;
import java.util.Calendar;

public class MainActivity extends Activity {

    LinearLayout root;
    int accent;
    boolean gradient;
    boolean light;
    SharedPreferences prefs;

    String selectedDay;

    String[] days = {
        "Понедельник", "Вторник", "Среда",
        "Четверг", "Пятница"
    };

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

        selectedDay = prefs.getString(
            "selected_day", currentDay()
        );

        getWindow().setStatusBarColor(bg());
        getWindow().setNavigationBarColor(bg());

        buildScreen();
    }

    String currentDay() {
        int day = Calendar.getInstance().get(Calendar.DAY_OF_WEEK);

        switch (day) {
            case Calendar.TUESDAY: return "Вторник";
            case Calendar.WEDNESDAY: return "Среда";
            case Calendar.THURSDAY: return "Четверг";
            case Calendar.FRIDAY: return "Пятница";
            default: return "Понедельник";
        }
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
        return (int)(v * getResources().getDisplayMetrics().density);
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
            new int[] {accent, darken(accent)}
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

    TextView text(String value, int size, int color, boolean bold) {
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

    ArrayList<String[]> getLessons() {

        ArrayList<String[]> result = new ArrayList<>();

        String data = prefs.getString("schedule_data", "");

        if (data.isEmpty()) return result;

        String[] lines = data.split("\n");

        for (String line : lines) {

            String[] cells = line.split("\\s*\\|\\s*");

            if (cells.length < 5) continue;

            String day = normalizeDay(cells[0]);
            String number = cells[1].trim();
            String subject = cells[2].trim();
            String start = cells[3].trim();
            String end = cells[4].trim();

            if (day.isEmpty()) continue;
            if (!number.matches("\\d+")) continue;
            if (subject.isEmpty()) continue;

            result.add(new String[] {
                day, number, subject, start, end
            });
        }

        return result;
    }

    String normalizeDay(String value) {

        String s = value.trim().toLowerCase();

        if (s.startsWith("пон")) return "Понедельник";
        if (s.startsWith("вто")) return "Вторник";
        if (s.startsWith("сре")) return "Среда";
        if (s.startsWith("чет")) return "Четверг";
        if (s.startsWith("пят")) return "Пятница";

        return "";
    }

    ArrayList<String[]> getDayLessons() {

        ArrayList<String[]> all = getLessons();
        ArrayList<String[]> result = new ArrayList<>();

        for (String[] lesson : all) {
            if (lesson[0].equals(selectedDay)) {
                result.add(lesson);
            }
        }

        return result;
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

        header.addView(
            titles,
            new LinearLayout.LayoutParams(0, -2, 1)
        );

        TextView settings = text("⚙", 27, accent, true);
        settings.setGravity(Gravity.CENTER);
        settings.setBackground(shape(cardColor(), 16));
        settings.setOnClickListener(v -> showSettings());

        header.addView(settings, params(dp(52), dp(52)));
        root.addView(header);

        addSpace(25);

        ArrayList<String[]> lessons = getDayLessons();

        String firstTime = "09:00";
        String lastTime = "15:10";

        if (!lessons.isEmpty()) {
            firstTime = lessons.get(0)[3];
            lastTime = lessons.get(lessons.size() - 1)[4];
        }

        LinearLayout hero = column();

        hero.setPadding(dp(22), dp(22), dp(22), dp(22));

        hero.setBackground(
            gradient ? gradientShape() : shape(accent, 25)
        );

        hero.addView(text(
            selectedDay.toUpperCase(),
            12, 0xFFE5EDFF, true
        ));

        TextView time = text(
            firstTime + " — " + lastTime,
            27, Color.WHITE, true
        );

        time.setPadding(0, dp(10), 0, dp(6));
        hero.addView(time);

        hero.addView(text(
            lessons.size() + " уроков • Расписание на день",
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

        addSpace(12);

        TextView widgetButton = text(
            "✦  НАСТРОИТЬ ВИДЖЕТ",
            14, Color.WHITE, true
        );

        widgetButton.setGravity(Gravity.CENTER);
        widgetButton.setBackground(shape(0xFF263653, 17));

        widgetButton.setOnClickListener(v -> {
            Intent intent = new Intent(
                MainActivity.this,
                WidgetEditorActivity.class
            );
            startActivity(intent);
        });

        root.addView(widgetButton, params(-1, dp(55)));

        addSpace(24);

        root.addView(text(
            "ДЕНЬ НЕДЕЛИ",
            14, textColor(), true
        ));

        addSpace(10);

        HorizontalScrollView dayScroll = new HorizontalScrollView(this);
        dayScroll.setHorizontalScrollBarEnabled(false);

        LinearLayout dayRow = new LinearLayout(this);
        dayRow.setOrientation(LinearLayout.HORIZONTAL);

        for (String day : days) {

            TextView button = text(
                day.substring(0, 3),
                13,
                day.equals(selectedDay) ? Color.WHITE : mutedColor(),
                true
            );

            button.setGravity(Gravity.CENTER);
            button.setPadding(dp(17), dp(13), dp(17), dp(13));

            button.setBackground(
                shape(
                    day.equals(selectedDay) ? accent : cardColor(),
                    14
                )
            );

            LinearLayout.LayoutParams bp = params(-2, dp(45));
            bp.rightMargin = dp(8);

            dayRow.addView(button, bp);

            button.setOnClickListener(v -> {
                selectedDay = day;
                prefs.edit().putString("selected_day", day).apply();
                buildScreen();
            });
        }

        dayScroll.addView(dayRow);
        root.addView(dayScroll);

        addSpace(24);

        LinearLayout section = new LinearLayout(this);
        section.setGravity(Gravity.CENTER_VERTICAL);

        section.addView(
            text("РАСПИСАНИЕ", 16, textColor(), true),
            new LinearLayout.LayoutParams(0, -2, 1)
        );

        section.addView(text(
            lessons.size() + " УРОКОВ",
            11, accent, true
        ));

        root.addView(section);

        addSpace(12);

        if (lessons.isEmpty()) {

            LinearLayout empty = column();
            empty.setGravity(Gravity.CENTER);
            empty.setPadding(dp(20), dp(30), dp(20), dp(30));
            empty.setBackground(shape(cardColor(), 18));

            empty.addView(text(
                "На этот день пока нет уроков",
                15, textColor(), true
            ));

            empty.addView(text(
                "Импортируй своё расписание через HTML или XLSX",
                12, mutedColor(), false
            ));

            root.addView(empty, params(-1, -2));

        } else {

            for (String[] lesson : lessons) {

                LinearLayout row = new LinearLayout(this);

                row.setGravity(Gravity.CENTER_VERTICAL);
                row.setPadding(dp(15), dp(13), dp(15), dp(13));
                row.setBackground(shape(cardColor(), 17));

                TextView number = text(
                    lesson[1], 17, accent, true
                );

                number.setGravity(Gravity.CENTER);
                number.setBackground(
                    shape(
                        light ? 0xFFE7EEFF : 0xFF202D49,
                        12
                    )
                );

                row.addView(number, params(dp(39), dp(39)));

                LinearLayout info = column();
                info.setPadding(dp(13), 0, 0, 0);

                info.addView(text(
                    lesson[2], 15, textColor(), true
                ));

                info.addView(text(
                    lesson[3] + " — " + lesson[4],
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
                prefs.edit().putInt("accent", accent).apply();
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

        gradientSwitch.setOnCheckedChangeListener((button, checked) -> {
            gradient = checked;
            prefs.edit().putBoolean("gradient", gradient).apply();
            buildScreen();
            updateWidget();
        });

        panel.addView(gradientSwitch);

        addDialogSpace(panel, 12);

        Switch lightSwitch = new Switch(this);
        lightSwitch.setText("Светлая тема");
        lightSwitch.setTextColor(textColor());
        lightSwitch.setChecked(light);

        lightSwitch.setOnCheckedChangeListener((button, checked) -> {
            light = checked;
            prefs.edit().putBoolean("light", light).apply();

            getWindow().setStatusBarColor(bg());
            getWindow().setNavigationBarColor(bg());

            buildScreen();
            updateWidget();
        });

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

        Intent intent = new Intent(this, SchoolWidget.class);

        intent.setAction(
            AppWidgetManager.ACTION_APPWIDGET_UPDATE
        );

        int[] ids = AppWidgetManager
            .getInstance(this)
            .getAppWidgetIds(
                new android.content.ComponentName(
                    this, SchoolWidget.class
                )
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
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == ScheduleImport.REQUEST_CODE
                && resultCode == RESULT_OK
                && data != null) {

            try {

                String result = ScheduleImport.read(
                    this, data.getData()
                );

                prefs.edit()
                    .putString("schedule_data", result)
                    .apply();

                ArrayList<String[]> all = getLessons();

                if (!hasDay(selectedDay, all)) {
                    selectedDay = "Понедельник";
                }

                prefs.edit()
                    .putString("selected_day", selectedDay)
                    .apply();

                buildScreen();
                updateWidget();

                new AlertDialog.Builder(this)
                    .setTitle("Расписание сохранено")
                    .setMessage(
                        "Файл прочитан. Теперь предметы должны отображаться по дням недели."
                    )
                    .setPositiveButton("Отлично", null)
                    .show();

            } catch (Exception e) {

                new AlertDialog.Builder(this)
                    .setTitle("Ошибка импорта")
                    .setMessage(String.valueOf(e.getMessage()))
                    .setPositiveButton("ОК", null)
                    .show();
            }
        }
    }

    boolean hasDay(String day, ArrayList<String[]> all) {

        for (String[] lesson : all) {
            if (lesson[0].equals(day)) return true;
        }

        return false;
    }
}
