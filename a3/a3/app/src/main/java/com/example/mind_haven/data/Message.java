package com.example.mind_haven.data;

public class Message {
    public final String text;
    public final Sender from;
    public final long timestamp;
    public final boolean isCrisisCard;

    public Message(String text, Sender from) {
        this(text, from, System.currentTimeMillis(), false);
    }
    public Message(String text, Sender from, boolean isCrisisCard) {
        this(text, from, System.currentTimeMillis(), isCrisisCard);
    }
    public Message(String text, Sender from, long timestamp, boolean isCrisisCard) {
        this.text = text;
        this.from = from;
        this.timestamp = timestamp;
        this.isCrisisCard = isCrisisCard;
    }
}
