package com.example.autocare;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class MaintenanceHistoryActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private RecyclerView rvMaintenanceHistory;
    private TextView tvEmptyHistory;

    private ArrayList<MaintenanceRecord> records;
    private MaintenanceAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_maintenance_history);

        dbHelper = new DatabaseHelper(this);

        rvMaintenanceHistory = findViewById(R.id.rvMaintenanceHistory);
        tvEmptyHistory = findViewById(R.id.tvEmptyHistory);

        records = new ArrayList<>();

        rvMaintenanceHistory.setLayoutManager(
                new LinearLayoutManager(this)
        );

        adapter = new MaintenanceAdapter(
                records,
                this::confirmDelete,
                this::openEdit
        );

        rvMaintenanceHistory.setAdapter(adapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadMaintenanceRecords();
    }

    private void loadMaintenanceRecords() {

        records.clear();

        Cursor cursor = dbHelper.getAllMaintenance();

        if (cursor.moveToFirst()) {

            do {
                int id = cursor.getInt(
                        cursor.getColumnIndexOrThrow("id")
                );

                String type = cursor.getString(
                        cursor.getColumnIndexOrThrow("type")
                );

                String date = cursor.getString(
                        cursor.getColumnIndexOrThrow("date")
                );

                int mileage = cursor.getInt(
                        cursor.getColumnIndexOrThrow("mileage")
                );

                double cost = cursor.getDouble(
                        cursor.getColumnIndexOrThrow("cost")
                );

                String notes = cursor.getString(
                        cursor.getColumnIndexOrThrow("notes")
                );

                records.add(new MaintenanceRecord(
                        id, type, date, mileage, cost, notes
                ));

            } while (cursor.moveToNext());
        }

        cursor.close();

        adapter.notifyDataSetChanged();

        if (records.isEmpty()) {
            tvEmptyHistory.setVisibility(View.VISIBLE);
            rvMaintenanceHistory.setVisibility(View.GONE);
        } else {
            tvEmptyHistory.setVisibility(View.GONE);
            rvMaintenanceHistory.setVisibility(View.VISIBLE);
        }
    }

    private void openEdit(MaintenanceRecord record) {

        Intent intent = new Intent(
                MaintenanceHistoryActivity.this,
                AddMaintenanceActivity.class
        );

        intent.putExtra("maintenance_id", record.getId());

        startActivity(intent);
    }

    private void confirmDelete(MaintenanceRecord record) {

        new AlertDialog.Builder(this)
                .setTitle("Delete maintenance")
                .setMessage("Are you sure you want to delete this record?")
                .setPositiveButton("Delete", (dialog, which) -> {

                    int result = dbHelper.deleteMaintenance(record.getId());

                    if (result > 0) {
                        Toast.makeText(
                                this,
                                "Record deleted.",
                                Toast.LENGTH_SHORT
                        ).show();

                        loadMaintenanceRecords();
                    } else {
                        Toast.makeText(
                                this,
                                "Could not delete record.",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
