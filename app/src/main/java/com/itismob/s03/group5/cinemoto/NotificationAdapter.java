package com.itismob.s03.group5.cinemoto;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class NotificationAdapter extends RecyclerView.Adapter<NotificationAdapter.NotificationViewHolder> {

    private ArrayList<Notification> data;

    public NotificationAdapter(ArrayList<Notification> data) {
        this.data = data;
    }

    @NonNull
    @Override
    public NotificationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_notification, parent, false);
        return new NotificationViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull NotificationViewHolder holder, int position) {
        Notification notification = data.get(position);
        holder.tvNotifMovieName.setText(notification.getMovieName());
        holder.tvNotifCinemaName.setText(notification.getCinemaName());
        holder.tvNotifDateTime.setText(notification.getDateTime());

        if (holder.btnDeleteNotification != null) {
            holder.btnDeleteNotification.setOnClickListener(v -> {
                int pos = holder.getAdapterPosition();
                if (pos != RecyclerView.NO_POSITION) {
                    Notification item = data.get(pos);
                    ReminderManager.getInstance().removeReminder(
                            item.getMovieName(),
                            item.getCinemaName(),
                            item.getDateTime()
                    );
                    data.remove(pos);
                    notifyItemRemoved(pos);
                }
            });
        }
    }

    @Override
    public int getItemCount() {
        return data == null ? 0 : data.size();
    }

    public static class NotificationViewHolder extends RecyclerView.ViewHolder {
        TextView tvNotifMovieName;
        TextView tvNotifCinemaName;
        TextView tvNotifDateTime;
        ImageView btnDeleteNotification;

        public NotificationViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNotifMovieName = itemView.findViewById(R.id.tvNotifMovieName);
            tvNotifCinemaName = itemView.findViewById(R.id.tvNotifCinemaName);
            tvNotifDateTime = itemView.findViewById(R.id.tvNotifDateTime);
            btnDeleteNotification = itemView.findViewById(R.id.btnDeleteNotification);
        }
    }
}