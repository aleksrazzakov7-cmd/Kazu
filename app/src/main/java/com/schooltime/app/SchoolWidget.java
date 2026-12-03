
package com.schooltime.app;

import android.appwidget.AppWidgetProvider;
import android.appwidget.AppWidgetManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.widget.RemoteViews;
import android.app.PendingIntent;
import android.content.Intent;
import android.graphics.Color;

import java.util.Calendar;

public class SchoolWidget extends AppWidgetProvider {

    @Override
    public void onUpdate(Context context,
            AppWidgetManager manager, int[] ids) {

        SharedPreferences design = context.getSharedPreferences(
            "design", Context.MODE_PRIVATE
        );

        SharedPreferences schedule = context.getSharedPreferences(
            "schedule", Context.MODE_PRIVATE
        );

        int accent = design.getInt("accent", 0xFFB69CFF);
        boolean light = design.getBoolean("light", false);

        int textColor = light ? 0xFF172033 : Color.WHITE;
        int mutedColor = light ? 0xFF68758A : 0xFFA99ABF;

        Calendar calendar = Calendar.getInstance();
        int dayNumber = calendar.get(Calendar.DAY_OF_WEEK);

        String day = getDayName(dayNumber);

        String savedSchedule = schedule.getString(
            "schedule_data", ""
        );

        StringBuilder lessonText = new StringBuilder();

        if (dayNumber == Calendar.SATURDAY ||
            dayNumber == Calendar.SUNDAY) {

            lessonText.append("Сегодня выходной 🎉");

        } else {

            String[] lines = savedSchedule.split("\n");

            for (String line : lines) {
                String[] parts = line.split("\\|", -1);

                if (parts.length >= 5 &&
                    normalize(parts[0]).equals(normalize(day))) {

                    if (lessonText.length() > 0) {
                        lessonText.append("\n");
                    }

                    lessonText.append(parts[3])
                        .append("  ")
                        .append(parts[2]);
                }
            }

            if (lessonText.length() == 0) {
                lessonText.append("Расписание не найдено");
            }
        }

        for (int id : ids) {

            RemoteViews views = new RemoteViews(
                context.getPackageName(),
                R.layout.school_widget
            );

            views.setTextViewText(
                R.id.widget_day,
                day.toUpperCase()
            );

            views.setTextViewText(
                R.id.widget_lessons,
                lessonText.toString()
            );

            views.setTextViewText(
                R.id.widget_stop,
                "Не выбрана"
            );

            views.setTextViewText(
                R.id.widget_timer,
                "--:--"
            );

            views.setTextColor(
                R.id.widget_day, accent
            );

            views.setTextColor(
                R.id.widget_lessons, textColor
            );

            views.setTextColor(
                R.id.widget_stop, textColor
            );

            views.setTextColor(
                R.id.widget_timer, accent
            );

            Intent intent = new Intent(
                context, MainActivity.class
            );

            PendingIntent pending = PendingIntent.getActivity(
                context,
                0,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT |
                PendingIntent.FLAG_IMMUTABLE
            );

            views.setOnClickPendingIntent(
                R.id.widget_day, pending
            );

            manager.updateAppWidget(id, views);
        }
    }

    private String getDayName(int day) {
        switch (day) {
            case Calendar.MONDAY:
                return "Понедельник";
            case Calendar.TUESDAY:
                return "Вторник";
            case Calendar.WEDNESDAY:
                return "Среда";
            case Calendar.THURSDAY:
                return "Четверг";
            case Calendar.FRIDAY:
                return "Пятница";
            case Calendar.SATURDAY:
                return "Суббота";
            default:
                return "Воскресенье";
        }
    }

    private String normalize(String value) {
        return value.trim().toLowerCase()
            .replace("ё", "е");
    }
}
