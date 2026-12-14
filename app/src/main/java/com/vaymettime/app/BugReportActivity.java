package com.vaymettime.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import org.json.JSONObject;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class BugReportActivity extends Activity {
    // Public Web App endpoint; the recipient address remains in private Script Properties.
    private static final String REPORT_ENDPOINT = "https://script.google.com/macros/s/AKfycbzWiu3XB0-wByWrtFW24ButWoOvceiHCI68ytnuhGQZ00dIWTaXq6IdFYzGeFXN6_ea/exec";
    private final ExecutorService executor=Executors.newSingleThreadExecutor();
    private EditText description;
    private Button send;
    private TextView deviceInfo;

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
        title.setText("Сообщить об ошибке");
        title.setTextSize(26);
        title.setTextColor(ThemeManager.text(this));
        title.setTypeface(null,1);
        root.addView(title);

        TextView intro=new TextView(this);
        intro.setText("Опиши, что произошло. Информация об устройстве и версии приложения добавится автоматически.");
        intro.setTextSize(14);
        intro.setTextColor(ThemeManager.secondaryText(this));
        intro.setPadding(0,dp(8),0,dp(16));
        root.addView(intro);

        TextView label=new TextView(this);
        label.setText("Описание проблемы");
        label.setTextSize(15);
        label.setTextColor(ThemeManager.text(this));
        root.addView(label);

        description=new EditText(this);
        description.setMinLines(6);
        description.setGravity(Gravity.TOP|Gravity.START);
        description.setTextSize(15);
        description.setHint("Например: после смены темы текст расписания становится нечитаемым...");
        description.setTextColor(ThemeManager.inputText(this));
        description.setHintTextColor(ThemeManager.inputHint(this));
        description.setBackgroundTintList(android.content.res.ColorStateList.valueOf(ThemeManager.accent(this)));
        root.addView(description,new LinearLayout.LayoutParams(-1,-2));

        deviceInfo=new TextView(this);
        deviceInfo.setText(deviceSummary());
        deviceInfo.setTextSize(12);
        deviceInfo.setTextColor(ThemeManager.secondaryText(this));
        deviceInfo.setPadding(0,dp(12),0,dp(16));
        root.addView(deviceInfo);

        send=new Button(this);
        send.setText("Отправить отчёт");
        send.setAllCaps(false);
        send.setTextColor(ThemeManager.text(this));
        root.addView(send);
        send.setOnClickListener(v->submit());
    }

    private String deviceSummary() {
        return "Будут приложены: "+Build.MANUFACTURER+" "+Build.MODEL
            +" · Android "+Build.VERSION.RELEASE
            +" · VaymetTime "+BuildConfig.VERSION_NAME;
    }

    private JSONObject createPayload(String message) throws Exception {
        JSONObject data=new JSONObject();
        data.put("message",message);
        data.put("manufacturer",Build.MANUFACTURER);
        data.put("model",Build.MODEL);
        data.put("androidVersion",Build.VERSION.RELEASE);
        data.put("sdkInt",Build.VERSION.SDK_INT);
        data.put("appVersion",BuildConfig.VERSION_NAME);
        data.put("appVersionCode",BuildConfig.VERSION_CODE);
        data.put("device",Build.MANUFACTURER+" "+Build.MODEL);
        return data;
    }

    private void submit() {
        String message=description.getText().toString().trim();
        if(message.length()<10) {
            description.setError("Опиши проблему подробнее (минимум 10 символов)");
            return;
        }
        if(message.length()>4000) {
            description.setError("Слишком длинный отчёт. Максимум 4000 символов.");
            return;
        }
        if(!REPORT_ENDPOINT.startsWith("https://script.google.com/macros/s/")) {
            new AlertDialog.Builder(this)
                .setTitle("Отправка ещё не настроена")
                .setMessage("Сначала нужно развернуть Google Apps Script и добавить его Web App URL в приложение. Форма уже готова.")
                .setPositiveButton("Понятно",null)
                .show();
            return;
        }

        send.setEnabled(false);
        send.setText("Отправка...");
        final String body;
        try {
            body=createPayload(message).toString();
        } catch(Exception e) {
            send.setEnabled(true);
            send.setText("Отправить отчёт");
            toast("Не удалось подготовить отчёт");
            return;
        }

        executor.execute(()->{
            String error=null;
            boolean ok=false;
            HttpURLConnection connection=null;
            try {
                URL url=new URL(REPORT_ENDPOINT);
                connection=(HttpURLConnection)url.openConnection();
                connection.setRequestMethod("POST");
                connection.setConnectTimeout(15000);
                connection.setReadTimeout(20000);
                connection.setDoOutput(true);
                connection.setInstanceFollowRedirects(false);
                connection.setRequestProperty("Content-Type","application/json; charset=utf-8");
                byte[] bytes=body.getBytes(StandardCharsets.UTF_8);
                connection.setFixedLengthStreamingMode(bytes.length);
                try(OutputStream out=connection.getOutputStream()) { out.write(bytes); }
                int status=connection.getResponseCode();
                if(status==301||status==302||status==303||status==307||status==308) {
                    String location=connection.getHeaderField("Location");
                    if(location==null||location.isEmpty()) throw new IOException("Redirect without Location header");
                    connection.disconnect();
                    connection=(HttpURLConnection)new URL(location).openConnection();
                    connection.setRequestMethod("GET");
                    connection.setConnectTimeout(15000);
                    connection.setReadTimeout(20000);
                    status=connection.getResponseCode();
                }
                InputStream stream=(status>=200&&status<400)?connection.getInputStream():connection.getErrorStream();
                String response="";
                if(stream!=null) {
                    ByteArrayOutputStream buffer=new ByteArrayOutputStream();
                    byte[] chunk=new byte[1024];
                    int count;
                    while((count=stream.read(chunk))!=-1) buffer.write(chunk,0,count);
                    response=new String(buffer.toByteArray(),StandardCharsets.UTF_8);
                    stream.close();
                }
                ok=status>=200&&status<300&&response.contains("\"ok\"");
                if(!ok) error="HTTP "+status+" "+response;
            } catch(Exception e) {
                error=e.getMessage();
            } finally {
                if(connection!=null) connection.disconnect();
            }
            final boolean result=ok;
            final String details=error;
            runOnUiThread(()->{
                send.setEnabled(true);
                send.setText("Отправить отчёт");
                if(result) {
                    description.setText("");
                    new AlertDialog.Builder(this)
                        .setTitle("Отчёт отправлен")
                        .setMessage("Спасибо! Отчёт об ошибке успешно отправлен.")
                        .setPositiveButton("Готово",(d,w)->finish())
                        .show();
                } else {
                    android.util.Log.e("VaymetTimeReport","Report failed: "+details);
                    String diagnostic = details == null || details.trim().isEmpty()
                        ? "Сервер не вернул подробностей. Проверь подключение и повтори попытку."
                        : details;
                    if (diagnostic.length() > 1800) diagnostic = diagnostic.substring(0, 1800);
                    new AlertDialog.Builder(BugReportActivity.this)
                        .setTitle("Не удалось отправить отчёт")
                        .setMessage("Причина ошибки:\n\n" + diagnostic)
                        .setPositiveButton("Понятно", null)
                        .show();
                }
            });
        });
    }

    private void toast(String message) {
        Toast.makeText(this,message,Toast.LENGTH_LONG).show();
    }

    @Override protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}
