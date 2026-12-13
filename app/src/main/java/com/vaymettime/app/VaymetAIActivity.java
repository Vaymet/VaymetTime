package com.vaymettime.app;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.util.*;

public class VaymetAIActivity extends Activity {

    LinearLayout messages;
    EditText input;

    int dp(int value) {
        return (int)(value * getResources().getDisplayMetrics().density);
    }

    @Override
    public void onCreate(Bundle saved) {
        super.onCreate(saved);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16), dp(16), dp(16), dp(16));
        root.setBackgroundColor(Color.rgb(243, 246, 250));

        TextView title = new TextView(this);
        title.setText("Vaymet AI");
        title.setTextSize(26);
        title.setTextColor(Color.rgb(24, 43, 66));
        title.setTypeface(null, 1);
        root.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("Локальный помощник по расписанию");
        subtitle.setTextSize(13);
        subtitle.setTextColor(Color.DKGRAY);
        root.addView(subtitle);

        ScrollView scroll = new ScrollView(this);
        messages = new LinearLayout(this);
        messages.setOrientation(LinearLayout.VERTICAL);
        messages.setPadding(0, dp(12), 0, dp(12));
        scroll.addView(messages);

        root.addView(scroll, new LinearLayout.LayoutParams(
            -1, 0, 1
        ));

        LinearLayout bottom = new LinearLayout(this);
        bottom.setOrientation(LinearLayout.HORIZONTAL);

        input = new EditText(this);
        input.setSingleLine(true);
        input.setTextSize(15);
        input.setHint("Спроси о расписании...");
        bottom.addView(input, new LinearLayout.LayoutParams(
            0, -2, 1
        ));

        Button send = new Button(this);
        send.setText("Отправить");
        bottom.addView(send);

        root.addView(bottom);
        setContentView(root);

        send.setOnClickListener(v -> ask());
        input.setOnEditorActionListener((v, action, event) -> {
            ask();
            return true;
        });

        addMessage("Привет! Я Vaymet AI. Пока я умею отвечать на вопросы о твоём расписании. Например: «Какие уроки сегодня?» или «Что у меня в 10:30?»", false);
    }

    void addMessage(String text, boolean user) {
        TextView bubble = new TextView(this);
        bubble.setText(text);
        bubble.setTextSize(15);
        bubble.setTextColor(Color.rgb(30, 40, 50));
        bubble.setPadding(dp(12), dp(10), dp(12), dp(10));
        bubble.setBackgroundColor(user
            ? Color.rgb(215, 235, 250)
            : Color.WHITE);

        LinearLayout.LayoutParams lp =
            new LinearLayout.LayoutParams(-1, -2);
        lp.setMargins(0, dp(5), 0, dp(5));
        messages.addView(bubble, lp);
    }

    void ask() {
        String question = input.getText().toString().trim();
        if (question.isEmpty()) return;

        input.setText("");
        addMessage(question, true);
        addMessage(answer(question), false);
    }

    String answer(String question) {
        String q = question.toLowerCase(Locale.ROOT);
        int day = findDay(q);

        if (day < 0) day = ScheduleStore.today();

        List<Lesson> lessons = ScheduleStore.getDay(this, day);

        if (lessons.isEmpty()) {
            return "На " + ScheduleStore.DAYS[day].toLowerCase(Locale.ROOT)
                + " расписание пока не добавлено.";
        }

        if (q.contains("свобод")) {
            return freeTime(lessons);
        }

        String time = findTime(q);
        if (time != null) {
            for (Lesson lesson : lessons) {
                if (lesson.start.compareTo(time) <= 0
                    && lesson.end.compareTo(time) > 0) {
                    return "В " + time + " у тебя «"
                        + lesson.subject + "».\n"
                        + lesson.start + "–" + lesson.end
                        + room(lesson);
                }
            }
            return "В " + time + " занятий по расписанию нет.";
        }

        StringBuilder result = new StringBuilder();
        result.append("Расписание на ")
            .append(ScheduleStore.DAYS[day])
            .append(":\n");

        for (Lesson lesson : lessons) {
            result.append("\n")
                .append(lesson.start).append("–")
                .append(lesson.end).append(" · ")
                .append(lesson.subject)
                .append(room(lesson));
        }

        return result.toString();
    }

    String room(Lesson lesson) {
        return lesson.room == null || lesson.room.trim().isEmpty()
            ? ""
            : "\nКабинет: " + lesson.room;
    }

    int findDay(String q) {
        if (q.contains("сегодня")) return ScheduleStore.today();
        if (q.contains("завтра")) return (ScheduleStore.today() + 1) % 7;

        for (int i = 0; i < ScheduleStore.DAYS.length; i++) {
            if (q.contains(ScheduleStore.DAYS[i].toLowerCase(Locale.ROOT))) {
                return i;
            }
        }

        String[] shortDays = {
            "пон", "вто", "сре", "чет", "пят", "суб", "вос"
        };

        for (int i = 0; i < shortDays.length; i++) {
            if (q.contains(shortDays[i])) return i;
        }

        return -1;
    }

    String findTime(String q) {
        java.util.regex.Matcher m =
            java.util.regex.Pattern
                .compile("(?<!\\d)([01]?\\d|2[0-3]):([0-5]\\d)(?!\\d)")
                .matcher(q);

        if (!m.find()) return null;

        return String.format(Locale.US, "%02d:%s",
            Integer.parseInt(m.group(1)), m.group(2));
    }

    String freeTime(List<Lesson> lessons) {
        if (lessons.size() < 2) {
            return "Для поиска промежутков нужны хотя бы два занятия.";
        }

        StringBuilder result = new StringBuilder(
            "Свободные промежутки между уроками:\n"
        );

        boolean found = false;

        for (int i = 1; i < lessons.size(); i++) {
            Lesson previous = lessons.get(i - 1);
            Lesson next = lessons.get(i);

            if (previous.end.compareTo(next.start) < 0) {
                result.append("\n")
                    .append(previous.end)
                    .append("–")
                    .append(next.start);

                found = true;
            }
        }

        if (!found) {
            return "Между занятиями свободных промежутков нет.";
        }

        return result.toString();
    }
}
