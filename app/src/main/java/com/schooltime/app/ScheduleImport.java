
package com.schooltime.app;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.database.Cursor;
import android.provider.OpenableColumns;

import java.io.InputStream;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.xmlpull.v1.XmlPullParser;
import android.util.Xml;

public class ScheduleImport {

    public static final int REQUEST_CODE = 501;

    static final String[] TIMES = {
        "09:00|09:40",
        "09:50|10:30",
        "10:50|11:30",
        "11:50|12:30",
        "12:50|13:30",
        "13:40|14:20",
        "14:30|15:10"
    };

    public static void open(Activity activity) {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.setType("*/*");
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        activity.startActivityForResult(intent, REQUEST_CODE);
    }

    public static String read(Activity activity, Uri uri)
            throws Exception {

        String name = getName(activity, uri).toLowerCase();

        if (name.endsWith(".html") || name.endsWith(".htm")) {
            return readHtml(activity, uri);
        }

        if (name.endsWith(".xlsx")) {
            return readXlsx(activity, uri);
        }

        throw new Exception("Выбери HTML или XLSX");
    }

    private static String readHtml(Activity activity, Uri uri)
            throws Exception {

        InputStream input =
            activity.getContentResolver().openInputStream(uri);

        if (input == null) throw new Exception("Не удалось открыть файл");

        ByteArrayOutputStream output = new ByteArrayOutputStream();
        byte[] buffer = new byte[4096];
        int count;

        while ((count = input.read(buffer)) != -1) {
            output.write(buffer, 0, count);
        }
        input.close();

        Document doc = Jsoup.parse(
            new String(output.toByteArray(), StandardCharsets.UTF_8)
        );

        Elements rows = doc.select("tr");
        StringBuilder result = new StringBuilder();

        for (Element row : rows) {
            Elements cells = row.select("th,td");
            if (cells.size() < 5) continue;

            String day = day(cells.get(0).text());
            String number = cells.get(1).text().trim();
            String subject = cells.get(2).text().trim();
            String start = cells.get(3).text().trim();
            String end = cells.get(4).text().trim();

            if (day.isEmpty() || !number.matches("\\d+")
                    || subject.isEmpty()) continue;

            result.append(day).append("|")
                .append(number).append("|")
                .append(subject).append("|")
                .append(start).append("|")
                .append(end).append("\n");
        }

        if (result.length() == 0) {
            throw new Exception("Не удалось найти уроки в HTML");
        }

        return result.toString();
    }

    private static String readXlsx(Activity activity, Uri uri)
            throws Exception {

        InputStream input =
            activity.getContentResolver().openInputStream(uri);

        if (input == null) throw new Exception("Не удалось открыть Excel");

        Map<String, byte[]> files = new HashMap<>();
        ZipInputStream zip = new ZipInputStream(input);
        ZipEntry entry;

        while ((entry = zip.getNextEntry()) != null) {
            if (!entry.isDirectory()) {
                ByteArrayOutputStream out = new ByteArrayOutputStream();
                byte[] buffer = new byte[4096];
                int count;

                while ((count = zip.read(buffer)) != -1) {
                    out.write(buffer, 0, count);
                }

                files.put(entry.getName(), out.toByteArray());
            }
            zip.closeEntry();
        }
        zip.close();

        byte[] sheet = files.get("xl/worksheets/sheet1.xml");
        if (sheet == null) throw new Exception("Не найден первый лист Excel");

        ArrayList<String> shared = new ArrayList<>();
        byte[] sharedData = files.get("xl/sharedStrings.xml");

        if (sharedData != null) {
            readShared(sharedData, shared);
        }

        return parseSheet(sheet, shared);
    }

    private static void readShared(
            byte[] data, ArrayList<String> strings) throws Exception {

        XmlPullParser parser = Xml.newPullParser();
        parser.setInput(
            new java.io.ByteArrayInputStream(data), "UTF-8"
        );

        boolean inside = false;
        StringBuilder value = new StringBuilder();

        int event = parser.getEventType();

        while (event != XmlPullParser.END_DOCUMENT) {
            if (event == XmlPullParser.START_TAG) {
                if ("si".equals(parser.getName())) {
                    inside = true;
                    value.setLength(0);
                } else if (inside && "t".equals(parser.getName())) {
                    value.append(parser.nextText());
                }
            } else if (event == XmlPullParser.END_TAG
                    && "si".equals(parser.getName())) {
                strings.add(value.toString());
                inside = false;
            }
            event = parser.next();
        }
    }

