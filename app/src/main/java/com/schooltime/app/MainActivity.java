
package com.schooltime.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Random;

public class MainActivity extends Activity {

    private LinearLayout content;
    private LinearLayout bottomNav;
    private FrameLayout mainFrame;

    private SharedPreferences prefs;

    private String selectedDay = "Понедельник";
    private int currentTab = 0;

    private TextView timerText;
    private final Handler handler = new Handler();

    private final String[] days = {
            "Понедельник",
            "Вторник",
            "Среда",
            "Четверг",
            "Пятница"
    };

    private final String[] dayShort = {
            "ПН", "ВТ", "СР", "ЧТ", "ПТ"
    };

    private final int WHITE = Color.WHITE;
    private final int BLACK = 0xFF050505;
    private final int CARD = 0xFF111111;
    private final int MUTED = 0xFF858585;
    private final int LINE = 0xFF292929;

    // Крестики-нолики

    private char[] gameBoard = new char[9];
    private TextView[] gameCells = new TextView[9];
    private boolean gameOver = false;
    private boolean botMode = true;

    private final Random random = new Random();

    private final Runnable timerRunnable = new Runnable() {
        @Override
        public void run() {
            if (currentTab == 3 && timerText != null) {
                updateTimer();
                handler.postDelayed(this, 1000);
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        prefs = getSharedPreferences("design", MODE_PRIVATE);

        selectedDay = prefs.getString(
                "selected_day",
                currentDay()
        );

        getWindow().setStatusBarColor(BLACK);
        getWindow().setNavigationBarColor(BLACK);

        getWindow().getDecorView().setSystemUiVisibility(0);

        buildScreen();

        if (getIntent().getBooleanExtra("open_settings", false)) {
            mainFrame.post(this::showSettings);
            getIntent().removeExtra("open_settings");
        }
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);

        if (intent.getBooleanExtra("open_settings", false)) {
            mainFrame.post(this::showSettings);
            intent.removeExtra("open_settings");
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacks(timerRunnable);
    }

    private int dp(float value) {
        return (int) (value * getResources()
                .getDisplayMetrics().density);
    }

    private GradientDrawable rounded(int color, int radius) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(dp(radius));
        return drawable;
    }

    private GradientDrawable borderShape(
            int color,
            int strokeColor,
            int radius
    ) {
        GradientDrawable drawable = rounded(color, radius);
        drawable.setStroke(dp(1), strokeColor);
        return drawable;
    }

    private TextView makeText(
            String value,
            int size,
            int color,
            boolean bold
    ) {
        TextView text = new TextView(this);
        text.setText(value);
        text.setTextSize(size);
        text.setTextColor(color);
        text.setTypeface(
                Typeface.create("sans-serif", bold
                        ? Typeface.BOLD
                        : Typeface.NORMAL)
        );
        return text;
    }

    private LinearLayout vertical() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        return layout;
    }

    private LinearLayout.LayoutParams lp(int width, int height) {
        return new LinearLayout.LayoutParams(width, height);
    }

    private void space(LinearLayout parent, int height) {
        View view = new View(this);
        parent.addView(view, lp(1, dp(height)));
    }

    private String currentDay() {
        int day = Calendar.getInstance()
                .get(Calendar.DAY_OF_WEEK);

        switch (day) {
            case Calendar.TUESDAY:
                return "Вторник";
            case Calendar.WEDNESDAY:
                return "Среда";
            case Calendar.THURSDAY:
                return "Четверг";
            case Calendar.FRIDAY:
                return "Пятница";
            default:
                return "Понедельник";
        }
    }

    // Получение расписания

    private ArrayList<String[]> getLessons() {
        ArrayList<String[]> result = new ArrayList<>();

        String data = prefs.getString("schedule_data", "");

        if (data == null || data.trim().isEmpty()) {
            return result;
        }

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

            result.add(new String[]{
                    day, number, subject, start, end
            });
        }

