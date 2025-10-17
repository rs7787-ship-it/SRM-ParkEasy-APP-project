package com.example.park_easy;

import android.annotation.SuppressLint;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.util.Map;

public class MapBlockAdapter extends RecyclerView.Adapter<MapBlockAdapter.ViewHolder> {

    private final Context context;
    private List<Map.Entry<String, List<ParkingSlot>>> blockList;

    public MapBlockAdapter(Context context, List<Map.Entry<String, List<ParkingSlot>>> blockList) {
        this.context = context;
        this.blockList = blockList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_block_view, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Map.Entry<String, List<ParkingSlot>> entry = blockList.get(position);
        holder.blockTitle.setText(entry.getKey());

        ParkingSlotGridAdapter gridAdapter = new ParkingSlotGridAdapter(context, entry.getValue());
        holder.slotsGridRecyclerView.setLayoutManager(new GridLayoutManager(context, 4));
        holder.slotsGridRecyclerView.setAdapter(gridAdapter);
    }

    @Override
    public int getItemCount() {
        return blockList.size();
    }

    @SuppressLint("NotifyDataSetChanged")
    public void setBlockList(List<Map.Entry<String, List<ParkingSlot>>> blockList) {
        this.blockList = blockList;
        notifyDataSetChanged();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView blockTitle;
        RecyclerView slotsGridRecyclerView;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            blockTitle = itemView.findViewById(R.id.block_title);
            slotsGridRecyclerView = itemView.findViewById(R.id.slots_grid_recycler_view);
        }
    }
}
