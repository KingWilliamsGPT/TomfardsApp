package com.example.touchbro;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class AlarmDBHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "alarmsDB";
    private static final int DB_VERSION = 1;
    private static final String TABLE_NAME = "alarms";

    public AlarmDBHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String query = "CREATE TABLE " + TABLE_NAME + "(" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "label TEXT," +
                "time TEXT," +
                "enabled INTEGER DEFAULT 1)";
        db.execSQL(query);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
        onCreate(db);
    }

    // Insert new alarm
    public long insertAlarm(String label, String time, int enabled) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("label", label);
        cv.put("time", time);
        cv.put("enabled", enabled);
        return db.insert(TABLE_NAME, null, cv);
    }

    // Get all alarms
    public Cursor getAllAlarms() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_NAME, null);
    }

    // Search alarms
    public Cursor searchAlarms(String query) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_NAME + " WHERE label LIKE ? OR time LIKE ?",
                new String[]{"%" + query + "%", "%" + query + "%"});
    }

    // Get alarm by ID
    public Cursor getAlarmById(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_NAME + " WHERE id=?", new String[]{String.valueOf(id)});
    }
}
