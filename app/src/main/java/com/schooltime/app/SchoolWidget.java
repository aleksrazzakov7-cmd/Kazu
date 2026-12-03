
package com.schooltime.app;

import android.appwidget.AppWidgetProvider;
import android.appwidget.AppWidgetManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.widget.RemoteViews;
import android.app.PendingIntent;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import java.util.Calendar;

public class SchoolWidget extends AppWidgetProvider {

    @Override
    public void onUpdate(Context context,
            AppWidgetManager manager, int[] ids) {

        SharedPreferences prefs =
            context.getSharedPreferences("design", Context.MODE_PRIVATE);

        int accent = prefs.getInt("accent", 0xFF3987FF);
        boolean gradient = prefs.getBoolean("gradient", true);
        boolean light = prefs.getBoolean("light", false);

        int background = light ? 0xFFF1F4FA : 0xFF10182B;
        int card = light ? 0xFFFFFFFF : 0xFF19243B;
        int text = light ? 0xFF172033 : Color.WHITE;
        int muted = light ? 0xFF68758A : 0xFF9AA8C0;

        Calendar now = Calendar.getInstance();
        int hour = now.get(Calendar.HOUR_OF_DAY);
        int minute = now.get(Calendar.MINUTE);
        int current = hour * 60 + minute;

        String[][] lessons = {
            {"1", "09:00", "09:40"},
            {"2", "09:50", "10:30"},
            {"3", "10:50", "11:30"},
            {"4", "11:50", "12:30"},
            {"5", "12:50", "13:30"},
            {"6", "13:40", "14:20"},
            {"7", "14:30", "15:10"}
        };

        String status = "Уроки закончились";
        String timer = "До завтра";
        String number = "✓";

        for (String[] lesson : lessons) {
            int start = toMinutes(lesson[1]);
            int end = toMinutes(lesson[2]);

            if (current >= start && current < end) {
                status = "СЕЙЧАС ИДЁТ УРОК";
                number = lesson[0];
                timer = "До конца: " + format(end - current);
                break;
            }

            if (current < start) {
                status = "СЛЕДУЮЩИЙ УРОК";
                number = lesson[0];
                timer = "До звонка: " + format(start - current);
                break;
            }
        }

        for (int id : ids) {
            RemoteViews views = new RemoteViews(
                context.getPackageName(),
                R.layout.widget_school
            );

            views.setTextViewText(R.id.widget_clock,
                String.format("%02d:%02d", hour, minute));

            views.setTextViewText(R.id.widget_status,
                status + " • №" + number);

            views.setTextViewText(R.id.widget_timer, timer);

            views.setInt(R.id.widget_root, "setBackgroundColor", background);

            Intent intent = new Intent(context, MainActivity.class);

            PendingIntent pending = PendingIntent.getActivity(
                context, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT |
                PendingIntent.FLAG_IMMUTABLE
            );

            views.setOnClickPendingIntent(R.id.widget_root, pending);

            manager.updateAppWidget(id, views);
        }
    }

    private int toMinutes(String time) {
        String[] parts = time.split(":");
        return Integer.parseInt(parts[0]) * 60 +
            Integer.parseInt(parts[1]);
    }

    private String format(int minutes) {
        return String.format("%02d:%02d",
            minutes / 60, minutes % 60);
    }
}
