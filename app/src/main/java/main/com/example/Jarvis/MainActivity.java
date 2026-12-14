package com.example.jarvis;

import android.Manifest;
import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.speech.tts.TextToSpeech;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import android.graphics.Color;
import android.graphics.Typeface;
import java.util.*;

public class MainActivity extends Activity {
    private TextView status, answer, modeLabel;
    private TextToSpeech tts;
    private boolean online = false;
    private static final int REQ_SPEECH = 42;
    private static final int REQ_MIC = 43;

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_FULLSCREEN);
        getWindow().setStatusBarColor(Color.rgb(12, 12, 20));
        getWindow().setNavigationBarColor(Color.rgb(12, 12, 20));
        buildUi();
        tts = new TextToSpeech(this, result -> {
            if (result == TextToSpeech.SUCCESS) tts.setLanguage(new Locale("ru", "RU"));
        });
    }

    private void buildUi() {
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(24, 42, 24, 24);
        page.setGravity(Gravity.CENTER_HORIZONTAL);
        page.setBackgroundColor(Color.rgb(10, 12, 22));

        TextView title = new TextView(this);
        title.setText("J A R V I S");
        title.setTextSize(30);
        title.setTextColor(Color.rgb(255, 65, 75));
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setGravity(Gravity.CENTER);
        page.addView(title, matchWrap());

        TextView subtitle = new TextView(this);
        subtitle.setText("PERSONAL AI ASSISTANT");
        subtitle.setTextColor(Color.LTGRAY);
        subtitle.setTextSize(11);
        subtitle.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams sp = matchWrap(); sp.bottomMargin = 28;
        page.addView(subtitle, sp);

        modeLabel = new TextView(this);
        modeLabel.setText("РЕЖИМ: ОФЛАЙН-КОМАНДЫ");
        modeLabel.setTextColor(Color.rgb(100, 220, 180));
        modeLabel.setTextSize(15);
        modeLabel.setGravity(Gravity.CENTER);
        page.addView(modeLabel, matchWrap());

        Button mode = makeButton("Переключить онлайн / офлайн");
        mode.setOnClickListener(v -> {
            online = !online;
            modeLabel.setText(online ? "РЕЖИМ: ОНЛАЙН-ПОИСК" : "РЕЖИМ: ОФЛАЙН-КОМАНДЫ");
            modeLabel.setTextColor(online ? Color.rgb(90,170,255) : Color.rgb(100,220,180));
            reply(online ? "Включён режим онлайн-поиска." : "Включён офлайн-режим команд.");
        });
        page.addView(mode, buttonParams());

        Button mic = makeButton("🎙  Говорить с Jarvis");
        mic.setOnClickListener(v -> startVoice());
        page.addView(mic, buttonParams());

        Button games = makeButton("🎮  Игровые команды");
        games.setOnClickListener(v -> reply("Игровой раздел пока демонстрационный. Здесь будут профили и пользовательские команды."));
        page.addView(games, buttonParams());

        status = new TextView(this);
        status.setText("Готов к работе");
        status.setTextColor(Color.LTGRAY);
        status.setTextSize(14);
        status.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams stp = matchWrap(); stp.topMargin = 22;
        page.addView(status, stp);

        answer = new TextView(this);
        answer.setText("Скажите: «привет», «который час» или «помощь».");
        answer.setTextColor(Color.WHITE);
        answer.setTextSize(17);
        answer.setGravity(Gravity.CENTER);
        answer.setPadding(8, 24, 8, 8);
        page.addView(answer, matchWrap());

        TextView note = new TextView(this);
        note.setText("Прототип. Онлайн-режим пока открывает поиск, а офлайн-режим выполняет встроенные команды. Для полноценного ИИ потребуется подключить модель и сервер/API.");
        note.setTextColor(Color.GRAY);
        note.setTextSize(11);
        note.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams np = matchWrap(); np.topMargin = 30;
        page.addView(note, np);

        setContentView(page);
    }

    private LinearLayout.LayoutParams matchWrap() {
        return new LinearLayout.LayoutParams(-1, -2);
    }
    private LinearLayout.LayoutParams buttonParams() {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.topMargin = 14; return p;
    }
    private Button makeButton(String text) {
        Button b = new Button(this);
        b.setText(text);
        b.setTextColor(Color.WHITE);
        b.setTextSize(15);
        b.setAllCaps(false);
        b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.rgb(120, 25, 38)));
        return b;
    }

    private void startVoice() {
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            reply("На этом устройстве не найден сервис распознавания речи. Можно проверить голосовой ввод в настройках Android.");
            return;
        }
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, REQ_MIC);
            return;
        }
        Intent i = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ru-RU");
        i.putExtra(RecognizerIntent.EXTRA_PROMPT, "Скажите команду для Jarvis");
        try { startActivityForResult(i, REQ_SPEECH); }
        catch (Exception e) { reply("Не удалось запустить распознавание речи."); }
    }

    @Override protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQ_SPEECH && resultCode == RESULT_OK && data != null) {
            ArrayList<String> results = data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
            if (results != null && !results.isEmpty()) handle(results.get(0));
        }
    }

    @Override public void onRequestPermissionsResult(int r, String[] p, int[] g) {
        super.onRequestPermissionsResult(r, p, g);
        if (r == REQ_MIC && g.length > 0 && g[0] == PackageManager.PERMISSION_GRANTED) startVoice();
        else if (r == REQ_MIC) reply("Для голосового ввода нужно разрешение на микрофон.");
    }

    private void handle(String text) {
        String q = text.toLowerCase(new Locale("ru", "RU"));
        status.setText("Вы: " + text);
        if (q.contains("привет")) reply("Здравствуйте! Я Jarvis. Чем могу помочь?");
        else if (q.contains("помощ") || q.contains("команд")) reply("Пока доступны команды: привет, помощь, поиск и открыть интернет.");
        else if (q.contains("время")) reply("Текущее время: " + new java.text.SimpleDateFormat("HH:mm", Locale.getDefault()).format(new Date()));
        else if (q.contains("поиск") || q.contains("найди") || (online && q.length() > 2)) {
            if (online) {
                Intent web = new Intent(Intent.ACTION_WEB_SEARCH);
                web.putExtra("query", text);
                try { startActivity(web); reply("Открываю поиск по вашему запросу."); }
                catch (Exception e) { reply("Не удалось открыть приложение для поиска."); }
            } else reply("Поиск доступен в онлайн-режиме. Переключите режим кнопкой выше.");
        } else reply("Я услышал: " + text + ". Пока эта команда не настроена.");
    }

    private void reply(String s) {
        answer.setText(s);
        if (tts != null) tts.speak(s, TextToSpeech.QUEUE_FLUSH, null, "jarvis_reply");
    }

    @Override protected void onDestroy() {
        if (tts != null) { tts.stop(); tts.shutdown(); }
        super.onDestroy();
    }
}
