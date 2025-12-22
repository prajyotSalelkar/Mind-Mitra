package com.example.mind_haven.logic;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Random;

public class LocalResponder {
    private final Random rnd = new Random();

    private final List<String> greetings = Arrays.asList(
        "Hey, I’m here. What’s on your mind?",
        "I’m listening. Want to tell me a bit more?",
        "You’re not alone in this. How are you feeling right now?"
    );

    private final List<String> empathic = Arrays.asList(
        "That sounds really heavy. Thanks for trusting me with it.",
        "It makes sense you’d feel this way given what you described.",
        "Your feelings are valid. Let’s take this one step at a time."
    );

    private final String toolsNudge =
        "If you’d like, we can try a 60-second box breathing or the 5-4-3-2-1 grounding exercise.";

    private final List<String> crisisKeywords = Arrays.asList(
        "suicide","kill myself","end it","self harm","self-harm",
        "cut myself","want to die","i want to die","die by","not worth living"
    );

    public boolean isCrisis(String text) {
        String t = text.toLowerCase(Locale.ROOT);
        for (String k : crisisKeywords) if (t.contains(k)) return true;
        return false;
    }

    public String crisisMessage(String country) {
        String helpline = "In an emergency, call your local emergency number (e.g., 112/911).";
        if (country != null && country.equalsIgnoreCase("india")) {
            helpline = "Kiran Helpline: 1800-599-0019";
        }
        return "I’m really glad you told me. Your safety matters most.\n"
             + "If you’re in immediate danger, please call emergency services now.\n\n"
             + helpline + "\n"
             + "You can also talk to someone you trust. If you’d like, we can keep chatting and focus on getting you to the next safe minute.";
    }

    public String reply(String userText) {
        String t = userText == null ? "" : userText.trim();
        if (t.isEmpty()) return "I’m here whenever you’re ready.";
        String lower = t.toLowerCase(Locale.ROOT);

        if (startsWithAny(lower, "hi","hello","hey","yo")) return pick(greetings);
        if (lower.contains("anxious") || lower.contains("anxiety"))
            return "Anxiety can surge and fade like a wave. Try noticing your breath as it moves in and out. " + toolsNudge;
        if (lower.contains("panic"))
            return "Panic can feel scary but it’s temporary. Let’s try a box breathing cycle: inhale 4, hold 4, exhale 4, hold 4. Want me to guide you?";
        if (lower.contains("sleep"))
            return "For sleep: dim screens, keep the room cool, and try a slow 4-7-8 breath for 2 minutes. Would you like a 60-second breathing timer?";
        if (lower.contains("sad") || lower.contains("down") || lower.contains("depressed"))
            return "I’m sorry you’re feeling low. Naming one small thing that helped you today can gently shift mood. " + toolsNudge;
        if (lower.contains("ground") || lower.contains("overwhelm"))
            return "Let’s ground: 5 things you see, 4 feel, 3 hear, 2 smell, 1 taste. I can guide you step by step.";

        return pick(empathic) + " What’s the toughest part of this for you right now?";
    }

    private boolean startsWithAny(String s, String... prefixes) {
        for (String p : prefixes) if (s.startsWith(p)) return true;
        return false;
    }
    private String pick(List<String> list) { return list.get(rnd.nextInt(list.size())); }
}