        return result;
    }

    private String normalizeDay(String value) {
        String s = value.trim().toLowerCase();

        if (s.startsWith("пон") || s.startsWith("mon"))
            return "Понедельник";

        if (s.startsWith("вто") || s.startsWith("tue"))
            return "Вторник";

        if (s.startsWith("сре") || s.startsWith("wed"))
            return "Среда";

        if (s.startsWith("чет") || s.startsWith("thu"))
            return "Четверг";

        if (s.startsWith("пят") || s.startsWith("fri"))
            return "Пятница";

        return "";
    }

    private ArrayList<String[]> getDayLessons() {
        ArrayList<String[]> result = new ArrayList<>();

        for (String[] lesson : getLessons()) {
            if (lesson[0].equals(selectedDay)) {
                result.add(lesson);
            }
        }

        return result;
    }

    // Основной экран

    private void buildScreen() {
        handler.removeCallbacks(timerRunnable);

        mainFrame = new FrameLayout(this);
        mainFrame.setBackgroundColor(BLACK);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setClipToPadding(false);
        scroll.setBackgroundColor(Color.TRANSPARENT);

        content = vertical();
        content.setPadding(
                dp(20),
                dp(18),
                dp(20),
                dp(115)
        );

        scroll.addView(content);

        mainFrame.addView(
                scroll,
                new FrameLayout.LayoutParams(-1, -1)
        );

        bottomNav = new LinearLayout(this);
        bottomNav.setOrientation(LinearLayout.HORIZONTAL);
        bottomNav.setGravity(Gravity.CENTER);
        bottomNav.setPadding(dp(7), dp(7), dp(7), dp(7));
        bottomNav.setBackground(
                borderShape(0xFF171717, 0xFF333333, 40)
        );

        FrameLayout.LayoutParams navParams =
                new FrameLayout.LayoutParams(
                        -1,
                        dp(67),
                        Gravity.BOTTOM
                );

        navParams.setMargins(
                dp(16),
                0,
                dp(16),
                dp(13)
        );

        mainFrame.addView(bottomNav, navParams);

        setContentView(mainFrame);

        renderCurrentTab();
        renderBottomNav();
    }

    private void renderCurrentTab() {
        content.removeAllViews();

        if (currentTab == 0) {
            showSchedule();
        } else if (currentTab == 2) {
            showGames();
        } else if (currentTab == 3) {
            showTimer();
        }
    }

    // Шапка

    private void addHeader(String subtitle) {
        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);

        LinearLayout titles = vertical();

        TextView title = makeText(
                "SCHOOL TIME",
                24,
                WHITE,
                true
        );

        titles.addView(title);

        TextView sub = makeText(
                subtitle,
                10,
                MUTED,
                true
        );

        sub.setPadding(0, dp(4), 0, 0);
        titles.addView(sub);

        header.addView(
                titles,
                new LinearLayout.LayoutParams(0, -2, 1)
        );

        TextView settings = makeText("⚙", 23, WHITE, false);
        settings.setGravity(Gravity.CENTER);
        settings.setBackground(
                borderShape(CARD, LINE, 30)
        );

        header.addView(settings, lp(dp(47), dp(47)));

        settings.setOnClickListener(v -> showSettings());

        content.addView(header);
    }

    // Раздел расписания

    private void showSchedule() {
        addHeader("YOUR SCHOOL DAY");

        space(content, 24);

        LinearLayout importButton = new LinearLayout(this);
        importButton.setGravity(Gravity.CENTER);
        importButton.setOrientation(LinearLayout.HORIZONTAL);
        importButton.setBackground(
                borderShape(WHITE, WHITE, 30)
        );
        importButton.setPadding(dp(15), 0, dp(15), 0);

        TextView importText = makeText(
                "＋   ИМПОРТИРОВАТЬ РАСПИСАНИЕ",
                12,
                BLACK,
                true
        );

        importButton.addView(importText);

        content.addView(importButton, lp(-1, dp(49)));

        importButton.setOnClickListener(
                v -> ScheduleImport.open(this)
        );

        space(content, 28);

        addSectionTitle("ДНИ НЕДЕЛИ", "01");

        space(content, 12);

        DaySelector selector = new DaySelector();

        content.addView(selector, lp(-1, dp(57)));

        space(content, 25);

        ArrayList<String[]> lessons = getDayLessons();

        LinearLayout summary = vertical();
        summary.setPadding(dp(18), dp(18), dp(18), dp(18));
        summary.setBackground(
                borderShape(0xFF111111, LINE, 22)
        );

        TextView summaryLabel = makeText(
                "ВЫБРАННЫЙ ДЕНЬ",
                10,
                MUTED,
                true
        );

        summary.addView(summaryLabel);

        TextView dayName = makeText(
                selectedDay.toUpperCase(),
                21,
                WHITE,
                true
        );

        dayName.setPadding(0, dp(8), 0, dp(5));
        summary.addView(dayName);

        TextView count = makeText(
                lessons.size() + " УРОКОВ",
                11,
                MUTED,
                true
        );

        summary.addView(count);

        content.addView(summary, lp(-1, -2));

        space(content, 27);

        addSectionTitle("РАСПИСАНИЕ", "02");

        space(content, 13);

        if (lessons.isEmpty()) {
            showEmptySchedule();
        } else {
            for (String[] lesson : lessons) {
                addLessonCard(lesson);
            }
        }

        space(content, 18);

        TextView widgetButton = makeText(
                "НАСТРОЙКА ВИДЖЕТА   →",
                12,
                WHITE,
                true
        );

        widgetButton.setGravity(Gravity.CENTER);
        widgetButton.setBackground(
                borderShape(CARD, LINE, 25)
        );

        content.addView(widgetButton, lp(-1, dp(52)));

        widgetButton.setOnClickListener(v ->
                startActivity(new Intent(
                        this,
                        WidgetSettingsActivity.class
                ))
        );
    }

    private void addSectionTitle(String title, String number) {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);

        TextView left = makeText(
                title,
                13,
                WHITE,
                true
        );

        row.addView(
                left,
                new LinearLayout.LayoutParams(0, -2, 1)
        );

        row.addView(makeText(
                number,
                11,
                MUTED,
                true
        ));

        content.addView(row);
    }

    private void showEmptySchedule() {
        LinearLayout empty = vertical();
        empty.setGravity(Gravity.CENTER);
        empty.setPadding(dp(20), dp(35), dp(20), dp(35));
        empty.setBackground(
                borderShape(CARD, LINE, 20)
        );

        TextView icon = makeText("＋", 30, WHITE, false);
        icon.setGravity(Gravity.CENTER);
        empty.addView(icon);

        TextView title = makeText(
                "ПОКА ПУСТО",
                14,
                WHITE,
                true
        );

        title.setPadding(0, dp(10), 0, dp(5));
        empty.addView(title);

        TextView hint = makeText(
                "Импортируй HTML или XLSX с расписанием",
                11,
                MUTED,
                false
        );

        hint.setGravity(Gravity.CENTER);
        empty.addView(hint);

        content.addView(empty, lp(-1, -2));
    }

    private void addLessonCard(String[] lesson) {
        LinearLayout card = new LinearLayout(this);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(dp(13), dp(13), dp(13), dp(13));
        card.setBackground(
                borderShape(CARD, LINE, 18)
        );

        TextView number = makeText(
                lesson[1],
                15,
                BLACK,
                true
        );

        number.setGravity(Gravity.CENTER);
        number.setBackground(rounded(WHITE, 13));

        card.addView(number, lp(dp(43), dp(43)));

        LinearLayout info = vertical();
        info.setPadding(dp(13), 0, 0, 0);

        TextView subject = makeText(
                lesson[2],
                14,
                WHITE,
                true
        );

        info.addView(subject);

        TextView time = makeText(
                lesson[3] + "  —  " + lesson[4],
                11,
                MUTED,
                false
        );

        time.setPadding(0, dp(5), 0, 0);
        info.addView(time);

        card.addView(
                info,
                new LinearLayout.LayoutParams(0, -2, 1)
        );

        LinearLayout.LayoutParams params = lp(-1, -2);
        params.bottomMargin = dp(9);

        content.addView(card, params);
    }

    // Овальный переключатель дней с анимацией

    private class DaySelector extends View {

        private final Paint paint = new Paint(3);
        private float selectedPosition;
        private final float[] textWidths = new float[5];

        DaySelector() {
            super(MainActivity.this);

            setLayerType(View.LAYER_TYPE_SOFTWARE, null);

            int index = getSelectedIndex();
            selectedPosition = index;

            paint.setTypeface(
                    Typeface.create(
                            "sans-serif",
                            Typeface.BOLD
                    )
            );
            paint.setTextSize(dp(11));
        }

        private int getSelectedIndex() {
            for (int i = 0; i < days.length; i++) {
                if (days[i].equals(selectedDay)) {
                    return i;
                }
            }
            return 0;
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);

            float width = getWidth();
            float height = getHeight();

            if (width <= 0) return;

            float segment = width / 5f;
            float inset = dp(4);

            paint.setColor(0xFF171717);
            canvas.drawRoundRect(
                    new RectF(0, 0, width, height),
                    height / 2,
                    height / 2,
                    paint
            );

            paint.setColor(0xFF303030);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(dp(1));

            canvas.drawRoundRect(
                    new RectF(0, 0, width, height),
                    height / 2,
                    height / 2,
                    paint
            );

            paint.setStyle(Paint.Style.FILL);

            float ballLeft =
                    selectedPosition * segment + inset;

            float ballRight =
                    (selectedPosition + 1) * segment - inset;

            paint.setShadowLayer(
                    dp(7),
                    0,
                    dp(2),
                    0x66FFFFFF
            );

            paint.setShader(
                    new android.graphics.LinearGradient(
                            0,
                            inset,
                            0,
                            height - inset,
                            new int[]{
                                    0xFFFFFFFF,
                                    0xFFE8E8E8,
                                    0xFFBDBDBD
                            },
                            null,
                            android.graphics.Shader.TileMode.CLAMP
                    )
            );

            canvas.drawRoundRect(
                    new RectF(
                            ballLeft,
                            inset,
                            ballRight,
                            height - inset
                    ),
                    height / 2,
                    height / 2,
                    paint
            );

            paint.clearShadowLayer();
            paint.setShader(null);

            paint.setColor(0x66FFFFFF);

            canvas.drawRoundRect(
                    new RectF(
                            ballLeft + dp(5),
                            inset + dp(2),
                            ballRight - dp(5),
                            inset + dp(8)
                    ),
                    dp(8),
                    dp(8),
                    paint
            );

            for (int i = 0; i < 5; i++) {
                boolean selected =
                        Math.round(selectedPosition) == i;

                paint.setTextSize(dp(11));
                paint.setTypeface(
                        Typeface.create(
                                "sans-serif",
                                Typeface.BOLD
                        )
                );

                paint.setColor(
                        selected ? BLACK : 0xFF999999
                );

                String label = dayShort[i];

                float textWidth = paint.measureText(label);
                float x = i * segment +
                        (segment - textWidth) / 2f;

                float y = height / 2f -
                        (paint.ascent() + paint.descent()) / 2f;

                canvas.drawText(label, x, y, paint);
            }
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            if (event.getAction() == MotionEvent.ACTION_UP) {
                int index = (int) (
                        event.getX() / (getWidth() / 5f)
                );

                index = Math.max(0, Math.min(4, index));

                selectDay(index);
                return true;
            }

            return true;
        }

        private void selectDay(int index) {
            selectedDay = days[index];

            prefs.edit()
                    .putString("selected_day", selectedDay)
                    .apply();

            float start = selectedPosition;

            android.animation.ValueAnimator animator =
                    android.animation.ValueAnimator.ofFloat(
                            start,
                            index
                    );

            animator.setDuration(320);
            animator.setInterpolator(
                    new DecelerateInterpolator()
            );

            animator.addUpdateListener(animation -> {
                selectedPosition =
                        (float) animation.getAnimatedValue();

                invalidate();
            });

            animator.start();

            handler.postDelayed(() -> {
                if (currentTab == 0) {
                    renderCurrentTab();
                    renderBottomNav();
                }
            }, 340);
        }
    }

    // Нижняя навигация

    private void renderBottomNav() {
        bottomNav.removeAllViews();

        String[] labels = {
                "ДОМ",
                "ВИДЖЕТ",
                "ИГРЫ",
                "ТАЙМЕР"
        };

        String[] icons = {
                "⌂",
                "▦",
                "✕",
                "◷"
        };

        for (int i = 0; i < 4; i++) {
            final int tab = i;

            LinearLayout item = vertical();
            item.setGravity(Gravity.CENTER);
            item.setPadding(dp(3), dp(4), dp(3), dp(4));

            boolean active = currentTab == i;

            if (active) {
                item.setBackground(
                        rounded(WHITE, 30)
                );
            }

            TextView icon = makeText(
                    icons[i],
                    17,
                    active ? BLACK : 0xFFAAAAAA,
                    true
            );

            icon.setGravity(Gravity.CENTER);
            item.addView(icon);

            TextView label = makeText(
                    labels[i],
                    8,
                    active ? BLACK : 0xFF888888,
                    true
            );

            label.setGravity(Gravity.CENTER);
            label.setPadding(0, dp(2), 0, 0);
            item.addView(label);

            bottomNav.addView(
                    item,
                    new LinearLayout.LayoutParams(0, -1, 1)
            );

            item.setOnClickListener(v -> {
                if (tab == 1) {
                    startActivity(new Intent(
                            this,
                            WidgetSettingsActivity.class
                    ));
                    return;
                }

                currentTab = tab;

                renderCurrentTab();
                renderBottomNav();
            });
        }
    }

    // Настройки приложения

    private void showSettings() {
        String[] options = {
                "Чёрно-белый стиль",
                "Сбросить выбранный день",
                "О программе"
        };

        new AlertDialog.Builder(this)
                .setTitle("SCHOOL TIME")
                .setItems(options, (dialog, which) -> {
                    if (which == 1) {
                        selectedDay = currentDay();

                        prefs.edit()
                                .putString("selected_day", selectedDay)
                                .apply();

                        currentTab = 0;
                        renderCurrentTab();
                        renderBottomNav();

                    } else if (which == 2) {
                        new AlertDialog.Builder(this)
                                .setTitle("SCHOOL TIME")
                                .setMessage(
                                        "Твоё расписание. Твой порядок.\n\n" +
                                        "Работает без интернета."
                                )
                                .setPositiveButton("OK", null)
                                .show();
                    }
                })
                .setNegativeButton("ЗАКРЫТЬ", null)
                .show();
    }

    // Раздел игр

    private void showGames() {
        addHeader("OFFLINE ARCADE");

        space(content, 25);

        addSectionTitle("ИГРЫ БЕЗ ИНТЕРНЕТА", "03");

        space(content, 15);

        TextView gameTitle = makeText(
                "КРЕСТИКИ-НОЛИКИ",
                18,
                WHITE,
                true
        );

        content.addView(gameTitle);

        TextView gameDescription = makeText(
                "Играй против бота прямо на телефоне",
                12,
                MUTED,
                false
        );

        gameDescription.setPadding(0, dp(6), 0, dp(15));
        content.addView(gameDescription);

        LinearLayout modeRow = new LinearLayout(this);

        Button botButton = new Button(this);
        botButton.setText("ПРОТИВ БОТА");
        botButton.setTextSize(10);
        botButton.setTextColor(BLACK);
        botButton.setBackground(rounded(WHITE, 20));

        modeRow.addView(
                botButton,
                new LinearLayout.LayoutParams(0, dp(45), 1)
        );

        Button twoButton = new Button(this);
        twoButton.setText("2 ИГРОКА");
        twoButton.setTextSize(10);
        twoButton.setTextColor(WHITE);
        twoButton.setBackground(rounded(CARD, 20));

        LinearLayout.LayoutParams twoParams =
                new LinearLayout.LayoutParams(0, dp(45), 1);

        twoParams.leftMargin = dp(8);
        modeRow.addView(twoButton, twoParams);

        content.addView(modeRow);

        botButton.setOnClickListener(v -> {
            botMode = true;
            resetGame();
            renderCurrentTab();
        });

        twoButton.setOnClickListener(v -> {
            botMode = false;
            resetGame();
            renderCurrentTab();
        });

        space(content, 18);

        GridLayout board = new GridLayout(this);
        board.setColumnCount(3);
        board.setRowCount(3);

        for (int i = 0; i < 9; i++) {
            final int index = i;

            TextView cell = makeText("", 32, WHITE, true);
            cell.setGravity(Gravity.CENTER);
            cell.setBackground(
                    borderShape(CARD, LINE, 17)
            );

            GridLayout.LayoutParams params =
                    new GridLayout.LayoutParams();

            params.width = 0;
            params.height = dp(92);
            params.columnSpec =
                    GridLayout.spec(i % 3, 1f);
            params.rowSpec =
                    GridLayout.spec(i / 3, 1f);

            params.setMargins(
                    dp(4), dp(4), dp(4), dp(4)
            );

            board.addView(cell, params);

            gameCells[i] = cell;

            cell.setOnClickListener(v -> playCell(index));
        }

        content.addView(board, lp(-1, dp(300)));

        space(content, 13);

        TextView status = makeText(
                botMode
                        ? "ТВОЙ ХОД: X"
                        : "ХОД ИГРОКА X",
                13,
                WHITE,
                true
        );

        status.setGravity(Gravity.CENTER);
        status.setTag("game_status");

        content.addView(status);

        space(content, 13);

        TextView reset = makeText(
                "НОВАЯ ИГРА",
                12,
                BLACK,
                true
        );

        reset.setGravity(Gravity.CENTER);
        reset.setBackground(rounded(WHITE, 25));

        content.addView(reset, lp(-1, dp(49)));

        reset.setOnClickListener(v -> {
            resetGame();
            renderCurrentTab();
        });

        space(content, 22);

        LinearLayout other = vertical();
        other.setPadding(dp(17), dp(18), dp(17), dp(18));
        other.setBackground(
                borderShape(CARD, LINE, 18)
        );

        other.addView(makeText(
                "МОРСКОЙ БОЙ",
                15,
                WHITE,
                true
        ));

        TextView soon = makeText(
                "Следующая игра в разработке",
                11,
                MUTED,
                false
        );

        soon.setPadding(0, dp(7), 0, 0);
        other.addView(soon);

        content.addView(other, lp(-1, -2));
    }

    private void resetGame() {
        gameBoard = new char[9];
        gameOver = false;
    }

    private void playCell(int index) {
        if (gameOver || gameBoard[index] != '\0') return;

        gameBoard[index] = 'X';

        if (checkWinner('X')) {
            gameOver = true;
            renderCurrentTab();
            showGameResult("Ты победил!");
            return;
        }

        if (isBoardFull()) {
            gameOver = true;
            renderCurrentTab();
            showGameResult("Ничья!");
            return;
        }

        if (botMode) {
            botMove();

            if (checkWinner('O')) {
                gameOver = true;
                renderCurrentTab();
                showGameResult("Бот победил!");
                return;
            }

            if (isBoardFull()) {
                gameOver = true;
                renderCurrentTab();
                showGameResult("Ничья!");
                return;
            }
        }

        renderCurrentTab();
    }

    private void botMove() {
        ArrayList<Integer> available = new ArrayList<>();

        for (int i = 0; i < 9; i++) {
            if (gameBoard[i] == '\0') {
                available.add(i);
            }
        }

        if (!available.isEmpty()) {
            int move = available.get(
                    random.nextInt(available.size())
            );

            gameBoard[move] = 'O';
        }
    }

    private boolean checkWinner(char player) {
        int[][] wins = {
                {0, 1, 2},
                {3, 4, 5},
                {6, 7, 8},
                {0, 3, 6},
                {1, 4, 7},
                {2, 5, 8},
                {0, 4, 8},
                {2, 4, 6}
        };

        for (int[] line : wins) {
            if (gameBoard[line[0]] == player &&
                    gameBoard[line[1]] == player &&
                    gameBoard[line[2]] == player) {
                return true;
            }
        }

        return false;
    }

    private boolean isBoardFull() {
        for (char cell : gameBoard) {
            if (cell == '\0') return false;
        }

        return true;
    }

    private void showGameResult(String message) {
        new AlertDialog.Builder(this)
                .setTitle("ИГРА ОКОНЧЕНА")
                .setMessage(message)
                .setPositiveButton("ЕЩЁ РАЗ", (d, w) -> {
                    resetGame();
                    renderCurrentTab();
                })
                .setNegativeButton("ЗАКРЫТЬ", null)
                .show();
    }

    // Раздел таймера

    private void showTimer() {
        addHeader("LESSON COUNTDOWN");

        space(content, 25);

        addSectionTitle("ШКОЛЬНЫЙ ТАЙМЕР", "04");

        space(content, 18);

        LinearLayout timerCard = vertical();
        timerCard.setGravity(Gravity.CENTER);
        timerCard.setPadding(
                dp(20), dp(35), dp(20), dp(35)
        );

        timerCard.setBackground(
                borderShape(CARD, LINE, 25)
        );

        TextView label = makeText(
                "ОСТАЛОСЬ ВРЕМЕНИ",
                11,
                MUTED,
                true
        );

        timerCard.addView(label);

        timerText = makeText(
                "--:--",
                48,
                WHITE,
                true
        );

        timerText.setGravity(Gravity.CENTER);
        timerText.setPadding(0, dp(15), 0, dp(15));

        timerCard.addView(timerText);

        TextView hint = makeText(
                "До конца текущего урока",
                12,
                MUTED,
                false
        );

        timerCard.addView(hint);

        content.addView(timerCard, lp(-1, -2));

        space(content, 20);

        TextView description = makeText(
                "Таймер использует время начала и конца уроков из твоего расписания.",
                12,
                MUTED,
                false
        );

        description.setGravity(Gravity.CENTER);
        content.addView(description);

        updateTimer();
        handler.post(timerRunnable);
    }

    private void updateTimer() {
        if (timerText == null) return;

        ArrayList<String[]> lessons = getDayLessons();

        int now = Calendar.getInstance().get(Calendar.HOUR_OF_DAY) * 60
                + Calendar.getInstance().get(Calendar.MINUTE);

        int seconds = Calendar.getInstance().get(Calendar.SECOND);

        for (String[] lesson : lessons) {
            int start = parseMinutes(lesson[3]);
            int end = parseMinutes(lesson[4]);

            if (start >= 0 && end >= 0 &&
                    now >= start && now < end) {

                int remaining = (end - now) * 60 - seconds;

                int minutes = remaining / 60;
                int sec = remaining % 60;

                timerText.setText(
                        String.format(
                                java.util.Locale.getDefault(),
                                "%02d:%02d",
                                minutes,
                                sec
                        )
                );

                return;
            }
        }

        timerText.setText("--:--");
    }

    private int parseMinutes(String time) {
        try {
            String[] parts = time.trim().split(":");

            return Integer.parseInt(parts[0]) * 60
                    + Integer.parseInt(parts[1]);

        } catch (Exception e) {
            return -1;
        }
    }

    // Импорт расписания. Сохраняем прежнюю логику.

    @Override
    protected void onActivityResult(
            int requestCode,
            int resultCode,
            Intent data
    ) {
        super.onActivityResult(
                requestCode,
                resultCode,
                data
        );

        if (requestCode == ScheduleImport.REQUEST_CODE
                && resultCode == RESULT_OK
                && data != null) {

            try {
                String result = ScheduleImport.read(
                        this,
                        data.getData()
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

                currentTab = 0;

                renderCurrentTab();
                renderBottomNav();

                updateWidget();

                new AlertDialog.Builder(this)
                        .setTitle("ГОТОВО")
                        .setMessage(
                                "Расписание успешно импортировано."
                        )
                        .setPositiveButton("ОК", null)
                        .show();

            } catch (Exception e) {
                new AlertDialog.Builder(this)
                        .setTitle("ОШИБКА ИМПОРТА")
                        .setMessage(String.valueOf(e.getMessage()))
                        .setPositiveButton("ОК", null)
                        .show();
            }
        }
    }

    private boolean hasDay(
            String day,
            ArrayList<String[]> all
    ) {
        for (String[] lesson : all) {
            if (lesson[0].equals(day)) return true;
        }

        return false;
    }

    private void updateWidget() {
        Intent intent = new Intent(
                this,
                SchoolWidget.class
        );

        intent.setAction(
                AppWidgetManager.ACTION_APPWIDGET_UPDATE
        );

        int[] ids = AppWidgetManager
                .getInstance(this)
                .getAppWidgetIds(
                        new ComponentName(
                                this,
                                SchoolWidget.class
                        )
                );

        intent.putExtra(
                AppWidgetManager.EXTRA_APPWIDGET_IDS,
                ids
        );

        sendBroadcast(intent);
    }
}
