
package com.schooltime.app;

import android.appwidget.AppWidgetProvider;
import android.appwidget.AppWidgetManager;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.ComponentName;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.GradientDrawable;
import android.widget.RemoteViews;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;

public class SchoolWidget extends AppWidgetProvider {

    private static final String ACTION_REFRESH =
            "com.schooltime.app.REFRESH_WIDGET";

    static class Lesson {
        int number;
        String subject;
        String start;
        String end;

        Lesson(int n, String s, String st, String en) {
            number = n;
            subject = s;
            start = st;
            end = en;
        }
    }

    @Override
    public void onUpdate(
            Context context,
            AppWidgetManager manager,
            int[] ids) {
        updateAll(context);
        scheduleUpdates(context);
    }

    @Override
    public void onEnabled(Context context) {
        scheduleUpdates(context);
    }

    @Override
    public void onDisabled(Context context) {
        cancelUpdates(context);
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        super.onReceive(context, intent);

        if (intent != null &&
                ACTION_REFRESH.equals(intent.getAction())) {
            updateAll(context);
        }
    }

    private void updateAll(Context context) {

        AppWidgetManager manager =
                AppWidgetManager.getInstance(context);

        ComponentName component =
                new ComponentName(context, SchoolWidget.class);

        int[] ids = manager.getAppWidgetIds(component);

        for (int id : ids) {

            RemoteViews views = new RemoteViews(
                    context.getPackageName(),
                    R.layout.school_widget
            );

            applyDesign(context, views);
            fillWidget(context, views);

            manager.updateAppWidget(id, views);
        }
    }

    private void applyDesign(
            Context context,
            RemoteViews views) {

        SharedPreferences prefs =
                context.getSharedPreferences(
                        "widget_design",
                        Context.MODE_PRIVATE
                );

        String mode = prefs.getString(
                "background_mode", "black"
        );

        int bgColor = prefs.getInt(
                "bg_color", 0xFF111827
        );

        int bgAlpha = clamp(
                prefs.getInt("bg_alpha", 90), 0, 100
        );

        int glowColor = prefs.getInt(
                "glow_color", 0xFF3987FF
        );

        int glowIntensity = clamp(
                prefs.getInt("glow_intensity", 50), 0, 100
        );

        boolean glowEnabled = prefs.getBoolean(
                "glow_enabled", true
        );

        int cardColor = prefs.getInt(
                "card_color", 0xFF26334D
        );

        int cardAlpha = clamp(
                prefs.getInt("card_alpha", 85), 0, 100
        );

        int radius = clamp(
                prefs.getInt("card_radius", 18), 0, 40
        );

        int backgroundAlpha = (int)(
                255 * bgAlpha / 100f
        );

        int panelColor = Color.argb(
                backgroundAlpha,
                Color.red(bgColor),
                Color.green(bgColor),
                Color.blue(bgColor)
        );

        if ("white".equals(mode)) {
            panelColor = Color.argb(
                    backgroundAlpha, 255, 255, 255
            );
        }

        if ("transparent".equals(mode)) {
            panelColor = Color.TRANSPARENT;
        }

        if ("gradient".equals(mode)) {
            panelColor = Color.rgb(18, 25, 43);
        }

        views.setInt(
                R.id.widget_panel,
                "setBackgroundColor",
                panelColor
        );

        int cardAlphaValue = (int)(
                255 * cardAlpha / 100f
        );

        int actualCard = Color.argb(
                cardAlphaValue,
                Color.red(cardColor),
                Color.green(cardColor),
                Color.blue(cardColor)
        );

        GradientDrawable card = new GradientDrawable();
        card.setColor(actualCard);
        card.setCornerRadius(
                radius * context.getResources()
                        .getDisplayMetrics().density
        );

        views.setInt(
                R.id.widget_title,
                "setBackground",
                0
        );

        views.setInt(
                R.id.widget_upcoming,
                "setBackground",
                0
        );

        views.setInt(
                R.id.widget_title,
                "setBackgroundColor",
                actualCard
        );

        views.setInt(
                R.id.widget_upcoming,
                "setBackgroundColor",
                actualCard
        );

        views.setTextColor(
                R.id.widget_title,
                Color.WHITE
        );

        views.setTextColor(
                R.id.widget_upcoming,
                Color.WHITE
        );

        String imagePath = prefs.getString(
                "image_path", ""
        );

        if ("photo".equals(mode) &&
                imagePath != null &&
                !imagePath.isEmpty()) {

            Bitmap bitmap = BitmapFactory.decodeFile(imagePath);

            if (bitmap != null) {
                views.setImageViewBitmap(
                        R.id.widget_background,
                        bitmap
                );

                views.setViewVisibility(
                        R.id.widget_background,
                        android.view.View.VISIBLE
                );
            } else {
                views.setViewVisibility(
                        R.id.widget_background,
                        android.view.View.GONE
                );
            }

        } else {
            views.setViewVisibility(
                    R.id.widget_background,
                    android.view.View.GONE
            );
        }

        if ("gradient".equals(mode)) {

            int second = darken(glowColor);

            Bitmap gradientBitmap =
                    createGradientBitmap(
                            glowColor,
                            second
                    );

            views.setImageViewBitmap(
                    R.id.widget_background,
                    gradientBitmap
            );

            views.setViewVisibility(
                    R.id.widget_background,
                    android.view.View.VISIBLE
            );
        }

        if (glowEnabled && glowIntensity > 0) {

            Bitmap glow = createGlowBitmap(
                    glowColor,
                    glowIntensity
            );

            views.setImageViewBitmap(
                    R.id.widget_glow,
                    glow
            );

            views.setViewVisibility(
                    R.id.widget_glow,
                    android.view.View.VISIBLE
            );

        } else {

            views.setViewVisibility(
                    R.id.widget_glow,
                    android.view.View.GONE
            );
        }
    }

