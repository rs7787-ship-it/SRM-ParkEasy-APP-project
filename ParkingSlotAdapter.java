package com.example.park_easy;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class ParkingSlotAdapter extends RecyclerView.Adapter<ParkingSlotAdapter.ViewHolder> {

    private List<ParkingSlot> parkingSlots;

    public ParkingSlotAdapter(List<ParkingSlot> parkingSlots) {
        this.parkingSlots = parkingSlots;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int view_type) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_parking_slot, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ParkingSlot slot = parkingSlots.get(position);
        holder.carIcon.setImageResource(slot.getCarIconResId());
        holder.slotName.setText(slot.getName());
        holder.statusTag.setText(slot.getStatus());
        holder.locationText.setText(slot.getLocation());
        holder.typeText.setText(slot.getType());
        holder.rateText.setText(slot.getRate());

        // Set status tag background based on status
        if ("available".equalsIgnoreCase(slot.getStatus())) {
            holder.statusTag.setBackgroundResource(R.drawable.bg_status_available);
            holder.bookNowButton.setVisibility(View.VISIBLE);
            holder.carIcon.setImageResource(R.drawable.ic_car_icon_blue);
        } else if ("occupied".equalsIgnoreCase(slot.getStatus())) {
            holder.statusTag.setBackgroundResource(R.drawable.bg_status_occupied);
            holder.bookNowButton.setVisibility(View.GONE);
            holder.carIcon.setImageResource(R.drawable.ic_car_icon_red);
        } else if ("reserved".equalsIgnoreCase(slot.getStatus())) {
            holder.statusTag.setBackgroundResource(R.drawable.bg_status_reserved);
            holder.bookNowButton.setVisibility(View.GONE); // Reserved slots are not bookable
            holder.carIcon.setImageResource(R.drawable.ic_car_icon_blue);
        }

        holder.bookNowButton.setOnClickListener(v -> {
            Intent intent = new Intent(holder.itemView.getContext(), BookingActivity.class);
            intent.putExtra("slotName", slot.getName());
            intent.putExtra("slotLocation", slot.getLocation());
            intent.putExtra("slotType", slot.getType());
            intent.putExtra("slotRate", slot.getRate());
            holder.itemView.getContext().startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return parkingSlots.size();
    }

    @SuppressLint("NotifyDataSetChanged")
    public void updateParkingSlots(List<ParkingSlot> filteredSlots) {
        this.parkingSlots = filteredSlots;
        notifyDataSetChanged();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView carIcon;
        TextView slotName;
        TextView statusTag;
        TextView locationText;
        TextView typeText;
        TextView rateText;
        Button bookNowButton;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            carIcon = itemView.findViewById(R.id.car_icon);
            slotName = itemView.findViewById(R.id.slot_name);
            statusTag = itemView.findViewById(R.id.status_tag);
            locationText = itemView.findViewById(R.id.location_text);
            typeText = itemView.findViewById(R.id.type_text);
            rateText = itemView.findViewById(R.id.rate_text);
            bookNowButton = itemView.findViewById(R.id.book_now_button);
        }
    }
}
