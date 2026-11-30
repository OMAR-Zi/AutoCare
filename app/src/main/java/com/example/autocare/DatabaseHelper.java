package com.example.autocare;


import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "autocare.db";
    private static final int DATABASE_VERSION = 1;

    // Vehicles table
    public static final String TABLE_VEHICLES = "vehicles";

    // Maintenance table
    public static final String TABLE_MAINTENANCE = "maintenance";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        String createVehicles = "CREATE TABLE " + TABLE_VEHICLES + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "brand TEXT NOT NULL, " +
                "model TEXT NOT NULL, " +
                "year INTEGER, " +
                "mileage INTEGER, " +
                "fuel_type TEXT" +
                ")";

        String createMaintenance = "CREATE TABLE " + TABLE_MAINTENANCE + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "vehicle_id INTEGER NOT NULL, " +
                "type TEXT NOT NULL, " +
                "date TEXT NOT NULL, " +
                "mileage INTEGER, " +
                "cost REAL, " +
                "notes TEXT, " +
                "next_due_mileage INTEGER, " +
                "FOREIGN KEY(vehicle_id) REFERENCES vehicles(id) ON DELETE CASCADE" +
                ")";

        db.execSQL(createVehicles);
        db.execSQL(createMaintenance);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_MAINTENANCE);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_VEHICLES);
        onCreate(db);
    }

    // INSERT VEHICLE
    public long insertVehicle(String brand, String model,
                              int year, int mileage, String fuelType) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("brand", brand);
        values.put("model", model);
        values.put("year", year);
        values.put("mileage", mileage);
        values.put("fuel_type", fuelType);

        return db.insert(TABLE_VEHICLES, null, values);
    }

    // GET VEHICLE
    public Cursor getVehicle() {

        SQLiteDatabase db = this.getReadableDatabase();

        return db.query(
                TABLE_VEHICLES,
                null,
                null,
                null,
                null,
                null,
                "id ASC",
                "1"
        );
    }

    // INSERT MAINTENANCE
    public long insertMaintenance(int vehicleId, String type,
                                  String date, int mileage,
                                  double cost, String notes,
                                  int nextDueMileage) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("vehicle_id", vehicleId);
        values.put("type", type);
        values.put("date", date);
        values.put("mileage", mileage);
        values.put("cost", cost);
        values.put("notes", notes);
        values.put("next_due_mileage", nextDueMileage);

        return db.insert(TABLE_MAINTENANCE, null, values);
    }

    // GET ALL MAINTENANCE RECORDS
    public Cursor getAllMaintenance() {

        SQLiteDatabase db = this.getReadableDatabase();

        return db.query(
                TABLE_MAINTENANCE,
                null,
                null,
                null,
                null,
                null,
                "date DESC"
        );
    }

    // DELETE MAINTENANCE
    public int deleteMaintenance(int id) {

        SQLiteDatabase db = this.getWritableDatabase();

        return db.delete(
                TABLE_MAINTENANCE,
                "id = ?",
                new String[]{String.valueOf(id)}
        );
    }

    // UPDATE MAINTENANCE
    public int updateMaintenance(int id, String type,
                                 String date, int mileage,
                                 double cost, String notes,
                                 int nextDueMileage) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("type", type);
        values.put("date", date);
        values.put("mileage", mileage);
        values.put("cost", cost);
        values.put("notes", notes);
        values.put("next_due_mileage", nextDueMileage);

        return db.update(
                TABLE_MAINTENANCE,
                values,
                "id = ?",
                new String[]{String.valueOf(id)}
        );
    }
    public int updateVehicle(int id, String brand, String model,
                             int year, int mileage, String fuelType) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("brand", brand);
        values.put("model", model);
        values.put("year", year);
        values.put("mileage", mileage);
        values.put("fuel_type", fuelType);

        return db.update(
                TABLE_VEHICLES,
                values,
                "id = ?",
                new String[]{String.valueOf(id)}
        );
    }
}

