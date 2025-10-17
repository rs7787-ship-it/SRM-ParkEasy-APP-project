package com.example.park_easy;

public class Booking {
    private String slotId;
    private String userId;
    private long startTime;
    private long endTime;
    private String status;

    public Booking() {
        // Default constructor required for calls to DataSnapshot.getValue(Booking.class)
    }

    public Booking(String slotId, String userId, long startTime, long endTime, String status) {
        this.slotId = slotId;
        this.userId = userId;
        this.startTime = startTime;
        this.endTime = endTime;
        this.status = status;
    }

    public String getSlotId() {
        return slotId;
    }

    public String getUserId() {
        return userId;
    }

    public long getStartTime() {
        return startTime;
    }

    public long getEndTime() {
        return endTime;
    }

    public String getStatus() {
        return status;
    }
}
