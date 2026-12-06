
package com.schooltime.app;

import android.app.Activity;
import android.appwidget.AppWidgetManager;
import android.app.AlertDialog;
import android.os.Bundle;
import android.content.SharedPreferences;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.*;

import java.util.ArrayList;
import java.util.Calendar;

public class MainActivity extends Activity {

    LinearLayout root;
    int accent;
    boolean gradient;
    boolean light;
    SharedPreferences prefs;
    String selectedDay;

    final int PINK = 0xFFFF2E88;
    final int CYAN = 0xFF00E5FF;
    final int PURPLE = 0xFF8A42FF;

    String[] days = {
        "Понедельник", "Вторник", "Среда",
        "Четверг", "Пятница"
    };

    String[] themeNames = {
        "HOT PINK", "CYBER BLUE", "PURPLE",
        "MIAMI GREEN", "ORANGE", "RED",
        "NEON ROSE", "GOLD", "ICE", "MONO"
    };

    int[] colors = {
        0xFFFF2E88, 0xFF00D9FF, 0xFF9B59FF,
        0xFF00E5A0, 0xFFFF963D, 0xFFFF405A,
        0xFFFF65B5, 0xFFFFC857, 0xFF8DEBFF,
        0xFFB8B8C8
    };

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);

        prefs = getSharedPreferences("design", MODE_PRIVATE);

        accent = prefs.getInt("accent", PINK);
        gradient = prefs.getBoolean("gradient", true);
        light = prefs.getBoolean("light", false);

        selectedDay = prefs.getString(
            "selected_day", currentDay()
        );

        getWindow().setStatusBarColor(bg());
        getWindow().setNavigationBarColor(bg());

        buildScreen();

        if (getIntent().getBooleanExtra("open_settings", false)) {
            root.post(() -> showSettings());
            getIntent().removeExtra("open_settings");
        }
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);

        if (intent.getBooleanExtra("open_settings", false)) {
            root.post(() -> showSettings());
            intent.removeExtra("open_settings");
        }
    }

    String currentDay() {
        int day = Calendar.getInstance().get(Calendar.DAY_OF_WEEK);

        switch (day) {
            case Calendar.TUESDAY: return "Вторник";
            case Calendar.WEDNESDAY: return "Среда";
            case Calendar.THURSDAY: return "Четверг";
            case Calendar.FRIDAY: return "Пятница";
            default: return "Понедельник";
        }
    }

    int bg() {
        return light ? 0xFFF1F0F8 : 0xFF080611;
    }

    int cardColor() {
        return light ? 0xFFFFFFFF : 0xFF151020;
    }

    int textColor() {
        return light ? 0xFF171329 : Color.WHITE;
    }

    int mutedColor() {
        return light ? 0xFF68758A : 0xFF91899F;
    }

    int dp(float v) {
        return (int)(v * getResources()
            .getDisplayMetrics().density);
    }

    GradientDrawable shape(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(2));
        d.setStroke(dp(1), 0xFF49304F);
        return d;
    }

    GradientDrawable neonShape(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(2));
        d.setStroke(dp(2), CYAN);
        return d;
    }

    GradientDrawable gradientShape() {
        GradientDrawable d = new GradientDrawable(
            GradientDrawable.Orientation.LEFT_RIGHT,
            new int[] { PINK, PURPLE, CYAN }
        );
        d.setCornerRadius(dp(2));
        return d;
    }

    TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setTypeface(
            Typeface.MONOSPACE,
            bold ? Typeface.BOLD : Typeface.NORMAL
        );
        return t;
    }

    LinearLayout column() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }

    LinearLayout.LayoutParams params(int width, int height) {
        return new LinearLayout.LayoutParams(width, height);
    }

    ArrayList<String[]> getLessons() {
        ArrayList<String[]> result = new ArrayList<>();

        String data = prefs.getString("schedule_data", "");

        if (data.isEmpty()) return result;

        String[] lines = data.split("\n");

        for (String line : lines) {
            String[] cells = line.split("\\s*\\|\\s*");

            if (cells.length < 5) continue;

            String day = normalizeDay(cells[0]);
            String number = cells[1].trim();
            String subject = cells[2].trim();
            String start = cells[3].trim();
            String end = cells[4].trim();

            if (day.isEmpty()) continue;
            if (!number.matches("\\d+")) continue;
            if (subject.isEmpty()) continue;

            result.add(new String[] {
                day, number, subject, start, end
            });
        }

        return result;
    }

    String normalizeDay(String value) {
        String s = value.trim().toLowerCase();

        if (s.startsWith("пон")) return "Понедельник";
        if (s.startsWith("вто")) return "Вторник";
        if (s.startsWith("сре")) return "Среда";
        if (s.startsWith("чет")) return "Четверг";
        if (s.startsWith("пят")) return "Пятница";

        return "";
    }

    ArrayList<String[]> getDayLessons() {
        ArrayList<String[]> all = getLessons();
        ArrayList<String[]> result = new ArrayList<>();

        for (String[] lesson : all) {
            if (lesson[0].equals(selectedDay)) {
                result.add(lesson);
            }
        }

        return result;
    }

    void buildScreen() {

        FrameLayout frame = new FrameLayout(this);
        frame.setBackgroundColor(bg());

        PixelBackdrop backdrop = new PixelBackdrop(this);

        frame.addView(backdrop,
            new FrameLayout.LayoutParams(-1, -1));

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(Color.TRANSPARENT);

        root = column();
        root.setPadding(dp(18), dp(22), dp(18), dp(30));

        scroll.addView(root);

        frame.addView(scroll,
            new FrameLayout.LayoutParams(-1, -1));

        setContentView(frame);

        // HEADER

        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);

        LinearLayout titles = column();

        titles.addView(text(
            "SCHOOL TIME", 25, PINK, true
        ));

        TextView subtitle = text(
            "MIAMI // NIGHT SHIFT",
            10, CYAN, true
        );

        subtitle.setPadding(0, dp(5), 0, 0);
        titles.addView(subtitle);

        header.addView(
            titles,
            new LinearLayout.LayoutParams(0, -2, 1)
        );

        TextView settings = text("▣", 23, CYAN, true);
        settings.setGravity(Gravity.CENTER);
        settings.setBackground(shape(cardColor(), 2));
        settings.setOnClickListener(v -> showSettings());

        header.addView(settings, params(dp(50), dp(50)));
        root.addView(header);

        addSpace(22);

        root.addView(text(
            "■ SYSTEM ONLINE  /  PLAYER 01",
            10, CYAN, true
        ));

        addSpace(12);

        // DAILY MISSION

        ArrayList<String[]> lessons = getDayLessons();

        String firstTime = "09:00";
        String lastTime = "15:10";

        if (!lessons.isEmpty()) {
            firstTime = lessons.get(0)[3];
            lastTime = lessons.get(lessons.size() - 1)[4];
        }

        LinearLayout hero = column();
        hero.setPadding(dp(20), dp(22), dp(20), dp(22));

        hero.setBackground(
            gradient ? gradientShape() : neonShape(accent, 2)
        );

        hero.addView(text(
            "[ DAILY MISSION ]",
            11, Color.WHITE, true
        ));

        TextView dayTitle = text(
            selectedDay.toUpperCase(),
            19, Color.WHITE, true
        );

        dayTitle.setPadding(0, dp(13), 0, dp(5));
        hero.addView(dayTitle);

        hero.addView(text(
            firstTime + "  >>  " + lastTime,
            20, Color.WHITE, true
        ));

        TextView count = text(
            "TOTAL LESSONS: " + lessons.size(),
            11, Color.WHITE, true
        );

        count.setPadding(0, dp(12), 0, 0);
        hero.addView(count);

        root.addView(hero, params(-1, -2));

        addSpace(18);

        // IMPORT

        TextView importButton = text(
            "＋  IMPORT SCHEDULE",
            14, Color.WHITE, true
        );

        importButton.setGravity(Gravity.CENTER);
        importButton.setBackground(neonShape(PINK, 2));

        importButton.setOnClickListener(
            v -> ScheduleImport.open(this)
        );

        root.addView(importButton, params(-1, dp(55)));

        addSpace(24);

        // DAYS

        root.addView(text(
            "01 // SELECT DAY",
            13, CYAN, true
        ));

        addSpace(12);

        HorizontalScrollView dayScroll =
            new HorizontalScrollView(this);

        dayScroll.setHorizontalScrollBarEnabled(false);

        LinearLayout dayRow = new LinearLayout(this);
        dayRow.setOrientation(LinearLayout.HORIZONTAL);

        for (String day : days) {

            boolean selected = day.equals(selectedDay);

            TextView button = text(
                day.substring(0, 3).toUpperCase(),
                12,
                selected ? Color.WHITE : mutedColor(),
                true
            );

            button.setGravity(Gravity.CENTER);
            button.setPadding(
                dp(15), dp(13), dp(15), dp(13)
            );

            button.setBackground(
                shape(selected ? accent : cardColor(), 2)
            );

            LinearLayout.LayoutParams bp =
                params(-2, dp(44));

            bp.rightMargin = dp(8);
            dayRow.addView(button, bp);

            button.setOnClickListener(v -> {
                selectedDay = day;

                prefs.edit()
                    .putString("selected_day", day)
                    .apply();

                buildScreen();
            });
        }

        dayScroll.addView(dayRow);
        root.addView(dayScroll);

        addSpace(25);

        // LESSONS

        LinearLayout section = new LinearLayout(this);
        section.setGravity(Gravity.CENTER_VERTICAL);

        section.addView(
            text("02 // MISSION LIST", 14, CYAN, true),
            new LinearLayout.LayoutParams(0, -2, 1)
        );

        section.addView(text(
            lessons.size() + " FOUND",
            10, PINK, true
        ));

        root.addView(section);

        addSpace(13);

        if (lessons.isEmpty()) {

            LinearLayout empty = column();
            empty.setGravity(Gravity.CENTER);
            empty.setPadding(
                dp(20), dp(30), dp(20), dp(30)
            );

            empty.setBackground(shape(cardColor(), 2));

            empty.addView(text(
                "[ NO DATA FOUND ]",
                15, PINK, true
            ));

            TextView hint = text(
                "Import your HTML or XLSX schedule",
                11, mutedColor(), false
            );

            hint.setPadding(0, dp(10), 0, 0);
            empty.addView(hint);

            root.addView(empty, params(-1, -2));

        } else {

            for (String[] lesson : lessons) {

                LinearLayout row = new LinearLayout(this);
                row.setGravity(Gravity.CENTER_VERTICAL);
                row.setPadding(
                    dp(13), dp(13), dp(13), dp(13)
                );

                row.setBackground(shape(cardColor(), 2));

                TextView number = text(
                    "#" + lesson[1], 14, PINK, true
                );

                number.setGravity(Gravity.CENTER);
                number.setBackground(shape(0xFF29203D, 2));

                row.addView(number, params(dp(52), dp(42)));

                LinearLayout info = column();
                info.setPadding(dp(12), 0, 0, 0);

                info.addView(text(
                    lesson[2], 14, textColor(), true
                ));

                TextView time = text(
                    lesson[3] + "  -  " + lesson[4],
                    11, CYAN, true
                );

                time.setPadding(0, dp(5), 0, 0);
                info.addView(time);

                row.addView(
                    info,
                    new LinearLayout.LayoutParams(0, -2, 1)
                );

                LinearLayout.LayoutParams rp =
                    params(-1, -2);

                rp.bottomMargin = dp(9);
                root.addView(row, rp);
            }
        }

        addSpace(20);

        // APP SETTINGS

        TextView design = text(
            "⚙  APP CUSTOMIZATION",
            13, Color.WHITE, true
        );

        design.setGravity(Gravity.CENTER);
        design.setBackground(neonShape(PURPLE, 2));
        design.setOnClickListener(v -> showSettings());

        root.addView(design, params(-1, dp(53)));

        addSpace(10);

        // WIDGET SETTINGS

        TextView widgetSettings = text(
            "▣  WIDGET CUSTOMIZATION",
            13, Color.WHITE, true
        );

        widgetSettings.setGravity(Gravity.CENTER);
        widgetSettings.setBackground(
            neonShape(0xFF202D49, 2)
        );

        widgetSettings.setOnClickListener(v -> {
            startActivity(
                new Intent(this, WidgetSettingsActivity.class)
            );
        });

        root.addView(widgetSettings, params(-1, dp(53)));

        addSpace(18);

        TextView footer = text(
            "MIAMI NIGHT SHIFT  //  END OF LINE",
            9, mutedColor(), true
        );

        footer.setGravity(Gravity.CENTER);
        root.addView(footer);
    }

    void addSpace(int height) {
        View space = new View(this);
        root.addView(space, params(1, dp(height)));
    }

    void showSettings() {

        LinearLayout panel = column();
        panel.setPadding(
            dp(18), dp(12), dp(18), dp(12)
        );
        panel.setBackgroundColor(bg());

        panel.addView(text(
            "SELECT COLOR THEME",
            15, CYAN, true
        ));

        addDialogSpace(panel, 12);

        for (int i = 0; i < themeNames.length; i++) {

            final int index = i;

            LinearLayout item = new LinearLayout(this);
            item.setGravity(Gravity.CENTER_VERTICAL);
            item.setPadding(
                dp(10), dp(10), dp(10), dp(10)
            );

            View dot = new View(this);
            dot.setBackground(shape(colors[i], 2));

            item.addView(dot, params(dp(27), dp(27)));

            TextView name = text(
                themeNames[i], 13, textColor(), true
            );

            name.setPadding(dp(12), 0, 0, 0);

            item.addView(
                name,
                new LinearLayout.LayoutParams(0, -2, 1)
            );

            if (accent == colors[i]) {
                item.addView(text("✓", 17, CYAN, true));
            }

            item.setOnClickListener(v -> {
                accent = colors[index];

                prefs.edit()
                    .putInt("accent", accent)
                    .apply();

                buildScreen();
                updateWidget();
            });

            panel.addView(item);
        }

        addDialogSpace(panel, 15);

        Switch gradientSwitch = new Switch(this);
        gradientSwitch.setText("NEON GRADIENT");
        gradientSwitch.setTextColor(textColor());
        gradientSwitch.setChecked(gradient);

        gradientSwitch.setOnCheckedChangeListener(
            (button, checked) -> {
                gradient = checked;

                prefs.edit()
                    .putBoolean("gradient", gradient)
                    .apply();

                buildScreen();
                updateWidget();
            }
        );

        panel.addView(gradientSwitch);

        addDialogSpace(panel, 12);

        Switch lightSwitch = new Switch(this);
        lightSwitch.setText("LIGHT MODE");
        lightSwitch.setTextColor(textColor());
        lightSwitch.setChecked(light);

        lightSwitch.setOnCheckedChangeListener(
            (button, checked) -> {
                light = checked;

                prefs.edit()
                    .putBoolean("light", light)
                    .apply();

                getWindow().setStatusBarColor(bg());
                getWindow().setNavigationBarColor(bg());

                buildScreen();
                updateWidget();
            }
        );

        panel.addView(lightSwitch);

        ScrollView sc = new ScrollView(this);
        sc.addView(panel);

        new AlertDialog.Builder(this)
            .setTitle("ARCADE SETTINGS")
            .setView(sc)
            .setPositiveButton("CLOSE", null)
            .show();
    }

    void addDialogSpace(LinearLayout panel, int height) {
        View v = new View(this);
        panel.addView(v, params(1, dp(height)));
    }

    void updateWidget() {

        Intent intent = new Intent(this, SchoolWidget.class);

        intent.setAction(
            AppWidgetManager.ACTION_APPWIDGET_UPDATE
        );

        int[] ids = AppWidgetManager
            .getInstance(this)
            .getAppWidgetIds(
                new android.content.ComponentName(
                    this, SchoolWidget.class
                )
            );

        intent.putExtra(
            AppWidgetManager.EXTRA_APPWIDGET_IDS,
            ids
        );

        sendBroadcast(intent);
    }

    @Override
    protected void onActivityResult(
        int requestCode,
        int resultCode,
        Intent data
    ) {
        super.onActivityResult(
            requestCode, resultCode, data
        );

        if (requestCode == ScheduleImport.REQUEST_CODE
                && resultCode == RESULT_OK
                && data != null) {

            try {

                String result = ScheduleImport.read(
                    this, data.getData()
                );

                prefs.edit()
                    .putString("schedule_data", result)
                    .apply();

                ArrayList<String[]> all = getLessons();

                if (!hasDay(selectedDay, all)) {
                    selectedDay = "Понедельник";
                }

                prefs.edit()
                    .putString("selected_day", selectedDay)
                    .apply();

                buildScreen();
                updateWidget();

                new AlertDialog.Builder(this)
                    .setTitle("SCHEDULE SAVED")
                    .setMessage(
                        "Расписание успешно импортировано."
                    )
                    .setPositiveButton("OK", null)
                    .show();

            } catch (Exception e) {

                new AlertDialog.Builder(this)
                    .setTitle("IMPORT ERROR")
                    .setMessage(String.valueOf(e.getMessage()))
                    .setPositiveButton("OK", null)
                    .show();
            }
        }
    }

    boolean hasDay(
        String day,
        ArrayList<String[]> all
    ) {
        for (String[] lesson : all) {
            if (lesson[0].equals(day)) return true;
        }

        return false;
    }

    // MIAMI TIGER PIXEL ART BACKGROUND

    class PixelBackdrop extends View {

        Paint paint = new Paint();

        String[] tiger = {
            ".....PPPP........PPPP.....",
            "....POOOPP......PPOOOP....",
            "...POOOOOPP....PPOOOOOP...",
            "..POOOOOOOPP..PPOOOOOOOP..",
            ".POOOOOOOOOPPPPOOOOOOOOOP.",
            "PPOOOOOOOOOOOOOOOOOOOOOOPP",
            "PPOOOOOOOOOOOOOOOOOOOOOOPP",
            "PPOOOOOSSOOOOOOOOSSOOOOOPP",
            "PPOOOOSSSSOOOOOOSSSSOOOOPP",
            "PPOOOOSCCSOOOOOOSCCSOOOOPP",
            "PPOOOOSSSSOOOOOOSSSSOOOOPP",
            ".PPOOOOOOOOOOOOOOOOOOOOPP.",
            "..PPOOOOSSSSSSSSOOOOOPP..",
            "...PPOOOSSSSSSSSOOOPP...",
            "....PPOOOSSSSSSOOOPP....",
            ".....PPOOOSSSSOOOPP.....",
            "......PPOOOOOOOOPP......",
            ".......PPOOOOOOPP.......",
            "........PPOOOOPP........",
            ".........PPOOPP.........",
            "..........PPPP.........."
        };

        PixelBackdrop(Activity context) {
            super(context);
            paint.setAntiAlias(false);
            setLayerType(View.LAYER_TYPE_SOFTWARE, null);
        }

        void rect(Canvas canvas, int color,
                  float x, float y, float width, float height) {
            paint.setColor(color);
            canvas.drawRect(
                x, y, x + width, y + height, paint
            );
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);

            canvas.drawColor(bg());

            float w = getWidth();
            float h = getHeight();

            if (w <= 0 || h <= 0) return;

            // RETRO GRID

            float grid = dp(20);

            for (float x = 0; x < w; x += grid) {
                rect(canvas, 0x181D9AFF,
                    x, 0, dp(1), h);
            }

            for (float y = 0; y < h; y += grid) {
                rect(canvas, 0x181D9AFF,
                    0, y, w, dp(1));
            }

            // HORIZON NEON

            float horizon = h * 0.30f;

            rect(canvas, 0x22FF2E88,
                0, horizon, w, dp(2));

            rect(canvas, 0x1800E5FF,
                0, horizon + dp(5), w, dp(1));

            // SUNSET PIXEL SUN

            float sunX = w - dp(75);
            float sunY = dp(105);
            float sunSize = dp(8);

            int[] sunColors = {
                0x55FF2E88,
                0x44FF963D,
                0x3300E5FF
            };

            for (int i = 0; i < 3; i++) {
                paint.setColor(sunColors[i]);
                canvas.drawCircle(
                    sunX, sunY,
                    dp(35 + i * 13), paint
                );
            }

            for (int i = 0; i < 5; i++) {
                rect(canvas, 0xAAFF963D,
                    sunX - dp(35),
                    sunY - dp(18) + i * dp(10),
                    dp(70), sunSize);
            }

            // TIGER MASK SHADOW

            float cell = Math.min(
                dp(13), w / 29f
            );

            float maskWidth = cell * 27;
            float startX = (w - maskWidth) / 2f;
            float startY = dp(145);

            // MASK GLOW

            paint.setColor(0x22FF2E88);
            canvas.drawRect(
                startX - dp(12),
                startY - dp(12),
                startX + maskWidth + dp(12),
                startY + tiger.length * cell + dp(12),
                paint
            );

            // MASK PIXELS

            for (int row = 0; row < tiger.length; row++) {
                String line = tiger[row];

                for (int col = 0; col < line.length(); col++) {

                    char pixel = line.charAt(col);

                    if (pixel == '.') continue;

                    int color;

                    switch (pixel) {
                        case 'P':
                            color = 0xCC29143E;
                            break;

                        case 'O':
                            color = 0x997F3B32;
                            break;

                        case 'S':
                            color = 0xBB24132D;
                            break;

                        case 'C':
                            color = 0xCC00D9FF;
                            break;

                        default:
                            color = 0xFF000000;
                    }

                    float x = startX + col * cell;
                    float y = startY + row * cell;

                    rect(canvas, color,
                        x, y, cell, cell);
                }
            }

            // PIXEL EYE HIGHLIGHTS

            rect(canvas, 0xFF00E5FF,
                startX + cell * 8,
                startY + cell * 9,
                cell * 2, cell);

            rect(canvas, 0xFF00E5FF,
                startX + cell * 17,
                startY + cell * 9,
                cell * 2, cell);

            // SCANLINES

            for (float y = 0; y < h; y += dp(5)) {
                rect(canvas, 0x09000000,
                    0, y, w, dp(1));
            }

            // RANDOM-LOOKING FIXED PIXEL DECORATIONS

            int[] px = {
                13, 49, 81, 24, 92, 67, 37,
                7, 56, 73, 18, 88
            };

            int[] py = {
                42, 72, 53, 91, 31, 84,
                62, 22, 95, 45, 77, 16
            };

            for (int i = 0; i < px.length; i++) {
                float x = w * px[i] / 100f;
                float y = h * py[i] / 100f;

                rect(canvas,
                    i % 2 == 0 ? 0x66FF2E88 : 0x6600E5FF,
                    x, y, dp(4), dp(4));
            }

            // BOTTOM NEON CITY LINE

            float bottom = h - dp(85);

            rect(canvas, 0x33FF2E88,
                0, bottom, w, dp(2));

            for (int i = 0; i < 12; i++) {
                float x = i * w / 12f;
                float buildingHeight = dp(12 + (i * 17) % 35);

                rect(canvas, 0x221C9CBB,
                    x, bottom - buildingHeight,
                    dp(12), buildingHeight);
            }
        }
    }
}
