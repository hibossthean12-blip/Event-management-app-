package com.example.eventplanner;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "events.db";
    private static final int DATABASE_VERSION = 1;

    public static final String TABLE_EVENTS = "events";
    public static final String COLUMN_ID = "id";
    public static final String COLUMN_NAME = "name";
    public static final String COLUMN_DATE = "date";
    public static final String COLUMN_LOCATION = "location";
    public static final String COLUMN_ABOUT = "about";
    public static final String COLUMN_REMINDER = "reminder";
    public static final String COLUMN_IMAGE_URI = "image_uri";

    private static final String TABLE_CREATE = "CREATE TABLE " + TABLE_EVENTS + " (" +
            COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
            COLUMN_NAME + " TEXT, " +
            COLUMN_DATE + " TEXT, " +
            COLUMN_LOCATION + " TEXT, " +
            COLUMN_ABOUT + " TEXT, " +
            COLUMN_REMINDER + " TEXT, " +
            COLUMN_IMAGE_URI + " TEXT" +
            ")";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(TABLE_CREATE);
        // Add initial data
        addInitialEvents(db);
    }

    private void addInitialEvents(SQLiteDatabase db) {
        insertEvent(db, "Tech Conference", "March 15-17, 2024", "San Francisco Convention Center",
                "Join industry leaders for cutting-edge tech discussions and networking.",
                "Don't miss this chance to connect with innovators!", "1");
        insertEvent(db, "Summer Music Festival", "July 20-22, 2024", "Central Park, New York",
                "Three days of live music featuring top artists from around the world.",
                "Experience unforgettable performances!", "2");
        insertEvent(db, "Business Leadership Summit", "September 10, 2024", "Chicago Marriott Downtown",
                "Learn from successful CEOs and business strategists.", "Transform your leadership skills!", "3");
        insertEvent(db, "Modern Art Exhibition", "October 5-30, 2024", "Metropolitan Museum",
                "Explore contemporary artworks from renowned and emerging artists.", "A must-see cultural experience!",
                "4");
        insertEvent(db, "Championship Finals", "December 15, 2024", "Madison Square Garden",
                "Watch the season's most anticipated sporting event live.", "Witness history in the making!", "5");
    }

    private void insertEvent(SQLiteDatabase db, String name, String date, String location, String about,
            String reminder, String imageUri) {
        ContentValues values = new ContentValues();
        values.put(COLUMN_NAME, name);
        values.put(COLUMN_DATE, date);
        values.put(COLUMN_LOCATION, location);
        values.put(COLUMN_ABOUT, about);
        values.put(COLUMN_REMINDER, reminder);
        values.put(COLUMN_IMAGE_URI, imageUri);
        db.insert(TABLE_EVENTS, null, values);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_EVENTS);
        onCreate(db);
    }

    public long addEvent(Event event) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_NAME, event.getName());
        values.put(COLUMN_DATE, event.getDate());
        values.put(COLUMN_LOCATION, event.getLocation());
        values.put(COLUMN_ABOUT, event.getAbout());
        values.put(COLUMN_REMINDER, event.getReminder());
        values.put(COLUMN_IMAGE_URI, event.getImageUri());
        long id = db.insert(TABLE_EVENTS, null, values);
        db.close();
        return id;
    }

    public int updateEvent(Event event) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_NAME, event.getName());
        values.put(COLUMN_DATE, event.getDate());
        values.put(COLUMN_LOCATION, event.getLocation());
        values.put(COLUMN_ABOUT, event.getAbout());
        values.put(COLUMN_REMINDER, event.getReminder());
        values.put(COLUMN_IMAGE_URI, event.getImageUri());

        int rows = db.update(TABLE_EVENTS, values, COLUMN_ID + " = ?",
                new String[] { String.valueOf(event.getId()) });
        db.close();
        return rows;
    }

    public void deleteEvent(long id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_EVENTS, COLUMN_ID + " = ?", new String[] { String.valueOf(id) });
        db.close();
    }

    public List<Event> getAllEvents() {
        List<Event> eventList = new ArrayList<>();
        String selectQuery = "SELECT * FROM " + TABLE_EVENTS;

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);

        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID));
                String name = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAME));
                String date = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DATE));
                String location = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_LOCATION));
                String about = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ABOUT));
                String reminder = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_REMINDER));
                String imageUri = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_IMAGE_URI));

                Event event = new Event(name, date, location, about, reminder, imageUri);
                event.setId(id);
                eventList.add(event);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return eventList;
    }
}
