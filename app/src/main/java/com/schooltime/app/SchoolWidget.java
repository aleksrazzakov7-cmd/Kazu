
package com.schooltime.app;

import android.appwidget.AppWidgetProvider;
import android.appwidget.AppWidgetManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.widget.RemoteViews;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;

public class SchoolWidget extends AppWidgetProvider {

    static class Lesson {
        int number;
        String subject;
        String start;
        String end;
        int startMinutes;
        int endMinutes;

        Lesson(int number, String subject, String start, String end) {
            this.number = number;
            this.subject = subject;
            this.start = start;
            this.end = end;
            this.startMinutes = toMinutes(start);
            this.endMinutes = toMinutes(end);
        }
    }

    static int toMinutes(String time) {
        try {
            String[] p = time.split(":");
            return Integer.parseInt(p[0]) * 60
                    + Integer.parseInt(p[1]);
        } catch (Exception e) {
            return 0;
        }
    }

    static String[] dayNames = {
        "", "Воскресенье", "Понедельник",
        "Вторник", "Среда", "Четверг",
        "Пятница", "Суббота"
    };

    static boolean sameDay(String value, String day) {
        String v = value.trim().toLowerCase();
        String d = day.toLowerCase();

        return v.equals(d)
                || v.startsWith(d.substring(0, 3));
    }

    @Override
    public void onUpdate(
            Context context,
            AppWidgetManager manager,
            int[] ids) {

        SharedPreferences prefs =
                context.getSharedPreferences(
                        "schedule", Context.MODE_PRIVATE);

        String saved = prefs.getString("schedule_data", "");

        Calendar calendar = Calendar.getInstance();
        int currentMinutes =
                calendar.get(Calendar.HOUR_OF_DAY) * 60
                + calendar.get(Calendar.MINUTE);

        String today = dayNames[
                calendar.get(Calendar.DAY_OF_WEEK)];

        ArrayList<Lesson> lessons = new ArrayList<>();

        for (String line : saved.split("\n")) {
            String[] p = line.split("\\|", -1);

            if (p.length >= 5 && sameDay(p[0], today)) {
                try {
                    lessons.add(new Lesson(
                            Integer.parseInt(p[1].trim()),
                            p[2].trim(),
                            p[3].trim(),
                            p[4].trim()
                    ));
                } catch (Exception ignored) {
                }
            }
        }

        Collections.sort(lessons,
                Comparator.comparingInt(a -> a.number));

        Lesson current = null;
        Lesson next = null;

        for (Lesson lesson : lessons) {
            if (currentMinutes >= lesson.startMinutes
                    && currentMinutes < lesson.endMinutes) {
                current = lesson;
            }

            if (lesson.startMinutes > currentMinutes
                    && next == null) {
                next = lesson;
            }
        }

        for (int id : ids) {
            RemoteViews views = new RemoteViews(
                    context.getPackageName(),
                    R.layout.school_widget
            );

            views.setTextViewText(
                    R.id.widget_title,
                    "SCHOOL TIME"
            );

            views.setTextViewText(
                    R.id.widget_day,
                    today.toUpperCase()
            );

            if (current != null) {
                int duration =
                        current.endMinutes - current.startMinutes;

                views.setTextViewText(
                        R.id.widget_duration,
                        duration + " МИН"
                );

                views.setTextViewText(
                        R.id.widget_time,
                        current.start + " — " + current.end
                );

                views.setTextViewText(
                        R.id.widget_status,
                        "СЕЙЧАС ИДЁТ " + current.number + " УРОК"
                );

                views.setTextViewText(
                        R.id.widget_subject,
                        current.subject
                );

            } else if (next != null) {
                int duration =
                        next.endMinutes - next.startMinutes;

                views.setTextViewText(
                        R.id.widget_duration,
                        duration + " МИН"
                );

                views.setTextViewText(
                        R.id.widget_time,
                        next.start + " — " + next.end
                );

                views.setTextViewText(
                        R.id.widget_status,
                        "СЛЕДУЮЩИЙ УРОК: " + next.number
                );

                views.setTextViewText(
                        R.id.widget_subject,
                        next.subject
                );

            } else {
                views.setTextViewText(
                        R.id.widget_duration,
                        "--"
                );

                views.setTextViewText(
                        R.id.widget_time,
                        "Уроки закончились"
                );

                views.setTextViewText(
                        R.id.widget_status,
                        "СЕГОДНЯ"
                );

                views.setTextViewText(
                        R.id.widget_subject,
                        "Отдыхай!"
                );
            }

            StringBuilder upcoming = new StringBuilder();

            int count = 0;

            for (Lesson lesson : lessons) {
                if (lesson.startMinutes > currentMinutes) {
                    if (count == 3) break;

                    upcoming.append(lesson.number)
                            .append(". ")
                            .append(lesson.subject)
                            .append("\n")
                            .append(lesson.start)
                            .append(" — ")
                            .append(lesson.end)
                            .append("\n\n");

                    count++;
                }
            }

            if (upcoming.length() == 0) {
                upcoming.append("Больше уроков нет");
            }

            views.setTextViewText(
                    R.id.widget_upcoming,
                    upcoming.toString().trim()
            );

            manager.updateAppWidget(id, views);
        }
    }
}
