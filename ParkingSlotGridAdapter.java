package com.example.park_easy;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class ParkingSlotGridAdapter extends RecyclerView.Adapter<ParkingSlotGridAdapter.ViewHolder> {

    private final Context context;
    private final List<ParkingSlot> parkingSlots;

    public ParkingSlotGridAdapter(Context context, List<ParkingSlot> parkingSlots) {
        this.context = context;
        this.parkingSlots = parkingSlots;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_parking_slot_grid, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ParkingSlot slot = parkingSlots.get(position);
        holder.slotGridName.setText(slot.getName());
        holder.slotGridPrice.setText(slot.getRate().replaceAll("/hr", ""));

        if ("available".equalsIgnoreCase(slot.getStatus())) {
            holder.slotGridCard.setCardBackgroundColor(ContextCompat.getColor(context, R.color.available_green));
            holder.itemView.setOnClickListener(v -> {
                Intent intent = new Intent(context, BookingActivity.class);
                intent.putExtra("slotName", slot.getName());
                intent.putExtra("slotLocation", slot.getLocation());
                intent.putExtra("slotType", slot.getType());
                intent.putExtra("slotRate", slot.getRate());
                context.startActivity(intent);
            });
        } else if ("occupied".equalsIgnoreCase(slot.getStatus())) {
            holder.slotGridCard.setCardBackgroundColor(ContextCompat.getColor(context, R.color.occupied_red));
        } else if ("reserved".equalsIgnoreCase(slot.getStatus())) {
            holder.slotGridCard.setCardBackgroundColor(ContextCompat.getColor(context, R.color.reserved_yellow));
        }
    }

    @Override
    public int getItemCount() {
        return parkingSlots.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        CardView slotGridCard;
        TextView slotGridName;
        TextView slotGridPrice;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            slotGridCard = itemView.findViewById(R.id.slot_grid_card);
            slotGridName = itemView.findViewById(R.id.slot_grid_name);
            slotGridPrice = itemView.findViewById(R.id.slot_grid_price);
        }
    }
}
