package com.schooltime.app;

import android.appwidget.AppWidgetProvider;
import android.appwidget.AppWidgetManager;
import android.content.Context;
import android.widget.RemoteViews;

public class SchoolWidget extends AppWidgetProvider {

    @Override
    public void onUpdate(
            Context context,
            AppWidgetManager manager,
            int[] ids) {

        for (int id : ids) {
            RemoteViews views = new RemoteViews(
                    context.getPackageName(),
                    R.layout.school_widget
            );

            views.setTextViewText(
                    R.id.test_widget,
                    "SCHOOL TIME\nВИДЖЕТ РАБОТАЕТ!"
            );

            manager.updateAppWidget(id, views);
        }
    }
}
