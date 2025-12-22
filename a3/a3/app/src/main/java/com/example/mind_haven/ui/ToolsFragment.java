package com.example.mind_haven.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;
import com.example.mind_haven.R;
import com.example.mind_haven.databinding.FragmentToolsBinding;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

public class ToolsFragment extends Fragment {
    private FragmentToolsBinding binding;

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentToolsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        binding.openBreath.setOnClickListener(v ->
            NavHostFragment.findNavController(this).navigate(R.id.breathFragment)
        );
        binding.groundingBtn.setOnClickListener(v ->
            new MaterialAlertDialogBuilder(requireContext())
                .setTitle("5-4-3-2-1 Grounding")
                .setMessage("• 5 things you can SEE\n• 4 things you can FEEL\n• 3 things you can HEAR\n• 2 things you can SMELL\n• 1 thing you can TASTE\n\nTake it slow. You’ve got this.")
                .setPositiveButton("Got it", null)
                .show()
        );
    }

    @Override public void onDestroyView() { super.onDestroyView(); binding = null; }
}
