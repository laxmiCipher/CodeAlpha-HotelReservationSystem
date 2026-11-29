package com.codealpha.hotel.model;

public class Room {
    private final int roomNumber;
    private final String type;
    private final double pricePerNight;
    private final String location; // ADDED: Specific location
    private boolean isBooked;

    public Room(int roomNumber, String type, double pricePerNight, String location) {
        this.roomNumber = roomNumber;
        this.type = type;
        this.pricePerNight = pricePerNight;
        this.location = location;
        this.isBooked = false;
    }

    public int getRoomNumber() { return roomNumber; }
    public String getType() { return type; }
    public double getPricePerNight() { return pricePerNight; }
    public String getLocation() { return location; } // ADDED
    public boolean isBooked() { return isBooked; }
    public void setBooked(boolean booked) { isBooked = booked; }
}