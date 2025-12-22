package com.example.mind_haven.ui;

import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;
import com.example.mind_haven.R;
import com.example.mind_haven.data.Message;
import com.example.mind_haven.data.Sender;
import java.util.List;

public class ChatAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    private static final int TYPE_USER = 1;
    private static final int TYPE_BOT = 2;

    private final List<Message> items;
    private final Runnable onScrollToBottom;

    public ChatAdapter(List<Message> items, Runnable onScrollToBottom) {
        this.items = items;
        this.onScrollToBottom = onScrollToBottom;
    }

    @Override public int getItemViewType(int position) {
        return items.get(position).from == Sender.USER ? TYPE_USER : TYPE_BOT;
    }

    @Override public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        LayoutInflater inf = LayoutInflater.from(parent.getContext());
        if (viewType == TYPE_USER) {
            View v = inf.inflate(R.layout.item_message_user, parent, false);
            return new UserVH(v);
        } else {
            View v = inf.inflate(R.layout.item_message_bot, parent, false);
            return new BotVH(v);
        }
    }

    @Override public void onBindViewHolder(RecyclerView.ViewHolder holder, int position) {
        Message m = items.get(position);
        if (holder instanceof UserVH) ((UserVH) holder).bind(m.text);
        else if (holder instanceof BotVH) ((BotVH) holder).bind(m);
        if (position == items.size() - 1 && onScrollToBottom != null) onScrollToBottom.run();
    }

    @Override public int getItemCount() { return items.size(); }

    static class UserVH extends RecyclerView.ViewHolder {
        private final TextView tv;
        UserVH(View v) { super(v); tv = v.findViewById(R.id.msg); }
        void bind(String text) { tv.setText(text); }
    }

    static class BotVH extends RecyclerView.ViewHolder {
        private final TextView tv;
        BotVH(View v) { super(v); tv = v.findViewById(R.id.msg); }
        void bind(Message m) {
            tv.setText(m.text);
            if (m.isCrisisCard) {
                tv.setOnClickListener(view -> {
                    Intent dial = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:18005990019"));
                    view.getContext().startActivity(dial);
                });
            } else {
                tv.setOnClickListener(null);
            }
        }
    }
}
