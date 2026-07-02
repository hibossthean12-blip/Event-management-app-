package com.example.eventplanner;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class AddEventActivity extends AppCompatActivity {

    private ImageView ivEventImagePreview;
    private Uri selectedImageUri;
    private static final int PICK_IMAGE_REQUEST = 2;
    private int eventId = -1; // -1 means new event
    private String currentImageUri; // for edit mode

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_event);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        EditText etEventName = findViewById(R.id.etEventName);
        EditText etEventDate = findViewById(R.id.etEventDate);
        EditText etEventLocation = findViewById(R.id.etEventLocation);
        EditText etEventAbout = findViewById(R.id.etEventAbout);
        EditText etEventReminder = findViewById(R.id.etEventReminder);

        ivEventImagePreview = findViewById(R.id.ivEventImagePreview);
        Button btnSelectImage = findViewById(R.id.btnSelectImage);
        Button btnSaveEvent = findViewById(R.id.btnSaveEvent);

        // Check for edit mode
        Intent intent = getIntent();
        if (intent.hasExtra("id")) {
            eventId = intent.getIntExtra("id", -1);
            etEventName.setText(intent.getStringExtra("name"));
            etEventDate.setText(intent.getStringExtra("date"));
            etEventLocation.setText(intent.getStringExtra("location"));
            etEventAbout.setText(intent.getStringExtra("about"));
            etEventReminder.setText(intent.getStringExtra("reminder"));
            currentImageUri = intent.getStringExtra("imageUri");

            if (currentImageUri != null) {
                if (currentImageUri.matches("\\d+")) {
                    int imageResource = getResources().getIdentifier("_" + currentImageUri, "drawable",
                            getPackageName());
                    ivEventImagePreview.setImageResource(imageResource);
                } else {
                    ivEventImagePreview.setImageURI(Uri.parse(currentImageUri));
                }
            }
            setTitle("Update Event");
            btnSaveEvent.setText("Update Event");
        } else {
            setTitle("Create Event");
        }

        btnSelectImage.setOnClickListener(v -> {
            Intent imageIntent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            imageIntent.addCategory(Intent.CATEGORY_OPENABLE);
            imageIntent.setType("image/*");
            startActivityForResult(imageIntent, PICK_IMAGE_REQUEST);
        });

        btnSaveEvent.setOnClickListener(v -> {
            String name = etEventName.getText().toString();
            String date = etEventDate.getText().toString();
            String location = etEventLocation.getText().toString();
            String about = etEventAbout.getText().toString();
            String reminder = etEventReminder.getText().toString();

            if (name.isEmpty() || date.isEmpty() || location.isEmpty() || about.isEmpty() || reminder.isEmpty()) {
                Toast.makeText(this, "Fill all text fields", Toast.LENGTH_SHORT).show();
                return;
            }

            String finalImageUri = currentImageUri; // Default to existing
            if (selectedImageUri != null) {
                // New image selected, save it
                String savedPath = ImageUtils.saveImageToInternalStorage(this, selectedImageUri);
                if (savedPath != null) {
                    finalImageUri = "file://" + savedPath;
                } else {
                    finalImageUri = selectedImageUri.toString(); // Fallback
                }
            } else if (finalImageUri == null) {
                finalImageUri = "1"; // Default for new events if no image picked
            }

            DatabaseHelper dbHelper = new DatabaseHelper(this);
            Event event = new Event(name, date, location, about, reminder, finalImageUri);

            if (eventId != -1) {
                event.setId(eventId);
                dbHelper.updateEvent(event);
                Toast.makeText(this, "Event Updated", Toast.LENGTH_SHORT).show();
            } else {
                dbHelper.addEvent(event);
                Toast.makeText(this, "Event Created", Toast.LENGTH_SHORT).show();
            }

            setResult(RESULT_OK);
            finish();
        });
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null && data.getData() != null) {
            selectedImageUri = data.getData();
            ivEventImagePreview.setImageURI(selectedImageUri);
        }
    }
}