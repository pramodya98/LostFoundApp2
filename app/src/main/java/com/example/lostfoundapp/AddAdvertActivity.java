package com.example.lostfoundapp;

import android.app.DatePickerDialog;
import android.content.ContentValues;
import android.content.Intent;
import android.database.sqlite.SQLiteDatabase;
import android.net.Uri;
import android.os.Bundle;
import android.widget.*;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import java.util.Calendar;

public class AddAdvertActivity extends AppCompatActivity {

    EditText editName, editPhone, editDescription, editDate, editLocation;
    Spinner spinnerCategory;
    RadioGroup radioGroupType;
    Button btnSave, btnUpload;
    ImageView imagePreview;

    DatabaseHelper dbHelper;
    Uri selectedImageUri = null;

    ActivityResultLauncher<String> imagePickerLauncher =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) {
                    selectedImageUri = uri;
                    imagePreview.setImageURI(uri);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_advert);

        editName = findViewById(R.id.editName);
        editPhone = findViewById(R.id.editPhone);
        editDescription = findViewById(R.id.editDescription);
        editDate = findViewById(R.id.editDate);
        editLocation = findViewById(R.id.editLocation);
        spinnerCategory = findViewById(R.id.spinnerCategory);
        radioGroupType = findViewById(R.id.radioGroupType);
        btnSave = findViewById(R.id.btnSave);
        btnUpload = findViewById(R.id.btnUpload);
        imagePreview = findViewById(R.id.imagePreview);

        dbHelper = new DatabaseHelper(this);

        String[] categories = {
                "Electronics", "Pets", "Wallets", "Keys",
                "Bags", "Documents", "Other"
        };

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                categories
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(adapter);

        btnUpload.setOnClickListener(v -> {
            imagePickerLauncher.launch("image/*");
        });

        editDate.setFocusable(false);
        editDate.setOnClickListener(v -> {
            Calendar calendar = Calendar.getInstance();

            DatePickerDialog datePickerDialog = new DatePickerDialog(
                    AddAdvertActivity.this,
                    (view, year, month, day) -> {
                        String selectedDate = day + "/" + (month + 1) + "/" + year;
                        editDate.setText(selectedDate);
                    },
                    calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.MONTH),
                    calendar.get(Calendar.DAY_OF_MONTH)
            );

            datePickerDialog.show();
        });

        btnSave.setOnClickListener(v -> {

            String name = editName.getText().toString().trim();
            String phone = editPhone.getText().toString().trim();
            String description = editDescription.getText().toString().trim();
            String date = editDate.getText().toString().trim();
            String location = editLocation.getText().toString().trim();
            String category = spinnerCategory.getSelectedItem().toString();

            int selectedId = radioGroupType.getCheckedRadioButtonId();

            if (selectedId == -1) {
                Toast.makeText(this, "Please select Lost or Found", Toast.LENGTH_SHORT).show();
                return;
            }

            if (name.isEmpty() || phone.isEmpty() || description.isEmpty()
                    || date.isEmpty() || location.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            if (selectedImageUri == null) {
                Toast.makeText(this, "Please upload an image", Toast.LENGTH_SHORT).show();
                return;
            }

            RadioButton radioButton = findViewById(selectedId);
            String type = radioButton.getText().toString();

            SQLiteDatabase db = dbHelper.getWritableDatabase();

            ContentValues values = new ContentValues();
            values.put("type", type);
            values.put("name", name);
            values.put("phone", phone);
            values.put("description", description);
            values.put("date", date);
            values.put("location", location);
            values.put("category", category);
            values.put("image", selectedImageUri.toString());
            values.put("timestamp", String.valueOf(System.currentTimeMillis()));

            long result = db.insert("adverts", null, values);

            if (result != -1) {
                Toast.makeText(this, "Saved Successfully", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Error Saving", Toast.LENGTH_SHORT).show();
            }
        });
    }
}