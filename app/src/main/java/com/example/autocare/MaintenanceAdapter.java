package com.example.autocare;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Locale;

public class MaintenanceAdapter extends RecyclerView.Adapter<MaintenanceAdapter.ViewHolder> {

    public interface OnDeleteClickListener {
        void onDeleteClick(MaintenanceRecord record);
    }

    public interface OnEditClickListener {
        void onEditClick(MaintenanceRecord record);
    }

    private ArrayList<MaintenanceRecord> records;
    private OnDeleteClickListener deleteListener;
    private OnEditClickListener editListener;

    // Keep compatibility with the existing Activity
    public MaintenanceAdapter(
            ArrayList<MaintenanceRecord> records,
            OnDeleteClickListener deleteListener) {

        this(records, deleteListener, null);
    }

    // Constructor with both actions
    public MaintenanceAdapter(
            ArrayList<MaintenanceRecord> records,
            OnDeleteClickListener deleteListener,
            OnEditClickListener editListener) {

        this.records = records;
        this.deleteListener = deleteListener;
        this.editListener = editListener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_maintenance, parent, false);

        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull ViewHolder holder, int position) {

        MaintenanceRecord record = records.get(position);

        holder.tvType.setText(record.getType());
        holder.tvDate.setText(record.getDate());

        holder.tvMileage.setText(
                String.format(
                        Locale.US,
                        "Mileage: %,d km",
                        record.getMileage()
                )
        );

        holder.tvCost.setText(
                String.format(
                        Locale.US,
                        "%.3f TND",
                        record.getCost()
                )
        );

        String notes = record.getNotes();

        if (notes == null || notes.trim().isEmpty()) {
            holder.tvNotes.setVisibility(View.GONE);
        } else {
            holder.tvNotes.setVisibility(View.VISIBLE);
            holder.tvNotes.setText(notes);
        }

        holder.btnDelete.setOnClickListener(v -> {
            if (deleteListener != null) {
                deleteListener.onDeleteClick(record);
            }
        });

        holder.btnEdit.setOnClickListener(v -> {
            if (editListener != null) {
                editListener.onEditClick(record);
            }
        });
    }

    @Override
    public int getItemCount() {
        return records.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {

        TextView tvType;
        TextView tvDate;
        TextView tvMileage;
        TextView tvCost;
        TextView tvNotes;

        Button btnDelete;
        Button btnEdit;

        ViewHolder(@NonNull View itemView) {
            super(itemView);

            tvType = itemView.findViewById(R.id.tvMaintenanceType);
            tvDate = itemView.findViewById(R.id.tvMaintenanceDate);
            tvMileage = itemView.findViewById(R.id.tvMaintenanceMileage);
            tvCost = itemView.findViewById(R.id.tvMaintenanceCost);
            tvNotes = itemView.findViewById(R.id.tvMaintenanceNotes);

            btnDelete = itemView.findViewById(R.id.btnDeleteMaintenance);
            btnEdit = itemView.findViewById(R.id.btnEditMaintenance);
        }
    }
}
