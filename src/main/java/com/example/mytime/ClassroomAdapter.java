package com.example.mytime;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class ClassroomAdapter extends RecyclerView.Adapter<ClassroomAdapter.ViewHolder> {

    private List<Classroom> classrooms;

    public ClassroomAdapter(List<Classroom> classrooms) {
        this.classrooms = classrooms;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_classroom, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Classroom room = classrooms.get(position);
        holder.tvRoomName.setText(room.getName());
        holder.tvRoomInfo.setText(room.getBuilding());
        
        if (room.isAvailable()) {
            holder.tvStatus.setText("사용 가능");
            holder.tvStatus.setTextColor(Color.parseColor("#4CAF50"));
            holder.tvTagAvailable.setVisibility(View.VISIBLE);
            holder.tvTagUnavailable.setVisibility(View.GONE);
        } else {
            holder.tvStatus.setText("사용 불가");
            holder.tvStatus.setTextColor(Color.parseColor("#F44336"));
            holder.tvTagAvailable.setVisibility(View.GONE);
            holder.tvTagUnavailable.setVisibility(View.VISIBLE);
        }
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
        TextView tvRoomName, tvRoomInfo, tvStatus, tvTagAvailable, tvTagUnavailable;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvRoomName = itemView.findViewById(R.id.tv_room_name);
            tvRoomInfo = itemView.findViewById(R.id.tv_room_info);
            tvStatus = itemView.findViewById(R.id.tv_status);
            tvTagAvailable = itemView.findViewById(R.id.tv_tag_available);
            tvTagUnavailable = itemView.findViewById(R.id.tv_tag_unavailable);
        }
    }
}