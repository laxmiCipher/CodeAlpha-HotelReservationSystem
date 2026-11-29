package com.codealpha.hotel.model;

public class Reservation {
    private final String guestName;
    private final String phone;
    private final int roomNumber;
    private final int nights;
    private final double totalCost;

    public Reservation(String guestName, String phone, int roomNumber, int nights, double totalCost) {
        this.guestName = guestName;
        this.phone = phone;
        this.roomNumber = roomNumber;
        this.nights = nights;
        this.totalCost = totalCost;
    }

    public String getGuestName() { return guestName; }
    public String getPhone() { return phone; }
    public int getRoomNumber() { return roomNumber; }
    public int getNights() { return nights; }
    public double getTotalCost() { return totalCost; }
}