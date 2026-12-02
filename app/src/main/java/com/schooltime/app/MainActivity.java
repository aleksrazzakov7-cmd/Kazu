
package com.schooltime.app;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.ScrollView;
import android.graphics.Typeface;

public class MainActivity extends Activity {

    LinearLayout root;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().setStatusBarColor(Color.rgb(12, 12, 16));
        getWindow().setNavigationBarColor(Color.rgb(12, 12, 16));

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(Color.rgb(12, 12, 16));

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(24, 35, 24, 30);

        scroll.addView(root);
        setContentView(scroll);

        TextView title = new TextView(this);
        title.setText("SCHOOL TIME");
        title.setTextSize(29);
        title.setTextColor(Color.WHITE);
        title.setTypeface(null, Typeface.BOLD);
        root.addView(title);

        addText("ТВОЁ РАСПИСАНИЕ", 14, Color.GRAY);
        addText("09:00 — 15:10", 23, Color.WHITE);

        addText("УРОКИ", 17, Color.rgb(100, 180, 255));

        String[][] lessons = {
            {"1 урок", "09:00 — 09:40"},
            {"2 урок", "09:50 — 10:30"},
            {"3 урок", "10:50 — 11:30"},
            {"4 урок", "11:50 — 12:30"},
            {"5 урок", "12:50 — 13:30"},
            {"6 урок", "13:40 — 14:20"},
            {"7 урок", "14:30 — 15:10"}
        };

        for (String[] lesson : lessons) {
            addText(lesson[0] + "       " + lesson[1],
                    18, Color.WHITE);
        }
    }

    void addText(String value, int size, int color) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        view.setPadding(0, 16, 0, 16);
        root.addView(view);
    }
}