    private Bitmap createGradientBitmap(
            int first,
            int second) {

        Bitmap bitmap = Bitmap.createBitmap(
                400, 300, Bitmap.Config.ARGB_8888
        );

        android.graphics.Canvas canvas =
                new android.graphics.Canvas(bitmap);

        android.graphics.Paint paint =
                new android.graphics.Paint(
                        android.graphics.Paint.ANTI_ALIAS_FLAG
                );

        paint.setShader(
                new android.graphics.LinearGradient(
                        0, 0, 400, 300,
                        first, second,
                        android.graphics.Shader.TileMode.CLAMP
                )
        );

        canvas.drawRect(0, 0, 400, 300, paint);

        return bitmap;
    }

    private Bitmap createGlowBitmap(
            int color,
            int intensity) {

        Bitmap bitmap = Bitmap.createBitmap(
                400, 300, Bitmap.Config.ARGB_8888
        );

        android.graphics.Canvas canvas =
                new android.graphics.Canvas(bitmap);

        android.graphics.Paint paint =
                new android.graphics.Paint(
                        android.graphics.Paint.ANTI_ALIAS_FLAG
                );

        int alpha = (int)(
                100 * intensity / 100f
        );

        paint.setShader(
                new android.graphics.RadialGradient(
                        200, 150, 220,
                        new int[] {
                                Color.argb(
                                        alpha,
                                        Color.red(color),
                                        Color.green(color),
                                        Color.blue(color)
                                ),
                                Color.TRANSPARENT
                        },
                        null,
                        android.graphics.Shader.TileMode.CLAMP
                )
        );

        canvas.drawRect(0, 0, 400, 300, paint);

        return bitmap;
    }

    private int darken(int color) {
        return Color.rgb(
                (int)(Color.red(color) * 0.35),
                (int)(Color.green(color) * 0.35),
                (int)(Color.blue(color) * 0.35)
        );
    }

