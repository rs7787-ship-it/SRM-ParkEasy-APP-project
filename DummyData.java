package com.example.park_easy;

import android.util.Log;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.ArrayList;
import java.util.List;

public class DummyData {

    private static final String TAG = "DummyData";

    public static void uploadDummyData() {
        DatabaseReference databaseReference = FirebaseDatabase.getInstance("https://park-easy-1a682-default-rtdb.asia-southeast1.firebasedatabase.app").getReference();
        DatabaseReference parkingSlotsRef = databaseReference.child("parking_slots");

        List<ParkingSlot> dummySlots = new ArrayList<>();
        dummySlots.add(new ParkingSlot("A1", "A1", "Block A - Floor 1", "available", "Standard", "20", 0));
        dummySlots.add(new ParkingSlot("A2", "A2", "Block A - Floor 1", "occupied", "Standard", "20", 0));
        dummySlots.add(new ParkingSlot("A3", "A3", "Block A - Floor 1", "available", "Compact", "15", 0));
        dummySlots.add(new ParkingSlot("B1", "B1", "Block B - Floor 1", "reserved", "Disabled", "10", 0));
        dummySlots.add(new ParkingSlot("B2", "B2", "Block B - Floor 1", "available", "Standard", "20", 0));
        dummySlots.add(new ParkingSlot("B3", "B3", "Block B - Floor 1", "available", "Standard", "20", 0));
        dummySlots.add(new ParkingSlot("C1", "C1", "Block C - Floor 2", "available", "Standard", "25", 0));
        dummySlots.add(new ParkingSlot("C2", "C2", "Block C - Floor 2", "occupied", "Compact", "20", 0));

        for (ParkingSlot slot : dummySlots) {
            parkingSlotsRef.child(slot.getSlotId()).setValue(slot)
                    .addOnSuccessListener(aVoid -> Log.d(TAG, "Slot " + slot.getSlotId() + " uploaded successfully."))
                    .addOnFailureListener(e -> Log.e(TAG, "Failed to upload slot " + slot.getSlotId(), e));
        }
    }
}
