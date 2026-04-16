package com.example.task41p;

import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;

public class MainActivity extends AppCompatActivity {

    private NavController navController;
    private Button btnEvents, btnAddEvent;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        NavHostFragment navHostFragment = (NavHostFragment) getSupportFragmentManager()
                .findFragmentById(R.id.nav_host_fragment);

        navController = navHostFragment.getNavController();

        btnEvents   = findViewById(R.id.btn_events);
        btnAddEvent = findViewById(R.id.btn_add_event);

        btnEvents.setOnClickListener(v -> {
            navController.navigate(R.id.eventListFragment);
            setActiveButton(btnEvents, btnAddEvent);
        });

        btnAddEvent.setOnClickListener(v -> {
            navController.navigate(R.id.addEventFragment);
            setActiveButton(btnAddEvent, btnEvents);
        });
    }

    // Highlights the active button and dims the inactive one
    private void setActiveButton(Button active, Button inactive) {
        active.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(0xFF1565C0));
        active.setTextColor(0xFFFFFFFF);

        inactive.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(0xFFFFFFFF));
        inactive.setTextColor(0xFF1565C0);
    }
}