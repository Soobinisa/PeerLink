package com.example.peerlink;

import android.net.Uri;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;

import com.google.android.material.button.MaterialButton;

import java.io.File;

public class ShareNotesActivity extends AppCompatActivity {

    private int groupId;
    private String groupTitle;
    private Uri currentPhotoUri;
    private File currentPhotoFile;
    private boolean hasPhoto = false;

    private ImageView ivNotePreview;
    private EditText etNoteTitle;

    private final ActivityResultLauncher<Uri> takePictureLauncher =
            registerForActivityResult(new ActivityResultContracts.TakePicture(), success -> {
                if (success && currentPhotoUri != null) {
                    hasPhoto = true;
                    ivNotePreview.setImageURI(currentPhotoUri);
                } else {
                    hasPhoto = false;
                    Toast.makeText(this, "Photo capture cancelled.", Toast.LENGTH_SHORT).show();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_share_notes);

        groupId = getIntent().getIntExtra(GroupWorkspaceActivity.EXTRA_GROUP_ID, -1);
        groupTitle = getIntent().getStringExtra(GroupWorkspaceActivity.EXTRA_GROUP_TITLE);

        TextView tvGroup = findViewById(R.id.tvShareNotesGroup);
        tvGroup.setText(groupTitle != null && !groupTitle.isEmpty() ? groupTitle : "Study Group");

        etNoteTitle = findViewById(R.id.etNoteTitle);
        ivNotePreview = findViewById(R.id.ivNotePreview);

        MaterialButton btnBack = findViewById(R.id.btnBackShareNotes);
        MaterialButton btnTakePhoto = findViewById(R.id.btnTakePhoto);
        MaterialButton btnUpload = findViewById(R.id.btnUploadMaterial);

        btnBack.setOnClickListener(v -> finish());
        btnTakePhoto.setOnClickListener(v -> launchCamera());
        btnUpload.setOnClickListener(v -> saveToSharedMaterials());
    }

    private void launchCamera() {
        try {
            File notesDir = new File(getFilesDir(), "notes");
            if (!notesDir.exists() && !notesDir.mkdirs()) {
                Toast.makeText(this, "Unable to create notes folder.", Toast.LENGTH_SHORT).show();
                return;
            }

            currentPhotoFile = new File(notesDir, "note_" + System.currentTimeMillis() + ".jpg");
            currentPhotoUri = FileProvider.getUriForFile(
                    this,
                    getPackageName() + ".fileprovider",
                    currentPhotoFile
            );
            takePictureLauncher.launch(currentPhotoUri);
        } catch (IllegalArgumentException e) {
            Toast.makeText(this, "Could not open camera.", Toast.LENGTH_SHORT).show();
        }
    }

    private void saveToSharedMaterials() {
        if (!hasPhoto || currentPhotoFile == null || !currentPhotoFile.exists()) {
            Toast.makeText(this, "Take a photo of your notes first.", Toast.LENGTH_SHORT).show();
            return;
        }

        String title = etNoteTitle.getText().toString().trim();
        if (title.isEmpty()) {
            title = "Shared Note";
        }

        // Hook this up to your SQLite table in DatabaseHelper (e.g., insertGroupMaterial):
        // databaseHelper.insertGroupMaterial(groupId, title, currentPhotoFile.getAbsolutePath(), "image");
        DatabaseHelper dbHelper = new DatabaseHelper(this);
        long insertedId = dbHelper.insertGroupMaterial(
                groupId,
                title,
                currentPhotoFile.getAbsolutePath(),
                "image"
        );

        if (insertedId == -1) {
            Toast.makeText(this, "Failed to save material.", Toast.LENGTH_SHORT).show();
            return;
        }

        Toast.makeText(this, "Uploaded \"" + title + "\" to Materials!", Toast.LENGTH_SHORT).show();
        finish();

        Toast.makeText(this, "Uploaded \"" + title + "\" to Materials!", Toast.LENGTH_SHORT).show();
        finish();
    }
}