    private int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    private void fillWidget(
            Context context,
            RemoteViews views) {

        SharedPreferences prefs =
                context.getSharedPreferences(
                        "design",
                        Context.MODE_PRIVATE
                );

        String data = prefs.getString("schedule_data", "");

        Calendar calendar = Calendar.getInstance();

        int weekday = calendar.get(Calendar.DAY_OF_WEEK);

        boolean weekend =
                weekday == Calendar.SATURDAY ||
                weekday == Calendar.SUNDAY;

        String day = getDay(weekday);

        if (weekend) {
            day = "Понедельник";
        }

        ArrayList<Lesson> lessons =
                readLessons(data, day);

        if (lessons.isEmpty()) {

            views.setTextViewText(
                    R.id.widget_title,
                    "SCHOOL TIME\n\n" +
                    (weekend
                    ? "СЕГОДНЯ ВЫХОДНОЙ"
                    : "РАСПИСАНИЕ НЕ НАЙДЕНО") +
                    "\n\nНа " + day.toLowerCase() +
                    " пока нет уроков"
            );

            views.setTextViewText(
                    R.id.widget_upcoming,
                    "РАСПИСАНИЕ\n\n" +
                    "Импортируй HTML-файл\nчерез приложение"
            );

            return;
        }

        int now =
                calendar.get(Calendar.HOUR_OF_DAY) * 60 +
                calendar.get(Calendar.MINUTE);

        Lesson current = null;
        int nextIndex = 0;

        if (!weekend) {

            for (int i = 0; i < lessons.size(); i++) {

                Lesson lesson = lessons.get(i);

                int start = minutes(lesson.start);
                int end = minutes(lesson.end);

                if (now >= start && now < end) {
                    current = lesson;
                    nextIndex = i + 1;
                    break;
                }

                if (now < start) {
                    nextIndex = i;
                    break;
                }

                nextIndex = i + 1;
            }
        }

        String left;

        if (weekend) {

            left = "SCHOOL TIME\n\n" +
                    "СЕГОДНЯ ВЫХОДНОЙ\n\n" +
                    "ПОНЕДЕЛЬНИК\n" +
                    lessons.size() + " уроков\n\n" +
                    lessons.get(0).start + " — " +
                    lessons.get(lessons.size() - 1).end;

            nextIndex = 0;

        } else if (current != null) {

            int remaining =
                    minutes(current.end) - now;

            left = "SCHOOL TIME\n\n" +
                    "● СЕЙЧАС ИДЁТ " +
                    current.number + " УРОК\n\n" +
                    current.subject + "\n\n" +
                    remaining + " МИН ОСТАЛОСЬ\n\n" +
                    current.start + " — " + current.end;

        } else if (nextIndex < lessons.size()) {

            Lesson next = lessons.get(nextIndex);

            int remaining =
                    minutes(next.start) - now;

            left = "SCHOOL TIME\n\n" +
                    (now < minutes(lessons.get(0).start)
                    ? "ДО НАЧАЛА УРОКОВ"
                    : "СЕЙЧАС ПЕРЕМЕНА") +
                    "\n\n" + remaining + " МИН\n\n" +
                    "СЛЕДУЮЩИЙ УРОК\n" +
                    next.number + ". " + next.subject +
                    "\n\n" + next.start + " — " + next.end;

        } else {

            left = "SCHOOL TIME\n\n" +
                    "УРОКИ ЗАКОНЧИЛИСЬ\n\n" +
                    "До завтра!";
        }

        StringBuilder right = new StringBuilder();

        right.append(
                weekend
                ? "ПОНЕДЕЛЬНИК"
                : "СЛЕДУЮЩИЕ УРОКИ"
        );

        right.append("\n\n");

        int shown = 0;

        for (int i = nextIndex;
             i < lessons.size() && shown < 4;
             i++) {

            Lesson lesson = lessons.get(i);

            right.append("▢ ")
                    .append(lesson.number)
                    .append(". ")
                    .append(lesson.subject)
                    .append("\n")
                    .append("   ")
                    .append(lesson.start)
                    .append(" — ")
                    .append(lesson.end)
                    .append("\n\n");

            shown++;
        }

        if (shown == 0) {
            right.append("Больше уроков нет");
        }

        views.setTextViewText(
                R.id.widget_title,
                left
        );

        views.setTextViewText(
                R.id.widget_upcoming,
                right.toString()
        );
    }

