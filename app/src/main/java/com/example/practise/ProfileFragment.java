package com.example.practise;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import java.util.HashMap;

public class ProfileFragment extends Fragment {

    TextView tvProfileEmoji, tvWelcome, tvName, tvEmail;
    Button btnLogout;
    SessionManager session;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        // Initialize views
        tvProfileEmoji = view.findViewById(R.id.tvProfileEmoji);
        tvWelcome = view.findViewById(R.id.tvWelcome);
        tvName = view.findViewById(R.id.tvName);
        tvEmail = view.findViewById(R.id.tvEmail);
        btnLogout = view.findViewById(R.id.btnLogout); // logout button

        // Initialize session
        session = new SessionManager(requireContext());

        // Get user details
        if (session.isLoggedIn()) {
            HashMap<String, String> user = session.getUserDetails();
            String email = user.get(SessionManager.KEY_EMAIL);
            String name = user.get(SessionManager.KEY_NAME);

            tvName.setText(name != null ? name : "User");
            tvEmail.setText(email != null ? email : "email@example.com");

            // Optional: random profile emoji
            String[] emojis = {"😊", "😎", "🤩", "👻", "🦄"};
            int randomIndex = (int) (Math.random() * emojis.length);
            tvProfileEmoji.setText(emojis[randomIndex]);
        }

        // Logout button click
        btnLogout.setOnClickListener(v -> {
            session.logoutUser(); // this will clear session and redirect to login
        });

        return view;
    }
}
