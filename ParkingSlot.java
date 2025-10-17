package com.example.park_easy;

public class ParkingSlot {
    private String slotId;
    private String name;
    private String location;
    private String status;
    private String type;
    private String rate;
    private int carIconResId; // Drawable resource ID for the car icon

    public ParkingSlot() {
        // Empty constructor required for Firestore deserialization
    }

    public ParkingSlot(String slotId, String name, String location, String status, String type, String rate, int carIconResId) {
        this.slotId = slotId;
        this.name = name;
        this.location = location;
        this.status = status;
        this.type = type;
        this.rate = rate;
        this.carIconResId = carIconResId;
    }

    public String getSlotId() {
        return slotId;
    }

    public void setSlotId(String slotId) {
        this.slotId = slotId;
    }

    public String getName() {
        return name;
    }

    public String getLocation() {
        return location;
    }

    public String getStatus() {
        return status;
    }

    public String getType() {
        return type;
    }

    public String getRate() {
        return rate;
    }

    public int getCarIconResId() {
        return carIconResId;
    }

    public void setCarIconResId(int carIconResId) {
        this.carIconResId = carIconResId;
    }
}