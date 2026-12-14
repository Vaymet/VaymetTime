
package com.vaymettime.app;

import android.app.*;
import android.os.Bundle;
import android.content.*;
import android.graphics.Color;
import android.net.Uri;
import android.view.*;
import android.widget.*;
import java.util.*;
import java.text.SimpleDateFormat;

public class MainActivity extends Activity {
    int selected=ScheduleStore.today();
    LinearLayout root, lessonBox;
    EditText wake, getReady, leave;
    TextView dayTitle;
    TextView appTitle;

    @Override
    protected void onResume() {
        super.onResume();
        WidgetUpdater.update(this);
        if(root!=null){
            root.setBackgroundColor(ThemeManager.background(this));
            if(appTitle!=null) appTitle.setTextColor(ThemeManager.text(this));
            refreshThemeColors(root);
        }
    }

    @Override public void onCreate(Bundle b){
        super.onCreate(b);
        WidgetUpdateScheduler.schedule(this);
        requestNotificationPermission();
        build();
    }

    void requestNotificationPermission(){
        if(android.os.Build.VERSION.SDK_INT>=33 && checkSelfPermission("android.permission.POST_NOTIFICATIONS")!=0)
            requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"},10);
    }

    TextView text(String s,int size,int color){
        TextView t=new TextView(this);
        t.setText(s);
        t.setTextSize(size);
        t.setTextColor(color);
        if (color == ThemeManager.secondaryText(this)) t.setTag("theme_secondary");
        else if (color == ThemeManager.text(this)) t.setTag("theme_primary");
        return t;
    }

    int dp(int x){
        return (int)(x*getResources().getDisplayMetrics().density);
    }

