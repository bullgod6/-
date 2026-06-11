package com.example.mytime;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class AdminRoomAdapter extends RecyclerView.Adapter<AdminRoomAdapter.ViewHolder> {

    private List<Classroom> classrooms;
    private OnRoomActionListener listener;

    public interface OnRoomActionListener {
        void onDelete(Classroom classroom);
        void onToggleStatus(Classroom classroom);
        void onEdit(Classroom classroom);
    }

    public AdminRoomAdapter(List<Classroom> classrooms, OnRoomActionListener listener) {
        this.classrooms = classrooms;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_admin_room, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Classroom room = classrooms.get(position);
        holder.tvName.setText(room.getBuilding() + " " + room.getName());
        holder.btnToggle.setText(room.isAvailable() ? "사용중" : "가능");
        
        holder.btnDelete.setOnClickListener(v -> listener.onDelete(room));
        holder.btnToggle.setOnClickListener(v -> listener.onToggleStatus(room));
        holder.btnEdit.setOnClickListener(v -> listener.onEdit(room));
    }

    @Override
    public int getItemCount() {
        return classrooms.size();
    }

    public void updateList(List<Classroom> newList) {
        this.classrooms = newList;
        notifyDataSetChanged();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName;
        Button btnToggle, btnDelete, btnEdit;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tv_admin_room_name);
            btnToggle = itemView.findViewById(R.id.btn_admin_toggle);
            btnEdit = itemView.findViewById(R.id.btn_admin_edit);
            btnDelete = itemView.findViewById(R.id.btn_admin_delete);
        }
    }
}