    private static String parseSheet(
            byte[] data, ArrayList<String> shared) throws Exception {

        XmlPullParser parser = Xml.newPullParser();
        parser.setInput(
            new java.io.ByteArrayInputStream(data), "UTF-8"
        );

        StringBuilder result = new StringBuilder();
        HashMap<Integer, String> row = new HashMap<>();

        boolean inRow = false;
        boolean inCell = false;
        String ref = "";
        String type = "";
        String value = "";

        int event = parser.getEventType();

        while (event != XmlPullParser.END_DOCUMENT) {
            if (event == XmlPullParser.START_TAG) {
                String tag = parser.getName();

                if ("row".equals(tag)) {
                    inRow = true;
                    row.clear();
                } else if (inRow && "c".equals(tag)) {
                    inCell = true;
                    ref = parser.getAttributeValue(null, "r");
                    type = parser.getAttributeValue(null, "t");
                    if (type == null) type = "";
                    value = "";
                } else if (inCell &&
                        ("v".equals(tag) || "t".equals(tag))) {
                    value += parser.nextText();
                }
            } else if (event == XmlPullParser.END_TAG) {
                String tag = parser.getName();

                if ("c".equals(tag) && inCell) {
                    if ("s".equals(type)) {
                        try {
                            int index = Integer.parseInt(value);
                            value = shared.get(index);
                        } catch (Exception ignored) {}
                    }

                    row.put(column(ref), value);
                    inCell = false;
                } else if ("row".equals(tag) && inRow) {
                    String[] cells = new String[5];

                    for (int i = 0; i < 5; i++) {
                        cells[i] = row.get(i) == null ? "" : row.get(i);
                    }

                    addExcelRow(result, cells);
                    inRow = false;
                }
            }

            event = parser.next();
        }

        if (result.length() == 0) {
            throw new Exception("В Excel не найдены уроки");
        }

        return result.toString();
    }

    private static void addExcelRow(
            StringBuilder result, String[] cells) {

        String d = day(cells[0]);
        String number = cells[1].trim();
        String subject = cells[2].trim();

        if (d.isEmpty() || !number.matches("\\d+")
                || subject.isEmpty()) return;

        int n;

        try {
            n = Integer.parseInt(number);
        } catch (Exception e) {
            return;
        }

        if (n < 1 || n > 7) return;

        String start = cells[3].trim();
        String end = cells[4].trim();

        if (start.isEmpty() || end.isEmpty()) {
            String[] time = TIMES[n - 1].split("\\|");
            start = time[0];
            end = time[1];
        }

        result.append(d).append("|")
            .append(n).append("|")
            .append(subject).append("|")
            .append(start).append("|")
            .append(end).append("\n");
    }

    private static String day(String value) {
        String s = value.trim().toLowerCase();

        if (s.startsWith("пон")) return "Понедельник";
        if (s.startsWith("вто")) return "Вторник";
        if (s.startsWith("сре")) return "Среда";
        if (s.startsWith("чет")) return "Четверг";
        if (s.startsWith("пят")) return "Пятница";

        return "";
    }

    private static int column(String ref) {
        if (ref == null) return -1;

        int result = 0;

        for (int i = 0; i < ref.length(); i++) {
            char c = ref.charAt(i);

            if (c >= 'A' && c <= 'Z') {
                result = result * 26 + c - 'A' + 1;
            } else if (c >= 'a' && c <= 'z') {
                result = result * 26 + c - 'a' + 1;
            } else {
                break;
            }
        }

        return result - 1;
    }

    private static String getName(Activity activity, Uri uri) {
        String name = "schedule.html";

        try (Cursor cursor = activity.getContentResolver()
                .query(uri, null, null, null, null)) {

            if (cursor != null && cursor.moveToFirst()) {
                int index = cursor.getColumnIndex(
                    OpenableColumns.DISPLAY_NAME
                );

                if (index >= 0) name = cursor.getString(index);
            }
        } catch (Exception ignored) {}

        return name;
    }
}