    void build(){
        ScrollView scroll=new ScrollView(this);
        root=new LinearLayout(this);
        root.setOrientation(1);
        root.setPadding(dp(18),dp(18),dp(18),dp(28));
        root.setBackgroundColor(ThemeManager.background(this));
        scroll.addView(root);
        setContentView(scroll);

        appTitle=text("VaymetTime",30,ThemeManager.text(this));
        TextView title=appTitle;
        title.setTypeface(null,1);
        root.addView(title);

        TextView sub=text("Твоё расписание. Твоё время.",14,ThemeManager.secondaryText(this));
        root.addView(sub);

        Button settingsButton=button("⚙ Настройки");
        root.addView(settingsButton);
        settingsButton.setOnClickListener(v ->
            startActivity(new Intent(MainActivity.this,SettingsActivity.class))
        );

        // Кнопка запуска Vaymet AI
        Button aiButton=button("✦ Открыть Vaymet AI");
        root.addView(aiButton);
        aiButton.setOnClickListener(v ->
            startActivity(new Intent(MainActivity.this,VaymetAIActivity.class))
        );

        section("РАСПИСАНИЕ НА НЕДЕЛЮ");

        Spinner days=new Spinner(this);
        ArrayAdapter<String> ad=new ArrayAdapter<String>(this,android.R.layout.simple_spinner_item,ScheduleStore.DAYS) {
            private TextView makeDayView(String value) {
                TextView item=new TextView(MainActivity.this);
                item.setText(value);
                item.setTextSize(16);
                item.setTextColor(ThemeManager.text(MainActivity.this));
                item.setTag("theme_primary");
                item.setPadding(dp(12),dp(10),dp(12),dp(10));
                return item;
            }
            @Override public View getView(int position,View convertView,android.view.ViewGroup parent) {
                TextView item=makeDayView(getItem(position));
                item.setTextColor(ThemeManager.text(MainActivity.this));
                return item;
            }
            @Override public View getDropDownView(int position,View convertView,android.view.ViewGroup parent) {
                TextView item=makeDayView(getItem(position));
                item.setBackgroundColor(ThemeManager.surface(MainActivity.this));
                item.setTextColor(ThemeManager.text(MainActivity.this));
                return item;
            }
        };
        ad.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        days.setAdapter(ad);
        days.setSelection(selected);
        root.addView(days);

        dayTitle=text("Уроки · "+ScheduleStore.DAYS[selected],18,ThemeManager.text(this));
        dayTitle.setPadding(0,dp(12),0,dp(6));
        root.addView(dayTitle);

        TextView hint=text("Один урок на строку: начало | конец | предмет | кабинет\nНапример: 08:30 | 09:15 | Математика | 204\nМожно оставить кабинет пустым.",13,ThemeManager.secondaryText(this));
        root.addView(hint);

        EditText editor=new EditText(this);
        editor.setMinLines(7);
        editor.setGravity(Gravity.TOP);
        editor.setTextSize(14);
        editor.setTextColor(ThemeManager.inputText(this));
        editor.setHintTextColor(ThemeManager.inputHint(this));
        editor.setTag("theme_input");
        editor.setHint("08:30 | 09:15 | Математика | 204");
        editor.setInputType(android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        root.addView(editor);

        Button save=button("Сохранить расписание дня");
        root.addView(save);

        days.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener(){
            public void onNothingSelected(android.widget.AdapterView<?>p){}
            public void onItemSelected(android.widget.AdapterView<?>p,View v,int pos,long id){
                selected=pos;
                dayTitle.setText("Уроки · "+ScheduleStore.DAYS[selected]);
                editor.setText(serialize(ScheduleStore.getDay(MainActivity.this,selected)));
            }
        });

        editor.setText(serialize(ScheduleStore.getDay(this,selected)));

        save.setOnClickListener(v->{
            List<Lesson> ls=parse(editor.getText().toString());
            if(ls==null){
                toast("Проверь формат времени ЧЧ:ММ и разделители |");
                return;
            }
            ScheduleStore.saveDay(this,selected,ls);
            editor.setText(serialize(ls));
            WidgetUpdater.update(this);
            ReminderScheduler.scheduleAll(this);
            toast("Расписание сохранено");
        });

        section("УТРЕННИЕ НАПОМИНАНИЯ");

        TextView rh=text("Укажи точное время каждого напоминания. Оставь поле пустым, если оно не нужно.",13,ThemeManager.secondaryText(this));
        root.addView(rh);

        wake=field("Пробуждение, например 06:45",ScheduleStore.reminder(this,"wake",""));
        getReady=field("Начать собираться, например 07:00",ScheduleStore.reminder(this,"ready",""));
        leave=field("Выйти из дома, например 07:35",ScheduleStore.reminder(this,"leave",""));

        Button rem=button("Сохранить и включить напоминания");
        root.addView(rem);

        rem.setOnClickListener(v->{
            if(!validOptional(wake.getText().toString())||!validOptional(getReady.getText().toString())||!validOptional(leave.getText().toString())){
                toast("Время вводится в формате ЧЧ:ММ");
                return;
            }
            String w=normalizeOptional(wake.getText().toString());
            String r=normalizeOptional(getReady.getText().toString());
            String l=normalizeOptional(leave.getText().toString());
            wake.setText(w);
            getReady.setText(r);
            leave.setText(l);
            ScheduleStore.saveReminder(this,"wake",w);
            ScheduleStore.saveReminder(this,"ready",r);
            ScheduleStore.saveReminder(this,"leave",l);
            ReminderScheduler.scheduleAll(this);
            toast("Напоминания сохранены");
        });

        section("ВНЕШНИЙ ВИД ВИДЖЕТА");

        TextView styleHint=text("Квадратный виджет с гибкой формой, стеклянными эффектами и собственным фоном.",13,ThemeManager.secondaryText(this));
        root.addView(styleHint);

        TextView preview=text("VaymetTime\nСледующий урок\n08:30 · Математика",16,Color.WHITE);
        preview.setGravity(Gravity.CENTER);
        preview.setTag("theme_fixed");
        preview.setPadding(dp(20),dp(26),dp(20),dp(26));

        android.graphics.drawable.GradientDrawable previewBg=new android.graphics.drawable.GradientDrawable();
        previewBg.setColor(WidgetStyle.overlayColor(this));
        previewBg.setCornerRadius(dp(WidgetStyle.radius(this)));
        preview.setBackground(previewBg);

        LinearLayout previewWrap=new LinearLayout(this);
        previewWrap.setGravity(Gravity.CENTER);
        previewWrap.setPadding(0,dp(8),0,dp(8));
        previewWrap.addView(preview,new LinearLayout.LayoutParams(dp(190),dp(190)));
        root.addView(previewWrap);

        TextView glassLabel=text("Эффект стекла",13,ThemeManager.secondaryText(this));
        root.addView(glassLabel);

        Spinner glass=new Spinner(this);
        String[] glassNames={"Жидкое стекло","Замороженное стекло"};
        glass.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_spinner_dropdown_item,glassNames));
        glass.setSelection(WidgetStyle.GLASS_FROSTED.equals(WidgetStyle.glass(this))?1:0);
        root.addView(glass);

        glass.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener(){
            public void onNothingSelected(android.widget.AdapterView<?>p){}
            public void onItemSelected(android.widget.AdapterView<?>p,View v,int pos,long id){
                WidgetStyle.saveGlass(MainActivity.this,pos==1?WidgetStyle.GLASS_FROSTED:WidgetStyle.GLASS_LIQUID);
                WidgetUpdater.update(MainActivity.this);
            }
        });

        TextView opacityLabel=text("Интенсивность стекла: "+WidgetStyle.opacity(this)+"%",13,ThemeManager.secondaryText(this));
        root.addView(opacityLabel);

        SeekBar opacity=new SeekBar(this);
        opacity.setMax(100);
        opacity.setProgress(WidgetStyle.opacity(this));
        root.addView(opacity);

        TextView radiusLabel=text("Скругление углов: "+WidgetStyle.radius(this)+" dp",13,ThemeManager.secondaryText(this));
        root.addView(radiusLabel);

        SeekBar radius=new SeekBar(this);
        radius.setMax(48);
        radius.setProgress(WidgetStyle.radius(this));
        root.addView(radius);

        TextView paddingLabel=text("Внутренние отступы: "+WidgetStyle.padding(this)+" dp",13,ThemeManager.secondaryText(this));
        root.addView(paddingLabel);

        SeekBar padding=new SeekBar(this);
        padding.setMax(28);
        padding.setProgress(WidgetStyle.padding(this));
        root.addView(padding);

        int[] colors={
            Color.rgb(32,45,64),
            Color.rgb(20,130,135),
            Color.rgb(72,92,150),
            Color.rgb(120,76,145),
            Color.rgb(190,105,95),
            Color.rgb(45,125,85),
            Color.rgb(35,35,40),
            Color.rgb(235,235,235)
        };

        LinearLayout palette=new LinearLayout(this);
        palette.setOrientation(LinearLayout.HORIZONTAL);

        for(int c:colors){
            Button sw=new Button(this);
            sw.setText(" ");
            sw.setBackgroundTintList(android.content.res.ColorStateList.valueOf(c));
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,dp(42),1);
            lp.setMargins(dp(2),dp(4),dp(2),dp(4));
            palette.addView(sw,lp);
            sw.setOnClickListener(v->{
                WidgetStyle.save(this,c,opacity.getProgress());
                WidgetUpdater.update(this);
                previewBg.setColor(WidgetStyle.overlayColor(this));
                preview.invalidate();
            });
        }

        root.addView(palette);

        Button custom=button("Выбрать свой цвет");
        root.addView(custom);
        custom.setOnClickListener(v->showColorDialog());

        opacity.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
            public void onProgressChanged(SeekBar b,int value,boolean user){
                opacityLabel.setText("Интенсивность стекла: "+value+"%");
                previewBg.setColor(android.graphics.Color.argb(value*255/100,Color.red(WidgetStyle.color(MainActivity.this)),Color.green(WidgetStyle.color(MainActivity.this)),Color.blue(WidgetStyle.color(MainActivity.this))));
            }
            public void onStartTrackingTouch(SeekBar b){}
            public void onStopTrackingTouch(SeekBar b){
                WidgetStyle.save(MainActivity.this,WidgetStyle.color(MainActivity.this),b.getProgress());
                WidgetUpdater.update(MainActivity.this);
            }
        });

        radius.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
            public void onProgressChanged(SeekBar b,int value,boolean user){
                radiusLabel.setText("Скругление углов: "+value+" dp");
                previewBg.setCornerRadius(dp(value));
            }
            public void onStartTrackingTouch(SeekBar b){}
            public void onStopTrackingTouch(SeekBar b){
                WidgetStyle.saveShape(MainActivity.this,b.getProgress(),padding.getProgress());
                WidgetUpdater.update(MainActivity.this);
            }
        });

        padding.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
            public void onProgressChanged(SeekBar b,int value,boolean user){
                paddingLabel.setText("Внутренние отступы: "+value+" dp");
            }
            public void onStartTrackingTouch(SeekBar b){}
            public void onStopTrackingTouch(SeekBar b){
                WidgetStyle.saveShape(MainActivity.this,radius.getProgress(),b.getProgress());
                WidgetUpdater.update(MainActivity.this);
            }
        });

        Button photo=button("Выбрать фото на фоне");
        root.addView(photo);
        photo.setOnClickListener(v->{
            Intent pick=new Intent(Intent.ACTION_OPEN_DOCUMENT);
            pick.addCategory(Intent.CATEGORY_OPENABLE);
            pick.setType("image/*");
            pick.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION|Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
            startActivityForResult(pick,41);
        });

        Button clearPhoto=button("Убрать фотографию");
        root.addView(clearPhoto);
        clearPhoto.setOnClickListener(v->{
            WidgetStyle.savePhoto(this,"");
            WidgetUpdater.update(this);
            toast("Фотография убрана");
        });

        TextView styleNote=text("Размер виджета при добавлении на главный экран — квадратный. На рабочем столе его можно изменить средствами лаунчера. Жидкое стекло добавляет блики, замороженное — матовый размытый фон.",12,ThemeManager.secondaryText(this));
        root.addView(styleNote);

        section("ПОЛЕЗНОЕ");
        TextView info=text("Виджеты добавляются через удержание пальца на главном экране → Виджеты → VaymetTime. Для надёжных уведомлений разреши уведомления и автозапуск приложения, а также отключи для него ограничения фоновой работы в настройках HyperOS.",13,ThemeManager.secondaryText(this));
        root.addView(info);
    }

    void showColorDialog(){
        int current=WidgetStyle.color(this);
        int[] rgb={Color.red(current),Color.green(current),Color.blue(current)};

        LinearLayout box=new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(20),dp(8),dp(20),dp(8));

        SeekBar r=new SeekBar(this),g=new SeekBar(this),b=new SeekBar(this);
        r.setMax(255);
        g.setMax(255);
        b.setMax(255);
        r.setProgress(rgb[0]);
        g.setProgress(rgb[1]);
        b.setProgress(rgb[2]);

        TextView sample=text("Образец цвета",16,Color.WHITE);
        sample.setGravity(Gravity.CENTER);
        sample.setPadding(0,dp(12),0,dp(12));

        box.addView(sample);
        box.addView(text("Красный",12,ThemeManager.secondaryText(this)));
        box.addView(r);
        box.addView(text("Зелёный",12,ThemeManager.secondaryText(this)));
        box.addView(g);
        box.addView(text("Синий",12,ThemeManager.secondaryText(this)));
        box.addView(b);

        android.widget.SeekBar.OnSeekBarChangeListener listener=new android.widget.SeekBar.OnSeekBarChangeListener(){
            public void onProgressChanged(SeekBar bar,int value,boolean from){
                sample.setBackgroundColor(Color.rgb(r.getProgress(),g.getProgress(),b.getProgress()));
            }
            public void onStartTrackingTouch(SeekBar bar){}
            public void onStopTrackingTouch(SeekBar bar){}
        };

        r.setOnSeekBarChangeListener(listener);
        g.setOnSeekBarChangeListener(listener);
        b.setOnSeekBarChangeListener(listener);
        sample.setBackgroundColor(current);

        new AlertDialog.Builder(this)
            .setTitle("Свой цвет виджета")
            .setView(box)
            .setNegativeButton("Отмена",null)
            .setPositiveButton("Применить",(d,w)->{
                int c=Color.rgb(r.getProgress(),g.getProgress(),b.getProgress());
                WidgetStyle.save(this,c,WidgetStyle.opacity(this));
                WidgetUpdater.update(this);
                toast("Цвет сохранён");
            }).show();
    }

    @Override protected void onActivityResult(int requestCode,int resultCode,Intent data){
        super.onActivityResult(requestCode,resultCode,data);
        if(requestCode==41&&resultCode==RESULT_OK&&data!=null&&data.getData()!=null){
            Uri uri=data.getData();
            try{
                getContentResolver().takePersistableUriPermission(uri,Intent.FLAG_GRANT_READ_URI_PERMISSION);
            }catch(Exception ignored){}
            WidgetStyle.savePhoto(this,uri.toString());
            WidgetUpdater.update(this);
            toast("Фото установлено на фон виджета");
        }
    }

    void section(String s){
        TextView t=text(s,12,Color.rgb(16,150,155));
        t.setTypeface(null,1);
        t.setPadding(0,dp(22),0,dp(8));
        root.addView(t);
    }

    EditText field(String hint,String val){
        EditText e=new EditText(this);
        e.setSingleLine(true);
        e.setText(val);
        e.setTextColor(ThemeManager.inputText(this));
        e.setHintTextColor(ThemeManager.inputHint(this));
        e.setTag("theme_input");
        e.setHint(hint);
        e.setInputType(android.text.InputType.TYPE_CLASS_DATETIME | android.text.InputType.TYPE_DATETIME_VARIATION_TIME);
        root.addView(e);
        return e;
    }

    Button button(String s){
        Button b=new Button(this);
        b.setText(s);
        b.setTextColor(ThemeManager.text(this));
        b.setTag("theme_primary");
        return b;
    }

    void refreshThemeColors(View view) {
        if (view == null) return;
        Object role = view.getTag();
        if (view instanceof EditText && "theme_input".equals(role)) {
            EditText input = (EditText) view;
            input.setTextColor(ThemeManager.inputText(this));
            input.setHintTextColor(ThemeManager.inputHint(this));
        } else if (view instanceof TextView && "theme_primary".equals(role)) {
            ((TextView) view).setTextColor(ThemeManager.text(this));
        } else if (view instanceof TextView && "theme_secondary".equals(role)) {
            ((TextView) view).setTextColor(ThemeManager.secondaryText(this));
        }
        if (view instanceof android.view.ViewGroup) {
            android.view.ViewGroup group = (android.view.ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                refreshThemeColors(group.getChildAt(i));
            }
        }
    }

    String serialize(List<Lesson> ls){
        StringBuilder b=new StringBuilder();
        for(Lesson l:ls){
            if(b.length()>0)b.append("\n");
            b.append(l.start).append(" | ").append(l.end).append(" | ").append(l.subject).append(" | ").append(l.room);
        }
        return b.toString();
    }

    List<Lesson> parse(String s){
        List<Lesson> out=new ArrayList<>();
        for(String line:s.split("\\n")){
            if(line.trim().isEmpty())continue;
            String[] a=line.split("\\|",-1);
            if(a.length<3||a.length>4)return null;
            String st=normalizeTime(a[0].trim());
            String en=normalizeTime(a[1].trim());
            String name=a[2].trim();
            String room=a.length==4?a[3].trim():"";
            if(st==null||en==null||name.isEmpty()||st.compareTo(en)>=0)return null;
            out.add(new Lesson(st,en,name,room));
        }
        Collections.sort(out,(x,y)->x.start.compareTo(y.start));
        return out;
    }

    boolean validOptional(String s){
        return s.trim().isEmpty()||normalizeTime(s.trim())!=null;
    }

    String normalizeOptional(String s){
        String t=s.trim();
        if(t.isEmpty())return "";
        String n=normalizeTime(t);
        return n==null?t:n;
    }

    String normalizeTime(String s){
        try{
            if(!s.matches("\\d{1,2}:\\d{1,2}"))return null;
            String[] p=s.split(":");
            int h=Integer.parseInt(p[0]),m=Integer.parseInt(p[1]);
            if(h>=24||m>=60)return null;
            return String.format(Locale.US,"%02d:%02d",h,m);
        }catch(Exception e){
            return null;
        }
    }

    boolean validTime(String s){
        return normalizeTime(s)!=null;
    }

    void toast(String s){
        Toast.makeText(this,s,Toast.LENGTH_LONG).show();
    }
}
