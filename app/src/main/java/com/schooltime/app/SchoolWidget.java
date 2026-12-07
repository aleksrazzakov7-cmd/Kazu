
package com.schooltime.app;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.net.Uri;
import android.widget.RemoteViews;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class SchoolWidget extends AppWidgetProvider {

    public static final String ACTION_REFRESH =
            "com.schooltime.app.REFRESH_WIDGET";

    private static final long UPDATE_INTERVAL = 120000L;

    public static class Lesson {
        String day;
        int number;
        String subject;
        String start;
        String end;

        Lesson(String day, int number, String subject,
               String start, String end) {
            this.day = day;
            this.number = number;
            this.subject = subject;
            this.start = start;
            this.end = end;
        }
    }

    @Override
    public void onUpdate(Context context,
                         AppWidgetManager manager,
                         int[] appWidgetIds) {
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

    public static void updateAll(Context context) {
        AppWidgetManager manager =
                AppWidgetManager.getInstance(context);

        ComponentName component =
                new ComponentName(context, SchoolWidget.class);

        int[] ids = manager.getAppWidgetIds(component);

        for (int id : ids) {
            RemoteViews views =
                    new RemoteViews(
                            context.getPackageName(),
                            R.layout.school_widget
                    );

            applyDesign(context, views);
            fillWidget(context, views);

            Intent settingsIntent =
                    new Intent(context, WidgetSettingsActivity.class);

            PendingIntent settingsPendingIntent =
                    PendingIntent.getActivity(
                            context,
                            1000 + id,
                            settingsIntent,
                            PendingIntent.FLAG_UPDATE_CURRENT |
                                    PendingIntent.FLAG_IMMUTABLE
                    );

            views.setOnClickPendingIntent(
                    R.id.widget_settings,
                    settingsPendingIntent
            );

            manager.updateAppWidget(id, views);
        }
    }

    private static void applyDesign(Context context,
                                    RemoteViews views) {

        SharedPreferences prefs =
                context.getSharedPreferences(
                        "widget_design",
                        Context.MODE_PRIVATE
                );

        int color = prefs.getInt("color", 0xFF3987FF);
        int transparency = prefs.getInt("transparency", 90);
        int glowColor = prefs.getInt("glow_color", 0xFF3987FF);
        int glowIntensity = prefs.getInt("glow_intensity", 35);

        int leftColor =
                prefs.getInt("left_card_color", 0xCC222D45);

        int rightColor =
                prefs.getInt("right_card_color", 0xCC222D45);

        int leftTransparency =
                prefs.getInt("left_card_transparency", 80);

        int rightTransparency =
                prefs.getInt("right_card_transparency", 80);

        transparency = clamp(transparency, 0, 100);
        glowIntensity = clamp(glowIntensity, 0, 100);
        leftTransparency = clamp(leftTransparency, 0, 100);
        rightTransparency = clamp(rightTransparency, 0, 100);

        int alpha = (int) (255 * transparency / 100f);
        int panelColor =
                (color & 0x00FFFFFF) | (alpha << 24);

        views.setInt(
                R.id.widget_panel,
                "setBackgroundColor",
                panelColor
        );

        // Левый овал: текущий урок

        views.setInt(
                R.id.widget_title,
                "setBackgroundColor",
                withTransparency(leftColor, leftTransparency)
        );

        // Правый овал: следующие уроки

        views.setInt(
                R.id.widget_upcoming,
                "setBackgroundColor",
                withTransparency(rightColor, rightTransparency)
        );

        // Фоновое изображение

        String backgroundUri =
                prefs.getString("background_uri", null);

        if (backgroundUri != null &&
                !backgroundUri.isEmpty()) {

            try {
                BitmapFactory.Options options =
                        new BitmapFactory.Options();

                options.inSampleSize = 2;

                InputStream stream =
                        context.getContentResolver()
                                .openInputStream(
                                        Uri.parse(backgroundUri)
                                );

                if (stream != null) {
                    Bitmap bitmap =
                            BitmapFactory.decodeStream(
                                    stream,
                                    null,
                                    options
                            );

                    stream.close();

                    if (bitmap != null) {
                        views.setImageViewBitmap(
                                R.id.widget_background_image,
                                bitmap
                        );

                        views.setViewVisibility(
                                R.id.widget_background_image,
                                android.view.View.VISIBLE
                        );

                        views.setFloat(
                                R.id.widget_background_image,
                                "setAlpha",
                                transparency / 100f
                        );
                    } else {
                        views.setViewVisibility(
                                R.id.widget_background_image,
                                android.view.View.GONE
                        );
                    }
                } else {
                    views.setViewVisibility(
                            R.id.widget_background_image,
                            android.view.View.GONE
                    );
                }

            } catch (Exception e) {
                views.setViewVisibility(
                        R.id.widget_background_image,
                        android.view.View.GONE
                );
            }

        } else {
            views.setViewVisibility(
                    R.id.widget_background_image,
                    android.view.View.GONE
            );
        }

        // Свечение

        if (glowIntensity > 0) {
            Bitmap glow =
                    createGlowBitmap(glowColor, glowIntensity);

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

    private static int withTransparency(
            int color,
            int transparency) {

        int alpha =
                (int) (255 * transparency / 100f);

        return (color & 0x00FFFFFF) | (alpha << 24);
    }

    private static int clamp(
            int value,
            int min,
            int max) {

        return Math.max(min, Math.min(max, value));
    }

    private static Bitmap createGlowBitmap(
            int color,
            int intensity) {

        int size = 512;

        Bitmap bitmap = Bitmap.createBitmap(
                size,
                size,
                Bitmap.Config.ARGB_8888
        );

        Canvas canvas = new Canvas(bitmap);

        int alpha = Math.min(180, intensity * 2);

        int centerColor =
                (alpha << 24) | (color & 0x00FFFFFF);

        int[] colors = new int[]{
                centerColor,
                ((alpha / 2) << 24) |
                        (color & 0x00FFFFFF),
                Color.TRANSPARENT
        };

        float[] positions = {0f, 0.45f, 1f};

        Paint paint =
                new Paint(Paint.ANTI_ALIAS_FLAG);

        RadialGradient gradient =
                new RadialGradient(
                        size * 0.5f,
                        size * 0.5f,
                        size * 0.7f,
                        colors,
                        positions,
                        Shader.TileMode.CLAMP
                );

        paint.setShader(gradient);

        canvas.drawRect(
                0,
                0,
                size,
                size,
                paint
        );

        return bitmap;
    }

    private static void fillWidget(
            Context context,
            RemoteViews views) {

        SharedPreferences prefs =
                context.getSharedPreferences(
                        "design",
                        Context.MODE_PRIVATE
                );

        String data =
                prefs.getString("schedule_data", "");

        List<Lesson> lessons = parseLessons(data);

        String today = getDay(
                Calendar.getInstance()
                        .get(Calendar.DAY_OF_WEEK)
        );

        List<Lesson> todayLessons = new ArrayList<>();

        for (Lesson lesson : lessons) {
            if (normalizeDay(lesson.day).equals(today)) {
                todayLessons.add(lesson);
            }
        }

        Collections.sort(
                todayLessons,
                new Comparator<Lesson>() {
                    @Override
                    public int compare(Lesson a, Lesson b) {
                        return a.number - b.number;
                    }
                }
        );

        if (todayLessons.isEmpty()) {
            views.setTextViewText(
                    R.id.widget_title,
                    "SCHOOL TIME\n\n" +
                            today.toUpperCase() +
                            "\n\nСегодня занятий нет"
            );

            views.setTextViewText(
                    R.id.widget_upcoming,
                    "РАСПИСАНИЕ\n\n" +
                            "На этот день уроки не добавлены"
            );

            return;
        }

        Calendar now = Calendar.getInstance();

        int currentMinutes =
                now.get(Calendar.HOUR_OF_DAY) * 60 +
                        now.get(Calendar.MINUTE);

        Lesson current = null;
        Lesson next = null;

        for (Lesson lesson : todayLessons) {
            int start = minutes(lesson.start);
            int end = minutes(lesson.end);

            if (start >= 0 && end >= 0) {
                if (currentMinutes >= start &&
                        currentMinutes < end) {
                    current = lesson;

                } else if (start > currentMinutes &&
                        next == null) {
                    next = lesson;
                }
            }
        }

        StringBuilder left = new StringBuilder();

        left.append("SCHOOL TIME\n");
        left.append(today.toUpperCase()).append("\n\n");

        if (current != null) {
            left.append("СЕЙЧАС\n");
            left.append(current.subject).append("\n");
            left.append(current.start)
                    .append(" - ")
                    .append(current.end)
                    .append("\n\n");

        } else if (next != null) {
            left.append("СЛЕДУЮЩИЙ УРОК\n");
            left.append(next.subject).append("\n");
            left.append(next.start)
                    .append(" - ")
                    .append(next.end)
                    .append("\n\n");

        } else {
            left.append("УРОКИ ЗАКОНЧИЛИСЬ\n\n");
        }

        left.append("ВСЕГО УРОКОВ: ")
                .append(todayLessons.size());

        StringBuilder right = new StringBuilder();

        right.append("СЛЕДУЮЩИЕ УРОКИ\n\n");

        int shown = 0;

        for (Lesson lesson : todayLessons) {
            int start = minutes(lesson.start);

            if (start >= currentMinutes) {
                right.append(lesson.number)
                        .append(". ")
                        .append(lesson.subject)
                        .append("\n")
                        .append(lesson.start)
                        .append(" - ")
                        .append(lesson.end)
                        .append("\n\n");

                shown++;

                if (shown >= 5) {
                    break;
                }
            }
        }

        if (shown == 0) {
            right.append("На сегодня всё!");
        }

        views.setTextViewText(
                R.id.widget_title,
                left.toString()
        );

        views.setTextViewText(
                R.id.widget_upcoming,
                right.toString()
        );
    }

    private static List<Lesson> parseLessons(String data) {
        List<Lesson> result = new ArrayList<>();

        if (data == null || data.trim().isEmpty()) {
            return result;
        }

        String[] lines = data.split("\n");

        for (String line : lines) {
            String[] parts = line.split("\\|");

            if (parts.length >= 5) {
                try {
                    int number =
                            Integer.parseInt(parts[1].trim());

                    result.add(
                            new Lesson(
                                    parts[0].trim(),
                                    number,
                                    parts[2].trim(),
                                    parts[3].trim(),
                                    parts[4].trim()
                            )
                    );

                } catch (Exception ignored) {
                }
            }
        }

        return result;
    }

    private static String getDay(int day) {
        switch (day) {
            case Calendar.MONDAY:
                return "понедельник";

            case Calendar.TUESDAY:
                return "вторник";

            case Calendar.WEDNESDAY:
                return "среда";

            case Calendar.THURSDAY:
                return "четверг";

            case Calendar.FRIDAY:
                return "пятница";

            case Calendar.SATURDAY:
                return "суббота";

            default:
                return "воскресенье";
        }
    }

    private static String normalizeDay(String day) {
        String value = day.toLowerCase().trim();

        if (value.startsWith("пн") ||
                value.startsWith("mon"))
            return "понедельник";

        if (value.startsWith("вт") ||
                value.startsWith("tue"))
            return "вторник";

        if (value.startsWith("ср") ||
                value.startsWith("wed"))
            return "среда";

        if (value.startsWith("чт") ||
                value.startsWith("thu"))
            return "четверг";

        if (value.startsWith("пт") ||
                value.startsWith("fri"))
            return "пятница";

        if (value.startsWith("сб") ||
                value.startsWith("sat"))
            return "суббота";

        if (value.startsWith("вс") ||
                value.startsWith("sun"))
            return "воскресенье";

        return value;
    }

    private static int minutes(String time) {
        try {
            String[] parts = time.trim().split(":");

            return Integer.parseInt(parts[0]) * 60 +
                    Integer.parseInt(parts[1]);

        } catch (Exception e) {
            return -1;
        }
    }

    private static void scheduleUpdates(Context context) {
        AlarmManager alarm =
                (AlarmManager) context.getSystemService(
                        Context.ALARM_SERVICE
                );

        if (alarm == null) return;

        Intent intent =
                new Intent(context, SchoolWidget.class);

        intent.setAction(ACTION_REFRESH);

        PendingIntent pending =
                PendingIntent.getBroadcast(
                        context,
                        777,
                        intent,
                        PendingIntent.FLAG_UPDATE_CURRENT |
                                PendingIntent.FLAG_IMMUTABLE
                );

        alarm.setInexactRepeating(
                AlarmManager.RTC,
                System.currentTimeMillis() + UPDATE_INTERVAL,
                UPDATE_INTERVAL,
                pending
        );
    }

    private static void cancelUpdates(Context context) {
        AlarmManager alarm =
                (AlarmManager) context.getSystemService(
                        Context.ALARM_SERVICE
                );

        if (alarm == null) return;

        Intent intent =
                new Intent(context, SchoolWidget.class);

        intent.setAction(ACTION_REFRESH);

        PendingIntent pending =
                PendingIntent.getBroadcast(
                        context,
                        777,
                        intent,
                        PendingIntent.FLAG_UPDATE_CURRENT |
                                PendingIntent.FLAG_IMMUTABLE
                );

        alarm.cancel(pending);
    }
}
