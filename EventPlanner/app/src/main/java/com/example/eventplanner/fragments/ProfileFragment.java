package com.example.eventplanner.fragments;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.google.android.material.textfield.TextInputEditText;
import com.example.eventplanner.R;
import android.net.Uri;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import android.widget.ImageView;
import android.graphics.BitmapFactory;

public class ProfileFragment extends Fragment {

    private TextInputEditText etName, etEmail;
    private ImageView ivProfileImage;
    private SharedPreferences sharedPreferences;

    private ActivityResultLauncher<PickVisualMediaRequest> pickMedia = registerForActivityResult(
            new ActivityResultContracts.PickVisualMedia(), uri -> {
                if (uri != null) {
                    String path = saveImageToInternalStorage(uri);
                    if (path != null) {
                        SharedPreferences.Editor editor = sharedPreferences.edit();
                        editor.putString("profile_image_path", path);
                        editor.apply();
                        ivProfileImage.setImageBitmap(BitmapFactory.decodeFile(path));
                    }
                }
            });

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        etName = view.findViewById(R.id.etProfileName);
        etEmail = view.findViewById(R.id.etProfileEmail);
        ivProfileImage = view.findViewById(R.id.ivProfileImage);
        Button btnSave = view.findViewById(R.id.btnSaveProfile);

        sharedPreferences = getActivity().getSharedPreferences("UserProfile", Context.MODE_PRIVATE);

        // Load saved data
        String savedName = sharedPreferences.getString("name", "User Name");
        String savedEmail = sharedPreferences.getString("email", "user@example.com");

        etName.setText(savedName);
        etEmail.setText(savedEmail);

        String savedImagePath = sharedPreferences.getString("profile_image_path", null);
        if (savedImagePath != null) {
            File imgFile = new File(savedImagePath);
            if (imgFile.exists()) {
                ivProfileImage.setImageBitmap(BitmapFactory.decodeFile(savedImagePath));
            }
        }

        ivProfileImage.setOnClickListener(v -> {
            pickMedia.launch(new PickVisualMediaRequest.Builder()
                    .setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE)
                    .build());
        });

        // Add handler for explicit text button
        view.findViewById(R.id.tvChangePicture).setOnClickListener(v -> {
            pickMedia.launch(new PickVisualMediaRequest.Builder()
                    .setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE)
                    .build());
        });

        btnSave.setOnClickListener(v -> {
            String name = etName.getText().toString();
            String email = etEmail.getText().toString();

            if (name.isEmpty() || email.isEmpty()) {
                Toast.makeText(getContext(), "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.putString("name", name);
            editor.putString("email", email);
            editor.apply();

            Toast.makeText(getContext(), "Profile Saved", Toast.LENGTH_SHORT).show();
        });
    }

    private String saveImageToInternalStorage(Uri uri) {
        try {
            InputStream inputStream = getActivity().getContentResolver().openInputStream(uri);
            File file = new File(getActivity().getFilesDir(), "profile_image.jpg");
            FileOutputStream outputStream = new FileOutputStream(file);
            byte[] buffer = new byte[1024];
            int length;
            while ((length = inputStream.read(buffer)) > 0) {
                outputStream.write(buffer, 0, length);
            }
            outputStream.close();
            inputStream.close();
            return file.getAbsolutePath();
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }
}
