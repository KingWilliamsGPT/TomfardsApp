package com.example.touchbro;

import android.content.ContentResolver;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.util.ArrayList;

public class Page9Activity extends AppCompatActivity {

    RecyclerView recyclerView;
    AlarmAdapter adapter;
    ArrayList<Alarm> alarmList;
    EditText searchBar;
    FloatingActionButton fab;
    TextView tvEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_page9);
        setTitle("SCREEN 9 - Alarms");

        recyclerView = findViewById(R.id.alarmRecycler);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        searchBar = findViewById(R.id.searchBar);
        fab = findViewById(R.id.fabAddAlarm);
        tvEmpty = findViewById(R.id.tvEmpty);

        alarmList = new ArrayList<>();
        loadAlarms("");

        adapter = new AlarmAdapter(this, alarmList);
        recyclerView.setAdapter(adapter);

        searchBar.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after){}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count){}
            @Override public void afterTextChanged(Editable s){
                loadAlarms(s.toString());
                adapter.notifyDataSetChanged();
            }
        });

        fab.setOnClickListener(v -> {
            Intent intent = new Intent(Page9Activity.this, AddAlarmActivity.class);
            startActivity(intent);
        });
    }

    private void loadAlarms(String query){
        alarmList.clear();
        ContentResolver resolver = getContentResolver();
        Uri uri = AlarmProvider.CONTENT_URI;
        String selection = null;
        String[] selectionArgs = null;

        if(!query.isEmpty()){
            selection = "label LIKE ? OR time LIKE ?";
            selectionArgs = new String[]{"%" + query + "%", "%" + query + "%"};
        }

        Cursor cursor = resolver.query(uri, null, selection, selectionArgs, null);

        if(cursor != null){
            while(cursor.moveToNext()){
                alarmList.add(new Alarm(
                        cursor.getInt(cursor.getColumnIndexOrThrow("id")),
                        cursor.getString(cursor.getColumnIndexOrThrow("label")),
                        cursor.getString(cursor.getColumnIndexOrThrow("time")),
                        cursor.getInt(cursor.getColumnIndexOrThrow("enabled"))
                ));
            }
            cursor.close();
        }

        // Show or hide "No alarms" message
        if(alarmList.isEmpty()){
            tvEmpty.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        } else {
            tvEmpty.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
        }
    }

    @Override
    protected void onResume(){
        super.onResume();
        loadAlarms(searchBar.getText().toString());
        adapter.notifyDataSetChanged();
    }
}
