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

        RemoteViews views = new RemoteViews(
                context.getPackageName(),
                R.layout.school_widget
        );

        manager.updateAppWidget(ids, views);
    }
}
