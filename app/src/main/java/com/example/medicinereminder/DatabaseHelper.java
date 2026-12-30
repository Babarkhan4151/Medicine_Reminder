package com.example.medicinereminder;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * SQLite Database Helper for managing medicines and dose history.
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "medicine.db";
    private static final int DATABASE_VERSION = 2;

    // Table Names
    public static final String TABLE_MEDICINES = "medicines";
    public static final String TABLE_DOSE_HISTORY = "dose_history";

    // Medicines Table Columns
    public static final String KEY_MED_ID = "id";
    public static final String KEY_MED_NAME = "name";
    public static final String KEY_MED_TYPE = "type";
    public static final String KEY_MED_DOSAGE = "dosage";
    public static final String KEY_MED_TIME = "time";
    public static final String KEY_MED_START_DATE = "start_date";
    public static final String KEY_MED_END_DATE = "end_date";
    public static final String KEY_MED_INSTRUCTIONS = "instructions";
    public static final String KEY_MED_SYNCED = "synced";

    // Dose History Table Columns
    public static final String KEY_HIST_ID = "id";
    public static final String KEY_HIST_MED_ID = "medicine_id";
    public static final String KEY_HIST_MED_NAME = "medicine_name";
    public static final String KEY_HIST_SCHEDULED_TIME = "scheduled_time";
    public static final String KEY_HIST_STATUS = "status";
    public static final String KEY_HIST_ACTION_TIME = "action_time";

    private static DatabaseHelper instance;

    public static synchronized DatabaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new DatabaseHelper(context.getApplicationContext());
        }
        return instance;
    }

    private DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String CREATE_MEDICINES_TABLE = "CREATE TABLE " + TABLE_MEDICINES + "("
                + KEY_MED_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + KEY_MED_NAME + " TEXT,"
                + KEY_MED_TYPE + " TEXT,"
                + KEY_MED_DOSAGE + " TEXT,"
                + KEY_MED_TIME + " TEXT,"
                + KEY_MED_START_DATE + " TEXT,"
                + KEY_MED_END_DATE + " TEXT,"
                + KEY_MED_INSTRUCTIONS + " TEXT,"
                + KEY_MED_SYNCED + " INTEGER DEFAULT 0"
                + ")";

        String CREATE_DOSE_HISTORY_TABLE = "CREATE TABLE " + TABLE_DOSE_HISTORY + "("
                + KEY_HIST_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + KEY_HIST_MED_ID + " INTEGER,"
                + KEY_HIST_MED_NAME + " TEXT,"
                + KEY_HIST_SCHEDULED_TIME + " TEXT,"
                + KEY_HIST_STATUS + " TEXT,"
                + KEY_HIST_ACTION_TIME + " TEXT"
                + ")";

        db.execSQL(CREATE_MEDICINES_TABLE);
        db.execSQL(CREATE_DOSE_HISTORY_TABLE);

        seedSampleData(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            try {
                db.execSQL("ALTER TABLE " + TABLE_MEDICINES + " ADD COLUMN " + KEY_MED_SYNCED + " INTEGER DEFAULT 0;");
            } catch (Exception ignored) {
            }
        }
    }

    private void seedSampleData(SQLiteDatabase db) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        Calendar cal = Calendar.getInstance();

        cal.add(Calendar.DAY_OF_MONTH, -30);
        String startDate = sdf.format(cal.getTime());

        cal.add(Calendar.DAY_OF_MONTH, 60);
        String endDate = sdf.format(cal.getTime());

        insertSampleMedicine(db, "Panadol", "Tablet", "500mg", "08:00", startDate, endDate, "Take after meals with water");
        insertSampleMedicine(db, "Amoxicillin", "Capsule", "250mg", "14:00", startDate, endDate, "Complete full antibiotic course");
        insertSampleMedicine(db, "Cough Syrup", "Syrup", "10ml", "20:00", startDate, endDate, "Shake well before use");
        insertSampleMedicine(db, "Vitamin D", "Tablet", "1000 IU", "09:00", startDate, endDate, "Take daily with breakfast");
        insertSampleMedicine(db, "Eye Drops", "Drops", "2 drops", "21:00", startDate, endDate, "Instill into both eyes before sleep");
    }

    private void insertSampleMedicine(SQLiteDatabase db, String name, String type, String dosage, String time, String startDate, String endDate, String instructions) {
        ContentValues values = new ContentValues();
        values.put(KEY_MED_NAME, name);
        values.put(KEY_MED_TYPE, type);
        values.put(KEY_MED_DOSAGE, dosage);
        values.put(KEY_MED_TIME, time);
        values.put(KEY_MED_START_DATE, startDate);
        values.put(KEY_MED_END_DATE, endDate);
        values.put(KEY_MED_INSTRUCTIONS, instructions);
        values.put(KEY_MED_SYNCED, 0);
        db.insert(TABLE_MEDICINES, null, values);
    }

    public long addMedicine(Medicine medicine) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(KEY_MED_NAME, medicine.getName());
        values.put(KEY_MED_TYPE, medicine.getType());
        values.put(KEY_MED_DOSAGE, medicine.getDosage());
        values.put(KEY_MED_TIME, medicine.getTime());
        values.put(KEY_MED_START_DATE, medicine.getStartDate());
        values.put(KEY_MED_END_DATE, medicine.getEndDate());
        values.put(KEY_MED_INSTRUCTIONS, medicine.getInstructions());
        values.put(KEY_MED_SYNCED, 0);
        return db.insert(TABLE_MEDICINES, null, values);
    }

    public int updateMedicine(Medicine medicine) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(KEY_MED_NAME, medicine.getName());
        values.put(KEY_MED_TYPE, medicine.getType());
        values.put(KEY_MED_DOSAGE, medicine.getDosage());
        values.put(KEY_MED_TIME, medicine.getTime());
        values.put(KEY_MED_START_DATE, medicine.getStartDate());
        values.put(KEY_MED_END_DATE, medicine.getEndDate());
        values.put(KEY_MED_INSTRUCTIONS, medicine.getInstructions());
        values.put(KEY_MED_SYNCED, 0); // Mark unsynced on edit
        return db.update(TABLE_MEDICINES, values, KEY_MED_ID + " = ?", new String[]{String.valueOf(medicine.getId())});
    }

    public void markMedicineSynced(long id) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(KEY_MED_SYNCED, 1);
        db.update(TABLE_MEDICINES, values, KEY_MED_ID + " = ?", new String[]{String.valueOf(id)});
    }

    public int deleteMedicine(long id) {
        SQLiteDatabase db = getWritableDatabase();
        return db.delete(TABLE_MEDICINES, KEY_MED_ID + " = ?", new String[]{String.valueOf(id)});
    }

    public List<Medicine> getAllMedicines() {
        List<Medicine> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(TABLE_MEDICINES, null, null, null, null, null, KEY_MED_NAME + " ASC");
        if (cursor != null) {
            while (cursor.moveToNext()) {
                list.add(cursorToMedicine(cursor));
            }
            cursor.close();
        }
        return list;
    }

    public List<Medicine> getUnsyncedMedicines() {
        List<Medicine> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(TABLE_MEDICINES, null, KEY_MED_SYNCED + " = 0", null, null, null, null);
        if (cursor != null) {
            while (cursor.moveToNext()) {
                list.add(cursorToMedicine(cursor));
            }
            cursor.close();
        }
        return list;
    }

    public List<Medicine> getMedicinesForToday() {
        List<Medicine> list = new ArrayList<>();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        String today = sdf.format(new Date());

        SQLiteDatabase db = getReadableDatabase();
        String selection = KEY_MED_START_DATE + " <= ? AND " + KEY_MED_END_DATE + " >= ?";
        String[] selectionArgs = new String[]{today, today};

        Cursor cursor = db.query(TABLE_MEDICINES, null, selection, selectionArgs, null, null, KEY_MED_TIME + " ASC");
        if (cursor != null) {
            while (cursor.moveToNext()) {
                list.add(cursorToMedicine(cursor));
            }
            cursor.close();
        }
        return list;
    }

    public Medicine getMedicineById(long id) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(TABLE_MEDICINES, null, KEY_MED_ID + " = ?", new String[]{String.valueOf(id)}, null, null, null);
        Medicine medicine = null;
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                medicine = cursorToMedicine(cursor);
            }
            cursor.close();
        }
        return medicine;
    }

    public List<Medicine> searchMedicines(String query) {
        List<Medicine> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        String selection = KEY_MED_NAME + " LIKE ? OR " + KEY_MED_TYPE + " LIKE ? OR " + KEY_MED_INSTRUCTIONS + " LIKE ?";
        String wildQuery = "%" + query + "%";
        String[] selectionArgs = new String[]{wildQuery, wildQuery, wildQuery};

        Cursor cursor = db.query(TABLE_MEDICINES, null, selection, selectionArgs, null, null, KEY_MED_NAME + " ASC");
        if (cursor != null) {
            while (cursor.moveToNext()) {
                list.add(cursorToMedicine(cursor));
            }
            cursor.close();
        }
        return list;
    }

    public long addDoseRecord(DoseRecord record) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(KEY_HIST_MED_ID, record.getMedicineId());
        values.put(KEY_HIST_MED_NAME, record.getMedicineName());
        values.put(KEY_HIST_SCHEDULED_TIME, record.getScheduledTime());
        values.put(KEY_HIST_STATUS, record.getStatus());
        values.put(KEY_HIST_ACTION_TIME, record.getActionTime());
        return db.insert(TABLE_DOSE_HISTORY, null, values);
    }

    public List<DoseRecord> getAllDoseRecords() {
        List<DoseRecord> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query(TABLE_DOSE_HISTORY, null, null, null, null, null, KEY_HIST_ID + " DESC");
        if (cursor != null) {
            while (cursor.moveToNext()) {
                list.add(cursorToDoseRecord(cursor));
            }
            cursor.close();
        }
        return list;
    }

    public void clearHistory() {
        SQLiteDatabase db = getWritableDatabase();
        db.delete(TABLE_DOSE_HISTORY, null, null);
    }

    private Medicine cursorToMedicine(Cursor cursor) {
        long id = cursor.getLong(cursor.getColumnIndexOrThrow(KEY_MED_ID));
        String name = cursor.getString(cursor.getColumnIndexOrThrow(KEY_MED_NAME));
        String type = cursor.getString(cursor.getColumnIndexOrThrow(KEY_MED_TYPE));
        String dosage = cursor.getString(cursor.getColumnIndexOrThrow(KEY_MED_DOSAGE));
        String time = cursor.getString(cursor.getColumnIndexOrThrow(KEY_MED_TIME));
        String startDate = cursor.getString(cursor.getColumnIndexOrThrow(KEY_MED_START_DATE));
        String endDate = cursor.getString(cursor.getColumnIndexOrThrow(KEY_MED_END_DATE));
        String instructions = cursor.getString(cursor.getColumnIndexOrThrow(KEY_MED_INSTRUCTIONS));
        int synced = 0;
        int syncedIndex = cursor.getColumnIndex(KEY_MED_SYNCED);
        if (syncedIndex != -1) {
            synced = cursor.getInt(syncedIndex);
        }
        return new Medicine(id, name, type, dosage, time, startDate, endDate, instructions, synced);
    }

    private DoseRecord cursorToDoseRecord(Cursor cursor) {
        long id = cursor.getLong(cursor.getColumnIndexOrThrow(KEY_HIST_ID));
        long medId = cursor.getLong(cursor.getColumnIndexOrThrow(KEY_HIST_MED_ID));
        String medName = cursor.getString(cursor.getColumnIndexOrThrow(KEY_HIST_MED_NAME));
        String scheduledTime = cursor.getString(cursor.getColumnIndexOrThrow(KEY_HIST_SCHEDULED_TIME));
        String status = cursor.getString(cursor.getColumnIndexOrThrow(KEY_HIST_STATUS));
        String actionTime = cursor.getString(cursor.getColumnIndexOrThrow(KEY_HIST_ACTION_TIME));
        return new DoseRecord(id, medId, medName, scheduledTime, status, actionTime);
    }
}
