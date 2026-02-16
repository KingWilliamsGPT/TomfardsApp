package com.example.touchbro;

import android.content.ContentResolver;
import android.content.ContentUris;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class AlarmDetailActivity extends AppCompatActivity {

    TextView tvLabel, tvTime, tvEnabled;
    Button btnEdit;
    int alarmId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_alarm_detail);
        setTitle("Alarm Details");

        tvLabel = findViewById(R.id.tvDetailLabel);
        tvTime = findViewById(R.id.tvDetailTime);
        tvEnabled = findViewById(R.id.tvDetailEnabled);
        btnEdit = findViewById(R.id.btnEditAlarm);

        alarmId = getIntent().getIntExtra("alarmId", -1);
        loadAlarm();

        btnEdit.setOnClickListener(v -> {
            Intent intent = new Intent(AlarmDetailActivity.this, AddAlarmActivity.class);
            intent.putExtra("alarmId", alarmId);
            startActivity(intent);
        });
    }

    private void loadAlarm() {
        if (alarmId != -1) {
            ContentResolver resolver = getContentResolver();
            Uri alarmUri = ContentUris.withAppendedId(AlarmProvider.CONTENT_URI, alarmId);
            Cursor cursor = resolver.query(alarmUri, null, null, null, null);

            if (cursor != null && cursor.moveToFirst()) {
                tvLabel.setText("Label: " + cursor.getString(cursor.getColumnIndexOrThrow("label")));
                tvTime.setText("Time: " + cursor.getString(cursor.getColumnIndexOrThrow("time")));
                int enabled = cursor.getInt(cursor.getColumnIndexOrThrow("enabled"));
                tvEnabled.setText("Status: " + (enabled == 1 ? "Enabled" : "Disabled"));
                cursor.close();
            }
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadAlarm();
    }
}
