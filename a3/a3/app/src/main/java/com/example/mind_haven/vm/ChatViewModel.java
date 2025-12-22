package com.example.mind_haven.vm;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import androidx.lifecycle.ViewModel;

import com.example.mind_haven.MyApp;
import com.example.mind_haven.R;
import com.example.mind_haven.data.Message;
import com.example.mind_haven.data.Sender;
import com.example.mind_haven.logic.LocalResponder;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

/**
 * ChatViewModel — uses LocalResponder for crisis detection and Gemini API for replies.
 * Adds mood-tracking: setMood(emoji) persists mood and injects supportive messages / activity suggestions.
 */
public class ChatViewModel extends ViewModel {
    private static final String TAG = "ChatViewModel";

    private final LocalResponder responder = new LocalResponder();
    public final List<Message> messages = new ArrayList<>();
    public String userCountry = "India";

    // Mood (persisted quickly)
    private String currentMoodEmoji = "😐"; // default neutral

    // Background executor + handler
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    // Listener interface for UI updates
    public interface OnMessageAddedListener { void onMessageAdded(); }
    private OnMessageAddedListener listener;
    public void setOnMessageAddedListener(OnMessageAddedListener l) { this.listener = l; }

    public ChatViewModel() {
        messages.add(new Message(
                "Hi, I'm MindMitra. I'm not a medical professional, but I can offer supportive conversation and simple tools. If you're in danger, please call local emergency services.",
                Sender.BOT
        ));
        // load persisted mood if available
        loadPersistedMood();
    }

    // --- Public API ---

    public void sendUser(String text) {
        if (text == null || text.trim().isEmpty()) return;

        messages.add(new Message(text, Sender.USER));
        notifyListenerOnMain();

        if (responder.isCrisis(text)) {
            messages.add(new Message(responder.crisisMessage(userCountry), Sender.BOT, true));
            notifyListenerOnMain();
            return;
        }

        final Message typingPlaceholder = new Message("...", Sender.BOT);
        messages.add(typingPlaceholder);
        final int placeholderIndex = messages.size() - 1;
        notifyListenerOnMain();

        executor.submit(() -> {
            String reply;
            try {
                reply = fetchAIReply(text);
                if (reply == null || reply.trim().isEmpty()) {
                    reply = "I couldn't understand that. Could you rephrase?";
                }
            } catch (Exception e) {
                Log.e(TAG, "Error fetching AI reply: " + e.getMessage(), e);
                reply = "Sorry, I'm having trouble connecting to the AI service. Please check your internet connection and try again.";
            }

            final String finalReply = reply;
            mainHandler.post(() -> {
                if (placeholderIndex >= 0 && placeholderIndex < messages.size()) {
                    messages.set(placeholderIndex, new Message(finalReply, Sender.BOT));
                } else {
                    messages.add(new Message(finalReply, Sender.BOT));
                }
                notifyListenerOnMain();
            });
        });
    }

    /**
     * Called when user taps an emoji mood button.
     * Persists mood, adds acknowledgement message and suggestions if mood is sad.
     */
    public void setMood(String emoji) {
        if (emoji == null || emoji.isEmpty()) return;
        currentMoodEmoji = emoji;
        persistMood(emoji);

        // Add a small acknowledgement message
        String ack = "Thanks for sharing " + emoji + ". I hear you.";
        messages.add(new Message(ack, Sender.BOT));
        notifyListenerOnMain();

        // If the mood is one of the "sad" emojis, suggest short activities
        if (emoji.equals("😭") || emoji.equals("🙁") || emoji.contains("sad")) {
            // Suggest a tiny 'mind-cleanup' activity and offer breathing shortcut
            String suggestion = "Would you like a small activity to clear your mind? Try one of these:\n\n"
                    + "• Tidy one small area for 3 minutes (desk, table)\n"
                    + "• Walk for 5 minutes around the house or outside\n"
                    + "• Make a warm drink and sit for 2 minutes\n"
                    + "• Write down one thing you can control right now\n\n"
                    + "If you want, I can guide a 60-second breathing exercise now.";
            messages.add(new Message(suggestion, Sender.BOT));
            notifyListenerOnMain();

            // Optionally, auto-insert a quick "Start breathing" prompt as a clickable message
            // We'll add a simple text that the adapter can make clickable (it will open the Tools->Breath)
            // For now add a hint message that the user can type or press quick chip to start:
            messages.add(new Message("Tap 'Start Breathing' in Tools or type 'start breathing' to begin.", Sender.BOT));
            notifyListenerOnMain();
        } else {
            // For other moods, a short supportive line
            String follow = emoji.equals("😐") || emoji.contains("neutral") ?
                    "Thanks — noted. If you'd like, tell me more." :
                    "That's good to hear — tell me more if you'd like.";
            messages.add(new Message(follow, Sender.BOT));
            notifyListenerOnMain();
        }
    }

