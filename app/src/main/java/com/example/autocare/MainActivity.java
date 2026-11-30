package com.example.autocare;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;

    // Vehicle views
    private TextView tvVehicleName;
    private TextView tvVehicleDetails;
    private TextView tvMileage;

    // Upcoming maintenance views
    private TextView tvUpcomingType;
    private TextView tvUpcomingDue;
    private TextView tvUpcomingRemaining;

    // Expenses view
    private TextView tvTotalDashboardExpenses;

    // Recent maintenance views
    private TextView tvRecentType1;
    private TextView tvRecentDetails1;
    private TextView tvRecentType2;
    private TextView tvRecentDetails2;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        // Initialize database
        dbHelper = new DatabaseHelper(this);

        // Connect vehicle views
        tvVehicleName = findViewById(R.id.tvVehicleName);
        tvVehicleDetails = findViewById(R.id.tvVehicleDetails);
        tvMileage = findViewById(R.id.tvMileage);

        // Connect upcoming maintenance views
        tvUpcomingType = findViewById(R.id.tvUpcomingType);
        tvUpcomingDue = findViewById(R.id.tvUpcomingDue);
        tvUpcomingRemaining = findViewById(R.id.tvUpcomingRemaining);

        // Connect expenses view
        tvTotalDashboardExpenses =
                findViewById(R.id.tvTotalDashboardExpenses);

        // Connect recent maintenance views
        tvRecentType1 = findViewById(R.id.tvRecentType1);
        tvRecentDetails1 = findViewById(R.id.tvRecentDetails1);
        tvRecentType2 = findViewById(R.id.tvRecentType2);
        tvRecentDetails2 = findViewById(R.id.tvRecentDetails2);

        // Insert demonstration vehicle if database is empty
        Cursor cursor = dbHelper.getVehicle();

        if (!cursor.moveToFirst()) {
            dbHelper.insertVehicle(
                    "Volkswagen",
                    "Golf 7",
                    2018,
                    75000,
                    "Diesel"
            );
        }

        cursor.close();

        // Handle system bars
        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main),
                (v, insets) -> {
                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars()
                    );

                    v.setPadding(
                            systemBars.left,
                            systemBars.top,
                            systemBars.right,
                            systemBars.bottom
                    );

                    return insets;
                }
        );

        // Navigation buttons
        Button btnAddMaintenance =
                findViewById(R.id.btnAddMaintenance);

        btnAddMaintenance.setOnClickListener(v -> {
            Intent intent = new Intent(
                    MainActivity.this,
                    AddMaintenanceActivity.class
            );
            startActivity(intent);
        });

        Button btnMaintenanceHistory =
                findViewById(R.id.btnMaintenanceHistory);

        btnMaintenanceHistory.setOnClickListener(v -> {
            Intent intent = new Intent(
                    MainActivity.this,
                    MaintenanceHistoryActivity.class
            );
            startActivity(intent);
        });

        Button btnVehicleStats =
                findViewById(R.id.btnVehicleStats);

        btnVehicleStats.setOnClickListener(v -> {
            Intent intent = new Intent(
                    MainActivity.this,
                    VehicleStatsActivity.class
            );
            startActivity(intent);
        });

        // Load dashboard information
        loadDashboard();
    }

    @Override
    protected void onResume() {
        super.onResume();

        // Refresh dashboard when returning to this activity
        loadDashboard();
    }

    private void loadDashboard() {
        int currentMileage = loadVehicle();

        loadUpcomingMaintenance(currentMileage);
        loadTotalExpenses();
        loadRecentMaintenance();
    }

    // Load vehicle information
    private int loadVehicle() {

        Cursor vehicle = dbHelper.getVehicle();
        int mileage = 0;

        if (vehicle.moveToFirst()) {

            String brand = vehicle.getString(
                    vehicle.getColumnIndexOrThrow("brand")
            );

            String model = vehicle.getString(
                    vehicle.getColumnIndexOrThrow("model")
            );

            int year = vehicle.getInt(
                    vehicle.getColumnIndexOrThrow("year")
            );

            String fuelType = vehicle.getString(
                    vehicle.getColumnIndexOrThrow("fuel_type")
            );

            mileage = vehicle.getInt(
                    vehicle.getColumnIndexOrThrow("mileage")
            );

            tvVehicleName.setText(brand + " " + model);

            tvVehicleDetails.setText(
                    year + " • " + fuelType
            );

            tvMileage.setText(
                    String.format(Locale.US, "%,d km", mileage)
            );
        }

        vehicle.close();

        return mileage;
    }

    // Load the closest upcoming or overdue maintenance

    private void loadUpcomingMaintenance(int currentMileage) {

        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT type, next_due_mileage " +
                        "FROM maintenance " +
                        "WHERE next_due_mileage > 0 " +
                        "ORDER BY " +
                        "CASE WHEN next_due_mileage <= ? THEN 0 ELSE 1 END, " +
                        "CASE WHEN next_due_mileage <= ? " +
                        "THEN next_due_mileage END DESC, " +
                        "CASE WHEN next_due_mileage > ? " +
                        "THEN next_due_mileage END ASC " +
                        "LIMIT 1",
                new String[]{
                        String.valueOf(currentMileage),
                        String.valueOf(currentMileage),
                        String.valueOf(currentMileage)
                }
        );

        if (cursor.moveToFirst()) {

            String type = cursor.getString(
                    cursor.getColumnIndexOrThrow("type")
            );

            int dueMileage = cursor.getInt(
                    cursor.getColumnIndexOrThrow("next_due_mileage")
            );

            int remaining = dueMileage - currentMileage;

            tvUpcomingType.setText(type);

            tvUpcomingDue.setText(
                    "Due at " + String.format(
                            Locale.US,
                            "%,d km",
                            dueMileage
                    )
            );

            if (remaining < 0) {

                tvUpcomingRemaining.setText(
                        String.format(
                                Locale.US,
                                "OVERDUE by %,d km",
                                Math.abs(remaining)
                        )
                );

            } else if (remaining == 0) {

                tvUpcomingRemaining.setText("DUE NOW");

            } else if (remaining <= 500) {

                tvUpcomingRemaining.setText(
                        String.format(
                                Locale.US,
                                "DUE SOON — %,d km remaining",
                                remaining
                        )
                );

            } else {

                tvUpcomingRemaining.setText(
                        String.format(
                                Locale.US,
                                "%,d km remaining",
                                remaining
                        )
                );
            }

        } else {

            tvUpcomingType.setText("No upcoming maintenance");
            tvUpcomingDue.setText("No due mileage set");
            tvUpcomingRemaining.setText("");
        }

        cursor.close();
    }


    // Calculate total maintenance expenses
    private void loadTotalExpenses() {

        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT COALESCE(SUM(cost), 0) AS total " +
                        "FROM maintenance",
                null
        );

        if (cursor.moveToFirst()) {

            double total = cursor.getDouble(
                    cursor.getColumnIndexOrThrow("total")
            );

            tvTotalDashboardExpenses.setText(
                    String.format(
                            Locale.US,
                            "%,.3f TND",
                            total
                    )
            );
        }

        cursor.close();
    }

    // Load the two most recent maintenance records
    private void loadRecentMaintenance() {

        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT type, date, cost " +
                        "FROM maintenance " +
                        "ORDER BY date DESC, id DESC " +
                        "LIMIT 2",
                null
        );

        // Default values when there are no records
        tvRecentType1.setText("No maintenance recorded");
        tvRecentDetails1.setText("");
        tvRecentType2.setText("");
        tvRecentDetails2.setText("");

        if (cursor.moveToFirst()) {

            String type = cursor.getString(
                    cursor.getColumnIndexOrThrow("type")
            );

            String date = cursor.getString(
                    cursor.getColumnIndexOrThrow("date")
            );

            double cost = cursor.getDouble(
                    cursor.getColumnIndexOrThrow("cost")
            );

            tvRecentType1.setText(type);
            tvRecentDetails1.setText(
                    date + " • " +
                            String.format(Locale.US, "%,.3f TND", cost)
            );

            if (cursor.moveToNext()) {

                type = cursor.getString(
                        cursor.getColumnIndexOrThrow("type")
                );

                date = cursor.getString(
                        cursor.getColumnIndexOrThrow("date")
                );

                cost = cursor.getDouble(
                        cursor.getColumnIndexOrThrow("cost")
                );

                tvRecentType2.setText(type);
                tvRecentDetails2.setText(
                        date + " • " +
                                String.format(Locale.US, "%,.3f TND", cost)
                );
            }
        }

        cursor.close();
    }
}
