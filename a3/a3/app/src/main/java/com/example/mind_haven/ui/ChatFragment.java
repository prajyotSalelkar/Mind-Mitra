package com.example.mind_haven.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.mind_haven.databinding.FragmentChatBinding;
import com.example.mind_haven.vm.ChatViewModel;
import com.google.android.material.button.MaterialButton;

public class ChatFragment extends Fragment {
    private FragmentChatBinding binding;
    private ChatViewModel vm;
    private ChatAdapter adapter;

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentChatBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        // ViewModel
        vm = new ViewModelProvider(this).get(ChatViewModel.class);

        // Adapter + RecyclerView
        adapter = new ChatAdapter(vm.messages, () ->
                binding.chatList.post(() -> binding.chatList.scrollToPosition(vm.messages.size() - 1))
        );
        LinearLayoutManager lm = new LinearLayoutManager(requireContext());
        lm.setStackFromEnd(true);
        binding.chatList.setLayoutManager(lm);
        binding.chatList.setAdapter(adapter);

        // Listen for async message additions from ViewModel
        vm.setOnMessageAddedListener(() -> {
            binding.chatList.post(() -> {
                adapter.notifyDataSetChanged();
                if (vm.messages.size() > 0) binding.chatList.scrollToPosition(vm.messages.size() - 1);
            });
        });

        // Mood buttons wiring
        setupMoodButtons();

        // Send button and IME send
        binding.sendBtn.setOnClickListener(v -> submit());
        binding.input.setOnEditorActionListener((tv, actionId, e) -> {
            if (actionId == EditorInfo.IME_ACTION_SEND) { submit(); return true; }
            return false;
        });

        // Quick prompts / chips
        String[] prompts = new String[]{
                "I'm feeling anxious",
                "I think I had a panic attack",
                "I can't sleep",
                "Guide me through grounding"
        };
        for (String text : prompts) {
            MaterialButton chip = new MaterialButton(requireContext(), null, com.google.android.material.R.attr.materialButtonOutlinedStyle);
            chip.setText(text);
            int pad = (int) (16 * getResources().getDisplayMetrics().density);
            chip.setPadding(pad, pad/2, pad, pad/2);
            chip.setOnClickListener(v -> { binding.input.setText(text); submit(); });
            binding.quickBar.addView(chip);
        }

        // Initial refresh to show any preloaded messages
        refresh();
    }

    private void setupMoodButtons() {
        View.OnClickListener moodClick = v -> {
            String mood = "";
            // Using mood descriptions instead of emojis
            if (v.getId() == binding.moodCry.getId()) mood = "very sad (1/5)";
            else if (v.getId() == binding.moodSad.getId()) mood = "sad (2/5)";
            else if (v.getId() == binding.moodNeutral.getId()) mood = "neutral (3/5)";
            else if (v.getId() == binding.moodHappy.getId()) mood = "happy (4/5)";
            else if (v.getId() == binding.moodGrin.getId()) mood = "very happy (5/5)";

            // Tell ViewModel about selected mood
            vm.setMood(mood);
        };

        binding.moodCry.setOnClickListener(moodClick);
        binding.moodSad.setOnClickListener(moodClick);
        binding.moodNeutral.setOnClickListener(moodClick);
        binding.moodHappy.setOnClickListener(moodClick);
        binding.moodGrin.setOnClickListener(moodClick);
    }

    private void submit() {
        String t = binding.input.getText() == null ? "" : binding.input.getText().toString().trim();
        if (t.isEmpty()) return;
        vm.sendUser(t);
        binding.input.setText("");
        // immediate UI update for user message and typing placeholder
        refresh();
    }

    private void refresh() {
        adapter.notifyDataSetChanged();
        binding.chatList.post(() -> {
            if (vm.messages.size() > 0) binding.chatList.scrollToPosition(vm.messages.size() - 1);
        });
    }

    @Override public void onDestroyView() {
        super.onDestroyView();
        if (vm != null) vm.setOnMessageAddedListener(null);
        binding = null;
    }
}