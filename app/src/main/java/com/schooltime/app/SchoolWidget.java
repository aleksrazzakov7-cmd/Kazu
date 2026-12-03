
package com.schooltime.app;

import android.appwidget.AppWidgetProvider;
import android.appwidget.AppWidgetManager;
import android.content.Context;
import android.widget.RemoteViews;
import android.app.PendingIntent;
import android.content.Intent;
import android.text.format.DateFormat;
import java.util.Calendar;

public class SchoolWidget extends AppWidgetProvider {

    @Override
    public void onUpdate(Context context,
            AppWidgetManager manager, int[] ids) {

        for (int id : ids) {
            RemoteViews views = new RemoteViews(
                context.getPackageName(),
                R.layout.widget_school
            );

            Calendar now = Calendar.getInstance();

            int hour = now.get(Calendar.HOUR_OF_DAY);
            int minute = now.get(Calendar.MINUTE);
            int current = hour * 60 + minute;

            String[][] lessons = {
                {"1 урок", "09:00", "09:40"},
                {"2 урок", "09:50", "10:30"},
                {"3 урок", "10:50", "11:30"},
                {"4 урок", "11:50", "12:30"},
                {"5 урок", "12:50", "13:30"},
                {"6 урок", "13:40", "14:20"},
                {"7 урок", "14:30", "15:10"}
            };

            String status = "Уроки закончились";
            String timer = "--:--";

            for (String[] lesson : lessons) {
                String[] s = lesson[1].split(":");
                String[] e = lesson[2].split(":");

                int start = Integer.parseInt(s[0]) * 60
                        + Integer.parseInt(s[1]);
                int end = Integer.parseInt(e[0]) * 60
                        + Integer.parseInt(e[1]);

                int target = -1;

                if (current >= start && current < end) {
                    status = "СЕЙЧАС: " + lesson[0];
                    target = end;
                } else if (current < start) {
                    status = "СКОРО: " + lesson[0];
                    target = start;
                }

                if (target >= 0) {
                    int left = target - current;
                    timer = String.format("%02d:%02d",
                            left / 60, left % 60);
                    break;
                }
            }

            views.setTextViewText(
                R.id.widget_clock,
                String.format("%02d:%02d", hour, minute)
            );

            views.setTextViewText(R.id.widget_status, status);
            views.setTextViewText(
                R.id.widget_timer,
                "До звонка: " + timer
            );

            Intent intent = new Intent(context, MainActivity.class);

            PendingIntent pending = PendingIntent.getActivity(
                context, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT
                | PendingIntent.FLAG_IMMUTABLE
            );

            views.setOnClickPendingIntent(R.id.widget_root, pending);

            manager.updateAppWidget(id, views);
        }
    }
}
