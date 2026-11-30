package com.example.autocare;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Locale;

public class AddMaintenanceActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;

    private Spinner spMaintenanceType;
    private EditText etDate;
    private EditText etMileage;
    private EditText etCost;
    private EditText etNextDueMileage;
    private EditText etNotes;
    private Button btnSaveMaintenance;
    private TextView tvFormTitle;

    private int maintenanceId = -1;

    private final String[] maintenanceTypes = {
            "Oil Change",
            "Oil Filter Replacement",
            "Tire Replacement",
            "Brake Inspection",
            "Battery Replacement",
            "Engine Repair",
            "Other"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_maintenance);

        dbHelper = new DatabaseHelper(this);

        // Connect XML views
        tvFormTitle = findViewById(R.id.tvFormTitle);
        spMaintenanceType = findViewById(R.id.spMaintenanceType);
        etDate = findViewById(R.id.etDate);
        etMileage = findViewById(R.id.etMileage);
        etCost = findViewById(R.id.etCost);
        etNextDueMileage = findViewById(R.id.etNextDueMileage);
        etNotes = findViewById(R.id.etNotes);
        btnSaveMaintenance = findViewById(R.id.btnSaveMaintenance);

        // Configure maintenance type spinner
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                maintenanceTypes
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spMaintenanceType.setAdapter(adapter);

        // Check whether this Activity was opened for editing
        maintenanceId = getIntent().getIntExtra(
                "maintenance_id", -1
        );

        if (maintenanceId != -1) {

            tvFormTitle.setText("Edit Maintenance");
            btnSaveMaintenance.setText("Update Maintenance");

            loadMaintenanceData();

        } else {

            tvFormTitle.setText("Add Maintenance");
            btnSaveMaintenance.setText("Save Maintenance");
        }

        btnSaveMaintenance.setOnClickListener(v -> saveMaintenance());
    }

    // Load an existing record into the form
    private void loadMaintenanceData() {

        SQLiteDatabase db = dbHelper.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM maintenance WHERE id = ?",
                new String[]{String.valueOf(maintenanceId)}
        );

        if (cursor.moveToFirst()) {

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

            int nextDueMileage = cursor.getInt(
                    cursor.getColumnIndexOrThrow("next_due_mileage")
            );

            etDate.setText(date);
            etMileage.setText(String.valueOf(mileage));
            etCost.setText(String.valueOf(cost));
            etNotes.setText(notes);

            if (nextDueMileage > 0) {
                etNextDueMileage.setText(
                        String.valueOf(nextDueMileage)
                );
            }

            int spinnerPosition = 0;

            for (int i = 0; i < maintenanceTypes.length; i++) {
                if (maintenanceTypes[i].equals(type)) {
                    spinnerPosition = i;
                    break;
                }
            }

            spMaintenanceType.setSelection(spinnerPosition);

        } else {

            Toast.makeText(
                    this,
                    "Maintenance record not found.",
                    Toast.LENGTH_SHORT
            ).show();

            finish();
        }

        cursor.close();
    }

    private void saveMaintenance() {

        String date = etDate.getText().toString().trim();
        String mileageText = etMileage.getText().toString().trim();
        String costText = etCost.getText().toString().trim();
        String nextDueText = etNextDueMileage.getText().toString().trim();
        String notes = etNotes.getText().toString().trim();

        String type = spMaintenanceType.getSelectedItem().toString();

        // Validate required fields
        if (date.isEmpty() || mileageText.isEmpty() || costText.isEmpty()) {
            Toast.makeText(
                    this,
                    "Please fill in the date, mileage and cost.",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        // Validate date format
        SimpleDateFormat dateFormat =
                new SimpleDateFormat("yyyy-MM-dd", Locale.US);

        dateFormat.setLenient(false);

        try {
            dateFormat.parse(date);
        } catch (ParseException e) {
            etDate.setError("Use YYYY-MM-DD format");
            return;
        }

        int mileage;
        int nextDueMileage = 0;
        double cost;

        try {
            mileage = Integer.parseInt(mileageText);
            cost = Double.parseDouble(costText);

            if (!nextDueText.isEmpty()) {
                nextDueMileage = Integer.parseInt(nextDueText);
            }

            if (mileage < 0 || cost < 0 || nextDueMileage < 0) {
                Toast.makeText(
                        this,
                        "Values cannot be negative.",
                        Toast.LENGTH_SHORT
                ).show();
                return;
            }

        } catch (NumberFormatException e) {
            Toast.makeText(
                    this,
                    "Please enter valid numeric values.",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        if (maintenanceId != -1) {

            // Update existing maintenance record
            int result = dbHelper.updateMaintenance(
                    maintenanceId,
                    type,
                    date,
                    mileage,
                    cost,
                    notes,
                    nextDueMileage
            );

            if (result > 0) {
                Toast.makeText(
                        this,
                        "Maintenance updated successfully.",
                        Toast.LENGTH_SHORT
                ).show();

                finish();

            } else {
                Toast.makeText(
                        this,
                        "Error updating maintenance.",
                        Toast.LENGTH_SHORT
                ).show();
            }

        } else {

            // Get vehicle ID for a new record
            Cursor vehicle = dbHelper.getVehicle();

            if (!vehicle.moveToFirst()) {
                vehicle.close();

                Toast.makeText(
                        this,
                        "No vehicle found. Please add a vehicle first.",
                        Toast.LENGTH_LONG
                ).show();

                return;
            }

            int vehicleId = vehicle.getInt(
                    vehicle.getColumnIndexOrThrow("id")
            );

            vehicle.close();

            // Insert new maintenance record
            long result = dbHelper.insertMaintenance(
                    vehicleId,
                    type,
                    date,
                    mileage,
                    cost,
                    notes,
                    nextDueMileage
            );

            if (result != -1) {
                Toast.makeText(
                        this,
                        "Maintenance saved successfully.",
                        Toast.LENGTH_SHORT
                ).show();

                finish();

            } else {
                Toast.makeText(
                        this,
                        "Error saving maintenance.",
                        Toast.LENGTH_SHORT
                ).show();
            }
        }
    }
}
