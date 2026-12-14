package com.vaymettime.app;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.View;
import android.widget.*;

public class SettingsActivity extends Activity {
    private int dp(int value) {
        return (int)(value * getResources().getDisplayMetrics().density);
    }

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        build();
    }

    private void build() {
        ScrollView scroll=new ScrollView(this);
        LinearLayout root=new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20),dp(20),dp(20),dp(28));
        root.setBackgroundColor(ThemeManager.background(this));
        scroll.addView(root);
        setContentView(scroll);

        TextView title=new TextView(this);
        title.setText("Настройки");
        title.setTextSize(28);
        title.setTypeface(null,Typeface.BOLD);
        title.setTextColor(ThemeManager.text(this));
        root.addView(title);

        TextView subtitle=new TextView(this);
        subtitle.setText("Управление приложением и обратная связь");
        subtitle.setTextSize(14);
        subtitle.setTextColor(ThemeManager.secondaryText(this));
        subtitle.setPadding(0,dp(4),0,dp(20));
        root.addView(subtitle);

        addSection(root,"ВНЕШНИЙ ВИД");
        addItem(root,"Персонализация","Темы, цвета, размеры и оформление",AppearanceActivity.class);
        addSection(root,"ПОДДЕРЖКА");
        addItem(root,"Сообщить об ошибке","Отправить описание проблемы разработчику",BugReportActivity.class);
        addSection(root,"О ПРИЛОЖЕНИИ");
        TextView version=new TextView(this);
        version.setText("VaymetTime "+BuildConfig.VERSION_NAME+" · Android "+android.os.Build.VERSION.RELEASE);
        version.setTextSize(13);
        version.setTextColor(ThemeManager.secondaryText(this));
        version.setPadding(0,dp(8),0,dp(8));
        root.addView(version);
    }

    private void addSection(LinearLayout root,String value) {
        TextView label=new TextView(this);
        label.setText(value);
        label.setTextSize(12);
        label.setTypeface(null,Typeface.BOLD);
        label.setTextColor(ThemeManager.accent(this));
        label.setPadding(0,dp(18),0,dp(8));
        root.addView(label);
    }

    private void addItem(LinearLayout root,String title,String description,Class<?> target) {
        LinearLayout item=new LinearLayout(this);
        item.setOrientation(LinearLayout.VERTICAL);
        item.setPadding(dp(16),dp(14),dp(16),dp(14));
        item.setBackgroundTintList(null);
        android.graphics.drawable.GradientDrawable bg=new android.graphics.drawable.GradientDrawable();
        bg.setColor(ThemeManager.surface(this));
        bg.setCornerRadius(dp(ThemeManager.cornerRadius(this)));
        item.setBackground(bg);
        item.setFocusable(true);
        item.setClickable(true);

        TextView heading=new TextView(this);
        heading.setText(title);
        heading.setTextSize(17);
        heading.setTypeface(null,Typeface.BOLD);
        heading.setTextColor(ThemeManager.text(this));
        item.addView(heading);

        TextView detail=new TextView(this);
        detail.setText(description);
        detail.setTextSize(13);
        detail.setTextColor(ThemeManager.secondaryText(this));
        detail.setPadding(0,dp(4),0,0);
        item.addView(detail);

        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);
        lp.bottomMargin=dp(10);
        root.addView(item,lp);
        item.setOnClickListener(v->startActivity(new Intent(this,target)));
    }
}