    private ArrayList<Lesson> readLessons(
            String data,
            String day) {

        ArrayList<Lesson> result = new ArrayList<>();

        if (data == null || data.isEmpty()) {
            return result;
        }

        for (String line : data.split("\n")) {

            String[] cells =
                    line.split("\\s*\\|\\s*");

            if (cells.length < 5) continue;

            if (!normalizeDay(cells[0]).equals(day)) {
                continue;
            }

            try {

                int number =
                        Integer.parseInt(cells[1].trim());

                String subject = cells[2].trim();
                String start = cells[3].trim();
                String end = cells[4].trim();

                if (!subject.isEmpty() &&
                        validTime(start) &&
                        validTime(end)) {

                    result.add(new Lesson(
                            number,
                            subject,
                            start,
                            end
                    ));
                }

            } catch (Exception ignored) {
            }
        }

        Collections.sort(
                result,
                new Comparator<Lesson>() {
                    @Override
                    public int compare(Lesson a, Lesson b) {
                        return a.number - b.number;
                    }
                }
        );

        return result;
    }

    private String getDay(int day) {

        switch (day) {
            case Calendar.MONDAY: return "Понедельник";
            case Calendar.TUESDAY: return "Вторник";
            case Calendar.WEDNESDAY: return "Среда";
            case Calendar.THURSDAY: return "Четверг";
            case Calendar.FRIDAY: return "Пятница";
            default: return "Понедельник";
        }
    }

    private String normalizeDay(String value) {

        String s = value.trim().toLowerCase();

        if (s.startsWith("пон")) return "Понедельник";
        if (s.startsWith("вто")) return "Вторник";
        if (s.startsWith("сре")) return "Среда";
        if (s.startsWith("чет")) return "Четверг";
        if (s.startsWith("пят")) return "Пятница";

        return "";
    }

    private boolean validTime(String time) {

        try {
            String[] p = time.split(":");

            if (p.length != 2) return false;

            int h = Integer.parseInt(p[0]);
            int m = Integer.parseInt(p[1]);

            return h >= 0 && h < 24 &&
                    m >= 0 && m < 60;

        } catch (Exception e) {
            return false;
        }
    }

    private int minutes(String time) {
        String[] p = time.split(":");
        return Integer.parseInt(p[0]) * 60 +
                Integer.parseInt(p[1]);
    }

    private void scheduleUpdates(Context context) {

        AlarmManager alarm = (AlarmManager)
                context.getSystemService(
                        Context.ALARM_SERVICE
                );

        Intent intent =
                new Intent(context, SchoolWidget.class);

        intent.setAction(ACTION_REFRESH);

        PendingIntent pending =
                PendingIntent.getBroadcast(
                        context,
                        1001,
                        intent,
                        PendingIntent.FLAG_UPDATE_CURRENT |
                        PendingIntent.FLAG_IMMUTABLE
                );

        alarm.setInexactRepeating(
                AlarmManager.RTC,
                System.currentTimeMillis() + 60000,
                60000,
                pending
        );
    }

    private void cancelUpdates(Context context) {

        AlarmManager alarm = (AlarmManager)
                context.getSystemService(
                        Context.ALARM_SERVICE
                );

        Intent intent =
                new Intent(context, SchoolWidget.class);

        intent.setAction(ACTION_REFRESH);

        PendingIntent pending =
                PendingIntent.getBroadcast(
                        context,
                        1001,
                        intent,
                        PendingIntent.FLAG_UPDATE_CURRENT |
                        PendingIntent.FLAG_IMMUTABLE
                );

        alarm.cancel(pending);
    }
}
