package com.schooltime.app;

import android.appwidget.AppWidgetProvider;
import android.appwidget.AppWidgetManager;
import android.content.Context;
import android.widget.RemoteViews;

public class SchoolWidget extends AppWidgetProvider {

    @Override
    public void onUpdate(Context context,
                         AppWidgetManager appWidgetManager,
                         int[] appWidgetIds) {

        for (int appWidgetId : appWidgetIds) {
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
                "Моё расписание"
            );

            views.setTextViewText(
                R.id.widget_lessons,
                "Расписание загружается"
            );

            appWidgetManager.updateAppWidget(
                appWidgetId,
                views
            );
        }
    }
}
