
package com.schooltime.app;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.database.Cursor;
import android.provider.OpenableColumns;
import android.content.SharedPreferences;

import java.io.InputStream;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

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

        if (!name.endsWith(".html") && !name.endsWith(".htm")) {
            throw new Exception(
                "Пока подключён только HTML-импорт. XLSX добавим следующим шагом."
            );
        }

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
                result.append(cell.text().replace("|", "/"))
                      .append(" | ");
            }

            result.append("\n");
        }

        if (result.length() == 0) {
            throw new Exception("В HTML не найдена таблица");
        }

        return result.toString();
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
