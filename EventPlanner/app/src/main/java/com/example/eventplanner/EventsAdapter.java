package com.example.eventplanner;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class EventsAdapter extends RecyclerView.Adapter<EventsAdapter.EventViewHolder> {

    private List<Event> events;
    private Context context;
    private boolean isManageMode;

    public EventsAdapter(Context context, List<Event> events, boolean isManageMode) {
        this.context = context;
        this.events = events;
        this.isManageMode = isManageMode;
    }

    @NonNull
    @Override
    public EventViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_event, parent, false);
        return new EventViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull EventViewHolder holder, int position) {
        Event event = events.get(position);

        holder.eventName.setText(event.getName());

        String imageUri = event.getImageUri();
        if (imageUri != null) {
            if (imageUri.matches("\\d+")) {
                int imageResource = context.getResources().getIdentifier("_" + imageUri, "drawable",
                        context.getPackageName());
                holder.eventImage.setImageResource(imageResource);
            } else {
                holder.eventImage.setImageURI(Uri.parse(imageUri));
            }
        }

        if (isManageMode) {
            holder.btnDelete.setVisibility(View.VISIBLE);
            holder.btnEdit.setVisibility(View.VISIBLE);
        } else {
            holder.btnDelete.setVisibility(View.GONE);
            holder.btnEdit.setVisibility(View.GONE);
        }

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, EventDetailActivity.class);
            intent.putExtra("name", event.getName());
            intent.putExtra("date", event.getDate());
            intent.putExtra("location", event.getLocation());
            intent.putExtra("about", event.getAbout());
            intent.putExtra("reminder", event.getReminder());
            intent.putExtra("imageUri", event.getImageUri());
            context.startActivity(intent);
        });

        holder.btnDelete.setOnClickListener(v -> {
            DatabaseHelper dbHelper = new DatabaseHelper(context);
            dbHelper.deleteEvent(event.getId());
            events.remove(position);
            notifyItemRemoved(position);
            notifyItemRangeChanged(position, events.size());
        });

        holder.btnEdit.setOnClickListener(v -> {
            Intent intent = new Intent(context, AddEventActivity.class);
            intent.putExtra("id", event.getId());
            intent.putExtra("name", event.getName());
            intent.putExtra("date", event.getDate());
            intent.putExtra("location", event.getLocation());
            intent.putExtra("about", event.getAbout());
            intent.putExtra("reminder", event.getReminder());
            intent.putExtra("imageUri", event.getImageUri());
            if (context instanceof MainActivity) {
                ((MainActivity) context).startActivityForResult(intent, 1);
            }
        });
    }

    @Override
    public int getItemCount() {
        return events.size();
    }

    public void setEvents(List<Event> events) {
        this.events = events;
        notifyDataSetChanged();
    }

    static class EventViewHolder extends RecyclerView.ViewHolder {
        ImageView eventImage;
        TextView eventName;
        Button btnDelete;
        Button btnEdit;

        public EventViewHolder(@NonNull View itemView) {
            super(itemView);
            eventImage = itemView.findViewById(R.id.eventImage);
            eventName = itemView.findViewById(R.id.eventName);
            btnDelete = itemView.findViewById(R.id.btnDelete);
            btnEdit = itemView.findViewById(R.id.btnEdit);
        }
    }
}
