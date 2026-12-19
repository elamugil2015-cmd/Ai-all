package com.omnivoiceai.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends Activity {
    private LinearLayout messages;
    private EditText prompt;
    private Spinner provider;
    private SharedPreferences prefs;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        prefs = getSharedPreferences("ai_settings", MODE_PRIVATE);
        buildScreen();
        addMessage("OmniVoice AI", "Hello! Choose OpenAI or Gemini, add your API key in Settings, and ask a question.");
    }

    private void buildScreen() {
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(16, 16, 16, 12);
        page.setBackgroundColor(0xFFF5F7FB);

        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        TextView title = new TextView(this);
        title.setText("OmniVoice AI");
        title.setTextSize(23);
        title.setTypeface(null, Typeface.BOLD);
        title.setTextColor(0xFF172554);
        header.addView(title, new LinearLayout.LayoutParams(0, -2, 1));
        Button settings = new Button(this);
        settings.setText("Settings");
        settings.setOnClickListener(v -> showSettings());
        header.addView(settings);
        page.addView(header);

        provider = new Spinner(this);
        String[] providers = {"Gemini", "OpenAI"};
        provider.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, providers));
        page.addView(provider);

        ScrollView scroll = new ScrollView(this);
        messages = new LinearLayout(this);
        messages.setOrientation(LinearLayout.VERTICAL);
        messages.setPadding(2, 10, 2, 10);
        scroll.addView(messages);
        page.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));

        LinearLayout composer = new LinearLayout(this);
        composer.setGravity(Gravity.CENTER_VERTICAL);
        prompt = new EditText(this);
        prompt.setHint("Type your message...");
        prompt.setMinLines(1);
        prompt.setMaxLines(4);
        composer.addView(prompt, new LinearLayout.LayoutParams(0, -2, 1));
        Button send = new Button(this);
        send.setText("Send");
        send.setOnClickListener(v -> sendMessage());
        composer.addView(send);
        page.addView(composer);
        setContentView(page);
    }

    private void addMessage(String who, String text) {
        TextView bubble = new TextView(this);
        bubble.setText(who + "\n" + text);
        bubble.setTextSize(16);
        bubble.setTextColor(0xFF111827);
        bubble.setPadding(14, 12, 14, 12);
        bubble.setBackgroundColor(who.equals("You") ? 0xFFDCEAFE : 0xFFFFFFFF);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.setMargins(0, 5, 0, 8);
        messages.addView(bubble, lp);
    }

    private void sendMessage() {
        String question = prompt.getText().toString().trim();
        if (question.isEmpty()) return;
        String selected = provider.getSelectedItem().toString();
        String key = prefs.getString(selected + "_key", "");
        if (key.isEmpty()) {
            new AlertDialog.Builder(this).setMessage("Add your " + selected + " API key in Settings first.")
                .setPositiveButton("Open Settings", (d, w) -> showSettings())
                .setNegativeButton("Cancel", null).show();
            return;
        }
        prompt.setText("");
        addMessage("You", question);
        TextView waiting = new TextView(this);
        waiting.setText(selected + " is thinking...");
        waiting.setTextSize(15);
        messages.addView(waiting);
        executor.execute(() -> {
            String answer;
            try {
                answer = selected.equals("Gemini") ? askGemini(key, question) : askOpenAI(key, question);
            } catch (Exception e) {
                answer = "Request failed: " + e.getMessage();
            }
            final String result = answer;
            runOnUiThread(() -> {
                messages.removeView(waiting);
                addMessage(selected, result);
            });
        });
    }

    private String askGemini(String key, String question) throws Exception {
        URL url = new URL("https://generativelanguage.googleapis.com/v1beta/models/gemini-1.5-flash:generateContent?key=" + key);
        JSONObject part = new JSONObject().put("text", question);
        JSONObject body = new JSONObject().put("contents",
            new JSONArray().put(new JSONObject().put("parts", new JSONArray().put(part))));
        JSONObject response = post(url, body, null);
        return response.getJSONArray("candidates").getJSONObject(0)
            .getJSONObject("content").getJSONArray("parts").getJSONObject(0).optString("text", "No text returned.");
    }

    private String askOpenAI(String key, String question) throws Exception {
        URL url = new URL("https://api.openai.com/v1/chat/completions");
        JSONObject message = new JSONObject().put("role", "user").put("content", question);
        JSONObject body = new JSONObject().put("model", "gpt-4o-mini")
            .put("messages", new JSONArray().put(message));
        JSONObject response = post(url, body, key);
        return response.getJSONArray("choices").getJSONObject(0)
            .getJSONObject("message").optString("content", "No text returned.");
    }

    private JSONObject post(URL url, JSONObject body, String bearer) throws Exception {
        HttpURLConnection c = (HttpURLConnection) url.openConnection();
        c.setRequestMethod("POST");
        c.setConnectTimeout(20000);
        c.setReadTimeout(30000);
        c.setDoOutput(true);
        c.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
        if (bearer != null) c.setRequestProperty("Authorization", "Bearer " + bearer);
        try (OutputStream out = c.getOutputStream()) {
            out.write(body.toString().getBytes(StandardCharsets.UTF_8));
        }
        InputStream stream = c.getResponseCode() < 400 ? c.getInputStream() : c.getErrorStream();
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        byte[] data = new byte[4096];
        int n;
        while ((n = stream.read(data)) != -1) buffer.write(data, 0, n);
        String raw = buffer.toString("UTF-8");
        int code = c.getResponseCode();
        c.disconnect();
        if (code >= 400) throw new IOException("HTTP " + code + ": " + raw);
        return new JSONObject(raw);
    }

    private void showSettings() {
        LinearLayout box = new LinearLayout(this);
        box.setPadding(20, 8, 20, 0);
        box.setOrientation(LinearLayout.VERTICAL);
        EditText gemini = new EditText(this);
        gemini.setHint("Gemini API key");
        gemini.setSingleLine(true);
        gemini.setText(prefs.getString("Gemini_key", ""));
        box.addView(gemini);
        EditText openai = new EditText(this);
        openai.setHint("OpenAI API key");
        openai.setSingleLine(true);
        openai.setText(prefs.getString("OpenAI_key", ""));
        box.addView(openai);
        new AlertDialog.Builder(this).setTitle("API settings").setView(box)
            .setMessage("Keys are stored on this device. Do not share your keys or APK.")
            .setPositiveButton("Save", (d, w) -> prefs.edit()
                .putString("Gemini_key", gemini.getText().toString().trim())
                .putString("OpenAI_key", openai.getText().toString().trim()).apply())
            .setNegativeButton("Cancel", null).show();
    }

    @Override protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}