    public String getCurrentMood() { return currentMoodEmoji; }

    // --- Persistence helpers ---
    private void persistMood(String emoji) {
        try {
            Context ctx = MyApp.getContext();
            ctx.getSharedPreferences("mindmitra_prefs", Context.MODE_PRIVATE)
                    .edit()
                    .putString("last_mood", emoji)
                    .apply();
        } catch (Exception e) {
            Log.w(TAG, "Failed to persist mood", e);
        }
    }

    private void loadPersistedMood() {
        try {
            Context ctx = MyApp.getContext();
            String m = ctx.getSharedPreferences("mindmitra_prefs", Context.MODE_PRIVATE)
                    .getString("last_mood", null);
            if (m != null) currentMoodEmoji = m;
        } catch (Exception e) {
            Log.w(TAG, "Failed to load persisted mood", e);
        }
    }

    // --- Notify helper ---
    private void notifyListenerOnMain() {
        if (listener == null) return;
        mainHandler.post(() -> {
            if (listener != null) listener.onMessageAdded();
        });
    }

    // --- Network / Gemini code ---
    private String fetchAIReply(String userMessage) throws Exception {
        Log.d(TAG, "Fetching AI reply for: " + userMessage);

        String apiKey = MyApp.getContext().getString(R.string.gemini_api_key);
        if (apiKey == null || apiKey.trim().isEmpty() || apiKey.equals("YOUR_API_KEY_HERE")) {
            throw new Exception("Gemini API key not set in resources (secrets.xml).");
        }

        OkHttpClient client = new OkHttpClient.Builder()
                .connectTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
                .readTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
                .writeTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
                .build();

        // Build JSON request
        JSONObject textPart = new JSONObject();
        textPart.put("text", userMessage);

        JSONArray partsArray = new JSONArray();
        partsArray.put(textPart);

        JSONObject contentObj = new JSONObject();
        contentObj.put("parts", partsArray);

        JSONArray contentsArray = new JSONArray();
        contentsArray.put(contentObj);

        JSONObject jsonBody = new JSONObject();
        jsonBody.put("contents", contentsArray);

        Log.d(TAG, "Request JSON: " + jsonBody.toString());

        RequestBody body = RequestBody.create(
                jsonBody.toString(),
                MediaType.get("application/json; charset=utf-8")
        );

        String url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.0-flash:generateContent?key=" + apiKey;

        Request request = new Request.Builder()
                .url(url)
                .post(body)
                .addHeader("Content-Type", "application/json")
                .build();

        try (Response response = client.newCall(request).execute()) {
            String responseBody = response.body() != null ? response.body().string() : "";
            Log.d(TAG, "Response code: " + response.code());
            Log.d(TAG, "Response body: " + responseBody);

            if (!response.isSuccessful()) {
                throw new Exception("API Error: HTTP " + response.code() + " - " + response.message() + "\n" + responseBody);
            }

            JSONObject respJson = new JSONObject(responseBody);

            // Parse response
            JSONArray candidates = respJson.optJSONArray("candidates");
            if (candidates != null && candidates.length() > 0) {
                JSONObject first = candidates.getJSONObject(0);
                JSONObject content = first.optJSONObject("content");
                if (content != null) {
                    JSONArray parts = content.optJSONArray("parts");
                    if (parts != null && parts.length() > 0) {
                        JSONObject p0 = parts.getJSONObject(0);
                        String text = p0.optString("text", null);
                        if (text != null && !text.trim().isEmpty()) {
                            Log.d(TAG, "Successfully parsed reply: " + text);
                            return text;
                        }
                    }
                }
            }

            // Fallback: check for error in response
            if (respJson.has("error")) {
                JSONObject error = respJson.getJSONObject("error");
                String errorMessage = error.optString("message", "Unknown error");
                throw new Exception("API Error: " + errorMessage);
            }

            // If we got here, response structure was unexpected
            Log.w(TAG, "Unexpected response structure: " + responseBody);
            return "I received an unexpected response from the AI service. Please try again.";
        }
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        executor.shutdownNow();
    }
}