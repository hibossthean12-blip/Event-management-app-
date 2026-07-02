package com.example.eventplanner;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class EventDetailActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_event_detail);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        ImageView detailImage = findViewById(R.id.detailImage);
        TextView detailName = findViewById(R.id.detailName);
        TextView detailDate = findViewById(R.id.detailDate);
        TextView detailLocation = findViewById(R.id.detailLocation);
        TextView detailAbout = findViewById(R.id.detailAbout);
        TextView detailReminder = findViewById(R.id.detailReminder);

        Intent intent = getIntent();
        String name = intent.getStringExtra("name");
        String date = intent.getStringExtra("date");
        String location = intent.getStringExtra("location");
        String about = intent.getStringExtra("about");
        String reminder = intent.getStringExtra("reminder");
        String imageUri = intent.getStringExtra("imageUri");

        if (imageUri != null) {
            if (imageUri.matches("\\d+")) {
                int imageResource = getResources().getIdentifier("_" + imageUri, "drawable", getPackageName());
                detailImage.setImageResource(imageResource);
            } else {
                detailImage.setImageURI(android.net.Uri.parse(imageUri));
            }
        }
        detailName.setText(name);
        detailDate.setText(date);
        detailLocation.setText(location);
        detailAbout.setText(about);
        detailReminder.setText(reminder);
    }

    @Override
    public boolean onOptionsItemSelected(android.view.MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}