package com.example.touchbro;

import android.content.ContentProvider;
import android.content.ContentUris;
import android.content.ContentValues;
import android.content.UriMatcher;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.net.Uri;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

public class AlarmProvider extends ContentProvider {

    public static final String AUTHORITY = "com.example.touchbro.provider";
    public static final Uri CONTENT_URI = Uri.parse("content://" + AUTHORITY + "/alarms");

    private static final int ALARMS = 1;
    private static final int ALARM_ID = 2;

    private static final UriMatcher uriMatcher = new UriMatcher(UriMatcher.NO_MATCH);
    static {
        uriMatcher.addURI(AUTHORITY, "alarms", ALARMS);
        uriMatcher.addURI(AUTHORITY, "alarms/#", ALARM_ID);
    }

    private AlarmDBHelper dbHelper;

    @Override
    public boolean onCreate() {
        dbHelper = new AlarmDBHelper(getContext());
        return true;
    }

    @Nullable
    @Override
    public Cursor query(@NonNull Uri uri, @Nullable String[] projection, @Nullable String selection,
                        @Nullable String[] selectionArgs, @Nullable String sortOrder) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor;

        switch (uriMatcher.match(uri)) {
            case ALARMS:
                cursor = db.query("alarms", projection, selection, selectionArgs, null, null, sortOrder);
                break;
            case ALARM_ID:
                String id = uri.getLastPathSegment();
                cursor = db.query("alarms", projection, "id=?", new String[]{id}, null, null, sortOrder);
                break;
            default:
                throw new IllegalArgumentException("Unknown URI: " + uri);
        }

        if (getContext() != null) {
            cursor.setNotificationUri(getContext().getContentResolver(), uri);
        }
        return cursor;
    }

    @Nullable
    @Override
    public Uri insert(@NonNull Uri uri, @Nullable ContentValues values) {
        if (uriMatcher.match(uri) != ALARMS) {
            throw new IllegalArgumentException("Invalid URI for insert: " + uri);
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        long id = db.insert("alarms", null, values);

        if (id != -1 && getContext() != null) {
            getContext().getContentResolver().notifyChange(uri, null);
            return ContentUris.withAppendedId(CONTENT_URI, id);
        }
        return null;
    }

    @Override
    public int update(@NonNull Uri uri, @Nullable ContentValues values, @Nullable String selection,
                      @Nullable String[] selectionArgs) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        int rowsUpdated;

        switch (uriMatcher.match(uri)) {
            case ALARM_ID:
                String id = uri.getLastPathSegment();
                rowsUpdated = db.update("alarms", values, "id=?", new String[]{id});
                break;
            case ALARMS:
                rowsUpdated = db.update("alarms", values, selection, selectionArgs);
                break;
            default:
                throw new IllegalArgumentException("Unknown URI: " + uri);
        }

        if (rowsUpdated > 0 && getContext() != null) {
            getContext().getContentResolver().notifyChange(uri, null);
        }
        return rowsUpdated;
    }

    @Override
    public int delete(@NonNull Uri uri, @Nullable String selection, @Nullable String[] selectionArgs) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        int rowsDeleted;

        switch (uriMatcher.match(uri)) {
            case ALARM_ID:
                String id = uri.getLastPathSegment();
                rowsDeleted = db.delete("alarms", "id=?", new String[]{id});
                break;
            case ALARMS:
                rowsDeleted = db.delete("alarms", selection, selectionArgs);
                break;
            default:
                throw new IllegalArgumentException("Unknown URI: " + uri);
        }

        if (rowsDeleted > 0 && getContext() != null) {
            getContext().getContentResolver().notifyChange(uri, null);
        }
        return rowsDeleted;
    }

    @Nullable
    @Override
    public String getType(@NonNull Uri uri) {
        switch (uriMatcher.match(uri)) {
            case ALARMS:
                return "vnd.android.cursor.dir/vnd." + AUTHORITY + ".alarms";
            case ALARM_ID:
                return "vnd.android.cursor.item/vnd." + AUTHORITY + ".alarms";
            default:
                throw new IllegalArgumentException("Unknown URI: " + uri);
        }
    }
}
