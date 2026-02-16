package com.example.touchbro;

import android.content.ContentResolver;
import android.content.ContentUris;
import android.content.ContentValues;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class AddAlarmActivity extends AppCompatActivity {

    EditText etLabel, etTime;
    CheckBox cbEnabled;
    Button btnSubmit;
    int editAlarmId = -1; // -1 means adding, otherwise editing

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_alarm);

        etLabel = findViewById(R.id.etAlarmLabel);
        etTime = findViewById(R.id.etAlarmTime);
        cbEnabled = findViewById(R.id.cbAlarmEnabled);
        btnSubmit = findViewById(R.id.btnSubmitAlarm);

        cbEnabled.setChecked(true); // default enabled

        // Check if we are editing an existing alarm
        editAlarmId = getIntent().getIntExtra("alarmId", -1);
        if (editAlarmId != -1) {
            setTitle("Edit Alarm");
            btnSubmit.setText("Update Alarm");
            loadAlarmData(editAlarmId);
        } else {
            setTitle("Add Alarm");
        }

        btnSubmit.setOnClickListener(v -> {
            String label = etLabel.getText().toString().trim();
            String time = etTime.getText().toString().trim();
            int enabled = cbEnabled.isChecked() ? 1 : 0;

            if (label.isEmpty() || time.isEmpty()) {
                Toast.makeText(this, "Fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            ContentResolver resolver = getContentResolver();
            ContentValues cv = new ContentValues();
            cv.put("label", label);
            cv.put("time", time);
            cv.put("enabled", enabled);

            if (editAlarmId != -1) {
                // Update existing alarm via ContentProvider
                Uri alarmUri = ContentUris.withAppendedId(AlarmProvider.CONTENT_URI, editAlarmId);
                int rows = resolver.update(alarmUri, cv, null, null);
                if (rows > 0) {
                    Toast.makeText(this, "Alarm updated", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(this, "Failed to update alarm", Toast.LENGTH_SHORT).show();
                }
            } else {
                // Insert new alarm via ContentProvider
                Uri result = resolver.insert(AlarmProvider.CONTENT_URI, cv);
                if (result != null) {
                    Toast.makeText(this, "Alarm added", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(this, "Failed to add alarm", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void loadAlarmData(int alarmId) {
        ContentResolver resolver = getContentResolver();
        Uri alarmUri = ContentUris.withAppendedId(AlarmProvider.CONTENT_URI, alarmId);
        Cursor cursor = resolver.query(alarmUri, null, null, null, null);

        if (cursor != null && cursor.moveToFirst()) {
            etLabel.setText(cursor.getString(cursor.getColumnIndexOrThrow("label")));
            etTime.setText(cursor.getString(cursor.getColumnIndexOrThrow("time")));
            cbEnabled.setChecked(cursor.getInt(cursor.getColumnIndexOrThrow("enabled")) == 1);
            cursor.close();
        }
    }
}
