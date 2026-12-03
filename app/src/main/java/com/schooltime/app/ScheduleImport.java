
package com.schooltime.app;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.database.Cursor;
import android.provider.OpenableColumns;
import android.util.Xml;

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

public class ScheduleImport {

    public static final int REQUEST_CODE = 501;

    public static void open(Activity activity) {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.setType("*/*");
        intent.addCategory(Intent.CATEGORY_OPENABLE);

        intent.putExtra(Intent.EXTRA_MIME_TYPES, new String[]{
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
            "text/html",
            "application/xhtml+xml"
        });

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

        throw new Exception("Выбери файл HTML или XLSX");
    }

    private static String readHtml(Activity activity, Uri uri)
            throws Exception {

        InputStream input =
            activity.getContentResolver().openInputStream(uri);

        if (input == null) {
            throw new Exception("Не удалось открыть файл");
        }

        ByteArrayOutputStream output = new ByteArrayOutputStream();

        byte[] buffer = new byte[4096];
        int count;

        while ((count = input.read(buffer)) != -1) {
            output.write(buffer, 0, count);
        }

        input.close();

        String html = new String(
            output.toByteArray(),
            StandardCharsets.UTF_8
        );

        Document document = Jsoup.parse(html);
        Elements rows = document.select("tr");

        StringBuilder result = new StringBuilder();

        for (Element row : rows) {
            Elements cells = row.select("th, td");

            if (cells.isEmpty()) continue;

            for (Element cell : cells) {
                result.append(cell.text().replace("|", "/"));
                result.append(" | ");
            }

            result.append("\n");
        }

        if (result.length() == 0) {
            throw new Exception("В HTML не найдена таблица");
        }

        return result.toString();
    }

    private static String readXlsx(Activity activity, Uri uri)
            throws Exception {

        InputStream input =
            activity.getContentResolver().openInputStream(uri);

        if (input == null) {
            throw new Exception("Не удалось открыть Excel-файл");
        }

        Map<String, byte[]> files = new HashMap<>();

        ZipInputStream zip = new ZipInputStream(input);

        ZipEntry entry;

        while ((entry = zip.getNextEntry()) != null) {

            if (!entry.isDirectory()) {

                ByteArrayOutputStream output =
                    new ByteArrayOutputStream();

                byte[] buffer = new byte[4096];
                int count;

                while ((count = zip.read(buffer)) != -1) {
                    output.write(buffer, 0, count);
                }

                files.put(entry.getName(), output.toByteArray());
            }

            zip.closeEntry();
        }

        zip.close();

        byte[] sheet = files.get("xl/worksheets/sheet1.xml");

        if (sheet == null) {
            throw new Exception("В Excel не найден первый лист");
        }

        ArrayList<String> sharedStrings = new ArrayList<>();

        byte[] shared = files.get("xl/sharedStrings.xml");

        if (shared != null) {
            readSharedStrings(shared, sharedStrings);
        }

        return readSheet(sheet, sharedStrings);
    }

    private static void readSharedStrings(
            byte[] data,
            ArrayList<String> strings) throws Exception {

        XmlPullParser parser = Xml.newPullParser();

        parser.setInput(
            new java.io.ByteArrayInputStream(data),
            "UTF-8"
        );

        boolean insideString = false;
        StringBuilder value = new StringBuilder();

        int event = parser.getEventType();

        while (event != XmlPullParser.END_DOCUMENT) {

            if (event == XmlPullParser.START_TAG) {

                if ("si".equals(parser.getName())) {
                    insideString = true;
                    value.setLength(0);
                }

                else if (insideString && "t".equals(parser.getName())) {
                    value.append(parser.nextText());
                }
            }

            else if (event == XmlPullParser.END_TAG) {

                if ("si".equals(parser.getName())) {
                    strings.add(value.toString());
                    insideString = false;
                }
            }

            event = parser.next();
        }
    }

    private static String readSheet(
            byte[] data,
            ArrayList<String> sharedStrings) throws Exception {

        XmlPullParser parser = Xml.newPullParser();

        parser.setInput(
            new java.io.ByteArrayInputStream(data),
            "UTF-8"
        );

        StringBuilder result = new StringBuilder();

        boolean insideRow = false;
        boolean insideCell = false;

        String cellType = "";
        String cellRef = "";
        String cellValue = "";

        HashMap<Integer, String> row = new HashMap<>();

        int event = parser.getEventType();

        while (event != XmlPullParser.END_DOCUMENT) {

            if (event == XmlPullParser.START_TAG) {

                String tag = parser.getName();

                if ("row".equals(tag)) {
                    insideRow = true;
                    row.clear();
                }

                else if (insideRow && "c".equals(tag)) {

                    insideCell = true;

                    cellRef = parser.getAttributeValue(null, "r");
                    cellType = parser.getAttributeValue(null, "t");

                    if (cellType == null) cellType = "";

                    cellValue = "";
                }

                else if (insideCell &&
                        ("v".equals(tag) || "t".equals(tag))) {

                    cellValue += parser.nextText();
                }
            }

            else if (event == XmlPullParser.END_TAG) {

                String tag = parser.getName();

                if ("c".equals(tag) && insideCell) {

                    String value = cellValue;

                    if ("s".equals(cellType)) {
                        try {
                            int index = Integer.parseInt(cellValue);

                            if (index >= 0 &&
                                    index < sharedStrings.size()) {
                                value = sharedStrings.get(index);
                            }
                        } catch (Exception ignored) {
                        }
                    }

                    int column = columnNumber(cellRef);

                    if (column >= 0) {
                        row.put(column, value);
                    }

                    insideCell = false;
                }

                else if ("row".equals(tag) && insideRow) {

                    int maxColumn = -1;

                    for (Integer column : row.keySet()) {
                        if (column > maxColumn) {
                            maxColumn = column;
                        }
                    }

                    for (int i = 0; i <= maxColumn; i++) {

                        String value = row.get(i);

                        if (value != null) {
                            result.append(value.replace("|", "/"));
                        }

                        if (i < maxColumn) {
                            result.append(" | ");
                        }
                    }

                    result.append("\n");

                    insideRow = false;
                }
            }

            event = parser.next();
        }

        if (result.length() == 0) {
            throw new Exception("В Excel нет данных");
        }

        return result.toString();
    }

    private static int columnNumber(String reference) {

        if (reference == null) return -1;

        int result = 0;

        for (int i = 0; i < reference.length(); i++) {

            char c = reference.charAt(i);

            if (c >= 'A' && c <= 'Z') {
                result = result * 26 + (c - 'A' + 1);
            } else if (c >= 'a' && c <= 'z') {
                result = result * 26 + (c - 'a' + 1);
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

                if (index >= 0) {
                    name = cursor.getString(index);
                }
            }

        } catch (Exception ignored) {
        }

        return name;
    }
}
