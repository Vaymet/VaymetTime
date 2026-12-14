package com.vaymettime.app;

import android.app.*;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.widget.*;

public class AppearanceActivity extends Activity {

    LinearLayout root;

    int dp(int v) {
        return (int)(v * getResources().getDisplayMetrics().density);
    }

    @Override
    public void onCreate(Bundle b) {
        super.onCreate(b);
        build();
    }

    TextView text(String value, int size, int color) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        return t;
    }

    void build() {
        int bg = ThemeManager.background(this);
        int fg = ThemeManager.text(this);
        int surface = ThemeManager.surface(this);

        ScrollView scroll = new ScrollView(this);
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20),dp(20),dp(20),dp(30));
        root.setBackgroundColor(bg);
        scroll.addView(root);
        setContentView(scroll);

        TextView title = text("Персонализация",28,fg);
        title.setTypeface(null,Typeface.BOLD);
        root.addView(title);

        TextView subtitle = text(
            "Настрой внешний вид VaymetTime",
            14,ThemeManager.secondaryText(this)
        );
        root.addView(subtitle);

        section("ГОТОВЫЕ ТЕМЫ");

        String[] names = {
            "Original",
            "AMOLED",
            "Midnight",
            "Golden",
            "Light",
            "Своя тема"
        };

        String[] keys = {
            ThemeManager.ORIGINAL,
            ThemeManager.AMOLED,
            ThemeManager.MIDNIGHT,
            ThemeManager.GOLDEN,
            ThemeManager.LIGHT,
            ThemeManager.CUSTOM
        };

        String current = ThemeManager.preset(this);

        for (int i=0;i<names.length;i++) {
            final String key = keys[i];

            Button button = new Button(this);
            button.setText(names[i] +
                (current.equals(key) ? " ✓" : ""));
            button.setAllCaps(false);
            button.setTextColor(fg);
            button.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(surface)
            );

            root.addView(button);
            button.setOnClickListener(v -> {
                ThemeManager.savePreset(this,key);
                build();
                Toast.makeText(
                    this,"Тема применена",
                    Toast.LENGTH_SHORT
                ).show();
            });
        }

        section("ИНДИВИДУАЛЬНЫЕ НАСТРОЙКИ");

        addColorControl("Фон приложения","background");
        addColorControl("Карточки","surface");
        addColorControl("Основной текст расписания и заголовков","text");
        addColorControl("Вторичный текст и описания","secondary");
        addColorControl("Цвет подсказок","hint");
        addColorControl("Текст полей ввода","input_text");
        addColorControl("Подсказки полей ввода","input_hint");
        addColorControl("Акцентный цвет","accent");
        addColorControl("Пузырьки сообщений","user_bubble");
        addColorControl("Фон ответов AI","ai_bubble");

        section("РАЗМЕР И ФОРМА");

        addSeek("Размер текста",10,24,
            ThemeManager.textSize(this),"text_size");

        addSeek("Скругление элементов",0,40,
            ThemeManager.cornerRadius(this),"radius");

        Button reset = new Button(this);
        reset.setText("Сбросить оформление");
        reset.setAllCaps(false);
        root.addView(reset);

        reset.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                .setTitle("Сбросить оформление?")
                .setMessage("Все настройки темы вернутся к исходным.")
                .setNegativeButton("Отмена",null)
                .setPositiveButton("Сбросить",(d,w) -> {
                    ThemeManager.reset(this);
                    build();
                })
                .show();
        });
    }

    void section(String value) {
        TextView t = text(value,12,ThemeManager.accent(this));
        t.setTypeface(null,Typeface.BOLD);
        t.setPadding(0,dp(24),0,dp(8));
        root.addView(t);
    }

    void addColorControl(String title,String key) {
        Button b = new Button(this);
        b.setText(title);
        b.setAllCaps(false);
        root.addView(b);

        b.setOnClickListener(v -> {
            int initial;

            switch(key) {
                case "background": initial=ThemeManager.background(this); break;
                case "surface": initial=ThemeManager.surface(this); break;
                case "text": initial=ThemeManager.text(this); break;
                case "secondary": initial=ThemeManager.secondaryText(this); break;
                case "hint": initial=ThemeManager.hintText(this); break;
                case "input_text": initial=ThemeManager.inputText(this); break;
                case "input_hint": initial=ThemeManager.inputHint(this); break;
                case "accent": initial=ThemeManager.accent(this); break;
                case "user_bubble": initial=ThemeManager.userBubble(this); break;
                default: initial=ThemeManager.aiBubble(this);
            }

            int[] rgb = {
                Color.red(initial),
                Color.green(initial),
                Color.blue(initial)
            };

            LinearLayout box = new LinearLayout(this);
            box.setOrientation(LinearLayout.VERTICAL);
            box.setPadding(dp(20),dp(10),dp(20),dp(10));

            SeekBar r = new SeekBar(this);
            SeekBar g = new SeekBar(this);
            SeekBar bl = new SeekBar(this);

            r.setMax(255);
            g.setMax(255);
            bl.setMax(255);

            r.setProgress(rgb[0]);
            g.setProgress(rgb[1]);
            bl.setProgress(rgb[2]);

            TextView preview = text("Образец цвета",16,Color.WHITE);
            preview.setGravity(Gravity.CENTER);
            preview.setPadding(0,dp(20),0,dp(20));

            box.addView(preview);
            box.addView(text("Красный",12,ThemeManager.secondaryText(this)));
            box.addView(r);
            box.addView(text("Зелёный",12,ThemeManager.secondaryText(this)));
            box.addView(g);
            box.addView(text("Синий",12,ThemeManager.secondaryText(this)));
            box.addView(bl);

            Runnable update = () -> preview.setBackgroundColor(
                Color.rgb(r.getProgress(),g.getProgress(),bl.getProgress())
            );

            r.setOnSeekBarChangeListener(listener(update));
            g.setOnSeekBarChangeListener(listener(update));
            bl.setOnSeekBarChangeListener(listener(update));
            update.run();

            new AlertDialog.Builder(this)
                .setTitle(title)
                .setView(box)
                .setNegativeButton("Отмена",null)
                .setPositiveButton("Сохранить",(d,w) -> {
                    ThemeManager.save(this,key,
                        Color.rgb(r.getProgress(),g.getProgress(),bl.getProgress()));
                    build();
                })
                .show();
        });
    }

    SeekBar.OnSeekBarChangeListener listener(Runnable update) {
        return new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar s,int v,boolean u) {
                update.run();
            }
            public void onStartTrackingTouch(SeekBar s) {}
            public void onStopTrackingTouch(SeekBar s) {}
        };
    }

    void addSeek(String title,int min,int max,int value,String key) {
        TextView label = text(title+": "+value,14,
            ThemeManager.text(this));
        root.addView(label);

        SeekBar seek = new SeekBar(this);
        seek.setMax(max-min);
        seek.setProgress(Math.max(0,Math.min(max-min,value-min)));
        root.addView(seek);

        seek.setOnSeekBarChangeListener(
            new SeekBar.OnSeekBarChangeListener() {
                public void onProgressChanged(SeekBar s,int v,boolean user) {
                    label.setText(title+": "+(v+min));
                }
                public void onStartTrackingTouch(SeekBar s) {}
                public void onStopTrackingTouch(SeekBar s) {
                    ThemeManager.save(
                        AppearanceActivity.this,key,s.getProgress()+min
                    );
                }
            }
        );
    }
}
