
package com.schooltime.app;

import android.appwidget.AppWidgetProvider;
import android.appwidget.AppWidgetManager;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.ComponentName;
import android.content.SharedPreferences;
import android.widget.RemoteViews;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;

public class SchoolWidget extends AppWidgetProvider {

    private static final String ACTION_REFRESH =
            "com.schooltime.app.REFRESH_WIDGET";

    private static class Lesson {
        String day;
        int number;
        String subject;
        String start;
        String end;

        Lesson(String d, int n, String s, String st, String en) {
            day = d;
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

            fillWidget(context, views);
            manager.updateAppWidget(id, views);
        }
    }

    private void fillWidget(Context context, RemoteViews views) {

        SharedPreferences prefs =
                context.getSharedPreferences("design", Context.MODE_PRIVATE);

        String data = prefs.getString("schedule_data", "");

        String today = currentDay();
        ArrayList<Lesson> lessons = readLessons(data, today);

        if (lessons.isEmpty()) {
            views.setTextViewText(
                    R.id.widget_title,
                    "SCHOOL TIME\n\nРасписание не найдено"
            );

            views.setTextViewText(
                    R.id.widget_upcoming,
                    "ДАЛЕЕ\n\nДобавь расписание в приложении"
            );
            return;
        }

        Calendar now = Calendar.getInstance();
        int currentMinutes =
                now.get(Calendar.HOUR_OF_DAY) * 60 +
                now.get(Calendar.MINUTE);

        Lesson current = null;
        Lesson next = null;
        boolean isBreak = false;

        for (Lesson lesson : lessons) {
            int start = toMinutes(lesson.start);
            int end = toMinutes(lesson.end);

            if (currentMinutes >= start && currentMinutes < end) {
                current = lesson;
            }

            if (currentMinutes < start && next == null) {
                next = lesson;
            }
        }

        if (current == null && next != null) {
            isBreak = true;
        }

        String left;
        int nextIndex = 0;

        if (current != null) {
            int remaining =
                    toMinutes(current.end) - currentMinutes;

            left = "SCHOOL TIME\n\n" +
                    remaining + " МИН\n\n" +
                    current.start + " — " + current.end + "\n\n" +
                    "СЕЙЧАС ИДЁТ " + current.number + " УРОК\n" +
                    current.subject;

            for (int i = 0; i < lessons.size(); i++) {
                if (lessons.get(i) == current) {
                    nextIndex = i + 1;
                    break;
                }
            }

        } else if (next != null) {
            int remaining =
                    toMinutes(next.start) - currentMinutes;

            left = "SCHOOL TIME\n\n" +
                    remaining + " МИН\n\n" +
                    "ДО НАЧАЛА УРОКА\n" +
                    next.start + "\n\n" +
                    (isBreak ? "ПЕРЕМЕНА" : "СЛЕДУЮЩИЙ УРОК");

            for (int i = 0; i < lessons.size(); i++) {
                if (lessons.get(i) == next) {
                    nextIndex = i;
                    break;
                }
            }

        } else {
            left = "SCHOOL TIME\n\n" +
                    "УРОКИ ЗАКОНЧИЛИСЬ\n\n" +
                    "До завтра!";
            nextIndex = lessons.size();
        }

        StringBuilder right = new StringBuilder("ДАЛЕЕ\n\n");

        int shown = 0;

        for (int i = nextIndex;
             i < lessons.size() && shown < 2;
             i++) {

            Lesson lesson = lessons.get(i);

            right.append(lesson.number)
                    .append(". ")
                    .append(lesson.subject)
                    .append("\n")
                    .append(lesson.start)
                    .append(" — ")
                    .append(lesson.end)
                    .append("\n\n");

            shown++;
        }

        if (shown == 0) {
            right.append("Больше уроков нет");
        }

        views.setTextViewText(R.id.widget_title, left);
        views.setTextViewText(R.id.widget_upcoming, right.toString());
    }

    private ArrayList<Lesson> readLessons(String data, String day) {

        ArrayList<Lesson> result = new ArrayList<>();

        if (data == null || data.trim().isEmpty()) {
            return result;
        }

        String[] lines = data.split("\n");

        for (String line : lines) {
            String[] cells = line.split("\\s*\\|\\s*");

            if (cells.length < 5) continue;

            String lessonDay = normalizeDay(cells[0]);

            try {
                int number = Integer.parseInt(cells[1].trim());
                String subject = cells[2].trim();
                String start = cells[3].trim();
                String end = cells[4].trim();

                if (lessonDay.equals(day) &&
                        !subject.isEmpty() &&
                        validTime(start) &&
                        validTime(end)) {

                    result.add(new Lesson(
                            lessonDay,
                            number,
                            subject,
                            start,
                            end
                    ));
                }
            } catch (Exception ignored) {
            }
        }

        Collections.sort(result, new Comparator<Lesson>() {
            @Override
            public int compare(Lesson a, Lesson b) {
                return a.number - b.number;
            }
        });

        return result;
    }

    private boolean validTime(String time) {
        try {
            String[] p = time.split(":");
            int h = Integer.parseInt(p[0]);
            int m = Integer.parseInt(p[1]);
            return p.length == 2 && h >= 0 && h < 24 && m >= 0 && m < 60;
        } catch (Exception e) {
            return false;
        }
    }

    private int toMinutes(String time) {
        String[] p = time.split(":");
        return Integer.parseInt(p[0]) * 60 +
                Integer.parseInt(p[1]);
    }

    private String currentDay() {
        int day = Calendar.getInstance().get(Calendar.DAY_OF_WEEK);

        switch (day) {
            case Calendar.MONDAY: return "Понедельник";
            case Calendar.TUESDAY: return "Вторник";
            case Calendar.WEDNESDAY: return "Среда";
            case Calendar.THURSDAY: return "Четверг";
            case Calendar.FRIDAY: return "Пятница";
            default: return "";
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

    private void scheduleUpdates(Context context) {
        AlarmManager alarm =
                (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);

        Intent intent = new Intent(context, SchoolWidget.class);
        intent.setAction(ACTION_REFRESH);

        PendingIntent pending = PendingIntent.getBroadcast(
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
        AlarmManager alarm =
                (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);

        Intent intent = new Intent(context, SchoolWidget.class);
        intent.setAction(ACTION_REFRESH);

        PendingIntent pending = PendingIntent.getBroadcast(
                context,
                1001,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT |
                        PendingIntent.FLAG_IMMUTABLE
        );

        alarm.cancel(pending);
    }
}
