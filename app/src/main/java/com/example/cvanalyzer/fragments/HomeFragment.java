package com.example.cvanalyzer.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.cvanalyzer.R;

public class HomeFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        Button btnStartUpload = view.findViewById(R.id.btnStartUpload);
        if (btnStartUpload != null) {
            btnStartUpload.setOnClickListener(v -> {
                // Navigate to Upload tab
                if (getActivity() instanceof com.example.cvanalyzer.activities.MainActivity) {
                    ((com.example.cvanalyzer.activities.MainActivity) getActivity())
                            .openUploadFragment();
                }
            });
        }
    }
}
