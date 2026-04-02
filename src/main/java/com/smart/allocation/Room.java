package com.smart.allocation;

import java.util.ArrayList;
import java.util.List;

public class Room {
    private String roomId;
    private int capacity;
    private int occupied;
    private String type;
    private final List<String> occupants; // student ids

    public Room(String roomId, int capacity, String type) {
        if (roomId == null || roomId.isEmpty() || capacity <= 0 || type == null || type.isEmpty()) {
            throw new IllegalArgumentException("Invalid room data");
        }
        this.roomId = roomId;
        this.capacity = capacity;
        this.type = type;
        this.occupied = 0;
        this.occupants = new ArrayList<>();
    }

    public String getRoomId() {
        return roomId;
    }

    public void setRoomId(String roomId) {
        if (roomId == null || roomId.isEmpty()) {
            throw new IllegalArgumentException("Invalid room id");
        }
        this.roomId = roomId;
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("Invalid capacity");
        }
        if (capacity < this.occupied) {
            throw new IllegalArgumentException("Capacity cannot be less than current occupied count");
        }
        this.capacity = capacity;
    }

    public int getOccupied() {
        return occupied;
    }

    public int getAvailableBeds() {
        return capacity - occupied;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        if (type == null || type.isEmpty()) {
            throw new IllegalArgumentException("Invalid room type");
        }
        this.type = type;
    }

    public List<String> getOccupants() {
        return new ArrayList<>(occupants);
    }

    boolean allocateStudent(String studentId) {
        if (getAvailableBeds() <= 0) {
            return false;
        }
        if (occupants.contains(studentId)) {
            return false;
        }
        occupants.add(studentId);
        occupied++;
        return true;
    }

    boolean deallocateStudent(String studentId) {
        if (occupants.remove(studentId)) {
            occupied--;
            return true;
        }
        return false;
    }

    @Override
    public String toString() {
        return "Room{" +
                "roomId='" + roomId + '\'' +
                ", capacity=" + capacity +
                ", occupied=" + occupied +
                ", available=" + getAvailableBeds() +
                ", type='" + type + '\'' +
                '}';
    }
}
