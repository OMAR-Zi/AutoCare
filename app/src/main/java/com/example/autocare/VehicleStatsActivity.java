package com.example.autocare;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class VehicleStatsActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;

    private EditText etBrand;
    private EditText etModel;
    private EditText etYear;
    private EditText etFuelType;
    private EditText etVehicleMileage;

    private TextView tvTotalExpenses;
    private TextView tvMaintenanceCount;

    private int vehicleId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_vehicle_stats);

        dbHelper = new DatabaseHelper(this);

        etBrand = findViewById(R.id.etBrand);
        etModel = findViewById(R.id.etModel);
        etYear = findViewById(R.id.etYear);
        etFuelType = findViewById(R.id.etFuelType);
        etVehicleMileage = findViewById(R.id.etVehicleMileage);

        tvTotalExpenses = findViewById(R.id.tvTotalExpenses);
        tvMaintenanceCount = findViewById(R.id.tvMaintenanceCount);

        Button btnUpdateVehicle = findViewById(R.id.btnUpdateVehicle);

        loadVehicle();
        loadStatistics();

        btnUpdateVehicle.setOnClickListener(v -> updateVehicle());
    }

    private void loadVehicle() {

        Cursor cursor = dbHelper.getVehicle();

        if (cursor.moveToFirst()) {

            vehicleId = cursor.getInt(
                    cursor.getColumnIndexOrThrow("id")
            );

            etBrand.setText(cursor.getString(
                    cursor.getColumnIndexOrThrow("brand")
            ));

            etModel.setText(cursor.getString(
                    cursor.getColumnIndexOrThrow("model")
            ));

            etYear.setText(String.valueOf(cursor.getInt(
                    cursor.getColumnIndexOrThrow("year")
            )));

            etFuelType.setText(cursor.getString(
                    cursor.getColumnIndexOrThrow("fuel_type")
            ));

            etVehicleMileage.setText(String.valueOf(cursor.getInt(
                    cursor.getColumnIndexOrThrow("mileage")
            )));

        } else {
            Toast.makeText(this,
                    "No vehicle found.",
                    Toast.LENGTH_SHORT).show();
        }

        cursor.close();
    }

    private void updateVehicle() {

        String brand = etBrand.getText().toString().trim();
        String model = etModel.getText().toString().trim();
        String yearText = etYear.getText().toString().trim();
        String fuelType = etFuelType.getText().toString().trim();
        String mileageText = etVehicleMileage.getText().toString().trim();

        if (brand.isEmpty() || model.isEmpty()
                || yearText.isEmpty() || fuelType.isEmpty()
                || mileageText.isEmpty()) {

            Toast.makeText(this,
                    "Please complete all vehicle fields.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        int year;
        int mileage;

        try {
            year = Integer.parseInt(yearText);
            mileage = Integer.parseInt(mileageText);

            if (year <= 0 || mileage < 0) {
                Toast.makeText(this,
                        "Enter a valid year and mileage.",
                        Toast.LENGTH_SHORT).show();
                return;
            }

        } catch (NumberFormatException e) {
            Toast.makeText(this,
                    "Year and mileage must be numbers.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        if (vehicleId == -1) {
            Toast.makeText(this,
                    "No vehicle available to update.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        int result = dbHelper.updateVehicle(
                vehicleId,
                brand,
                model,
                year,
                mileage,
                fuelType
        );

        if (result > 0) {
            Toast.makeText(this,
                    "Vehicle information updated.",
                    Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this,
                    "No changes were made.",
                    Toast.LENGTH_SHORT).show();
        }
    }

    private void loadStatistics() {

        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) AS total_records, " +
                        "COALESCE(SUM(cost), 0) AS total_expenses " +
                        "FROM maintenance",
                null
        );

        if (cursor.moveToFirst()) {

            int count = cursor.getInt(
                    cursor.getColumnIndexOrThrow("total_records")
            );

            double expenses = cursor.getDouble(
                    cursor.getColumnIndexOrThrow("total_expenses")
            );

            tvMaintenanceCount.setText(String.valueOf(count));

            tvTotalExpenses.setText(
                    String.format(Locale.US, "%.3f TND", expenses)
            );
        }

        cursor.close();
    }
}
