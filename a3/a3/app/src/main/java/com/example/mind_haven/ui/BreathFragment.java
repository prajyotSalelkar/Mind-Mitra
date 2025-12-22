package com.example.mind_haven.ui;

import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.example.mind_haven.databinding.FragmentBreathBinding;

public class BreathFragment extends Fragment {
    private FragmentBreathBinding binding;
    private CountDownTimer timer;
    private final String[] phases = new String[]{"Inhale","Hold","Exhale","Hold"};

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentBreathBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        binding.startBreath.setOnClickListener(v -> startCycle());
    }

    private void startCycle() { runCycle(0, 0); }

    private void runCycle(int index, int rounds) {
        String phase = phases[index % phases.length];
        binding.phase.setText(phase);
        startCount(4, () -> {
            int nextIndex = (index + 1) % phases.length;
            int nextRound = (nextIndex == 0) ? rounds + 1 : rounds;
            if (nextRound >= 4 && nextIndex == 0) {
                binding.phase.setText("Done");
                binding.count.setText("✓");
            } else {
                runCycle(nextIndex, nextRound);
            }
        });
    }

    private void startCount(int seconds, Runnable onEnd) {
        if (timer != null) timer.cancel();
        binding.count.setText(String.valueOf(seconds));
        timer = new CountDownTimer(seconds * 1000L, 1000L) {
            @Override public void onTick(long ms) { binding.count.setText(String.valueOf((int)(ms / 1000))); }
            @Override public void onFinish() { onEnd.run(); }
        }.start();
    }

    @Override public void onDestroyView() { if (timer != null) timer.cancel(); super.onDestroyView(); binding = null; }
}
