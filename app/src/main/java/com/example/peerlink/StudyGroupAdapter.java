package com.example.peerlink;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class StudyGroupAdapter extends RecyclerView.Adapter<StudyGroupAdapter.ViewHolder> {

    private List<StudyGroup> groupList;

    public StudyGroupAdapter(List<StudyGroup> groupList) {
        this.groupList = groupList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_study_group, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        StudyGroup group = groupList.get(position);
        holder.tvTitle.setText(group.getTitle());
        holder.tvCategory.setText(group.getCategory());
        holder.tvMembers.setText(group.getMembers());
        holder.tvSchedule.setText(group.getSchedule());

        holder.btnJoin.setOnClickListener(v -> {
            // Handle Join button click here if needed
        });
    }

    @Override
    public int getItemCount() {
        return groupList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvCategory, tvMembers, tvSchedule;
        Button btnJoin;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvGroupTitle);
            tvCategory = itemView.findViewById(R.id.tvCategory);
            tvMembers = itemView.findViewById(R.id.tvMembers);
            tvSchedule = itemView.findViewById(R.id.tvSchedule);
            btnJoin = itemView.findViewById(R.id.btnJoin);
        }
    }
}