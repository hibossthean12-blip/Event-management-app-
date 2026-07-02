package com.example.eventplanner;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.List;

import androidx.fragment.app.Fragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.example.eventplanner.fragments.HomeFragment;
import com.example.eventplanner.fragments.ManageEventsFragment;
import com.example.eventplanner.fragments.ProfileFragment;

public class MainActivity extends AppCompatActivity {

    public List<Event> events; // Changed to List
    private DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        databaseHelper = new DatabaseHelper(this);
        refreshEvents();

        BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation);
        bottomNav.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_home) {
                loadFragment(new HomeFragment());
                return true;
            } else if (itemId == R.id.nav_create) {
                Intent intent = new Intent(MainActivity.this, AddEventActivity.class);
                startActivityForResult(intent, 1);
                return false; // Don't select the item
            } else if (itemId == R.id.nav_manage) {
                loadFragment(new ManageEventsFragment());
                return true;
            } else if (itemId == R.id.nav_profile) {
                loadFragment(new ProfileFragment());
                return true;
            }
            return false;
        });

        // Load initial fragment
        loadFragment(new HomeFragment());
    }

    public void refreshEvents() {
        events = databaseHelper.getAllEvents();
    }

    private void loadFragment(Fragment fragment) {
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 1 && resultCode == RESULT_OK) {
            // Refresh data from DB
            refreshEvents();

            // Refresh current fragment
            Fragment currentFragment = getSupportFragmentManager().findFragmentById(R.id.fragment_container);
            if (currentFragment instanceof HomeFragment) {
                loadFragment(new HomeFragment());
            } else if (currentFragment instanceof ManageEventsFragment) {
                loadFragment(new ManageEventsFragment());
            }
        }
    }

    // Inner Event class removed. Using com.example.eventplanner.Event
}