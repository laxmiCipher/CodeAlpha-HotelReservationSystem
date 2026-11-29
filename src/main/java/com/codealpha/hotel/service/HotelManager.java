package com.codealpha.hotel.service;

import com.codealpha.hotel.model.Reservation;
import com.codealpha.hotel.model.Room;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class HotelManager {
    private final List<Room> rooms = new ArrayList<>();
    private final List<Reservation> reservations = new ArrayList<>();
    private final Path dataFile = Paths.get("data/reservations.csv");

    public HotelManager() {
        rooms.add(new Room(101, "Standard (Day View)", 1500, "Ground Floor, Garden View"));
        rooms.add(new Room(102, "Standard (Day View)", 1500, "Ground Floor, Poolside"));
        rooms.add(new Room(103, "Standard (Day View)", 1500, "1st Floor, Courtyard View"));
        rooms.add(new Room(201, "Deluxe (Day View)", 3000, "2nd Floor, Ocean View"));
        rooms.add(new Room(301, "Suite (Day View)", 6000, "3rd Floor, Panoramic City View"));
        rooms.add(new Room(104, "Standard (Night View)", 1800, "Ground Floor, Neon Garden"));
        rooms.add(new Room(105, "Standard (Night View)", 1800, "1st Floor, City Lights"));
        rooms.add(new Room(202, "Deluxe (Night View)", 3500, "2nd Floor, Skyline View"));
        rooms.add(new Room(203, "Deluxe (Night View)", 3500, "2nd Floor, Rooftop Lounge Access"));
        rooms.add(new Room(302, "Sky Suite (Night View)", 7500, "Top Floor, Stargazing Deck"));
        rooms.add(new Room(401, "Presidential Penthouse", 12000, "Rooftop, Private Infinity Pool"));
        loadData();
    }

    public List<Room> getAllRooms() { return rooms; }
    public List<Reservation> getAllReservations() { return reservations; }

    public Room getRoom(int roomNumber) {
        return rooms.stream().filter(r -> r.getRoomNumber() == roomNumber).findFirst().orElse(null);
    }

    public String bookRoom(String name, String phone, int roomNumber, int nights) {
        Room room = getRoom(roomNumber);
        if (room == null) return "Room not found.";
        if (room.isBooked()) return "Room is already booked.";

        double totalCost = nights * room.getPricePerNight();
        room.setBooked(true);
        
        Reservation res = new Reservation(name, phone, roomNumber, nights, totalCost);
        reservations.add(res);
        saveData();
        return "SUCCESS:" + totalCost;
    }

    public boolean cancelReservation(int roomNumber) {
        Reservation res = reservations.stream()
                .filter(r -> r.getRoomNumber() == roomNumber)
                .findFirst().orElse(null);

        if (res != null) {
            reservations.remove(res);
            getRoom(roomNumber).setBooked(false);
            saveData();
            return true;
        }
        return false;
    }

    private void saveData() {
        try {
            Files.createDirectories(dataFile.getParent());
            List<String> lines = new ArrayList<>();
            for (Reservation r : reservations) {
                lines.add(r.getGuestName() + "," + r.getPhone() + "," + r.getRoomNumber() + "," + r.getNights() + "," + r.getTotalCost());
            }
            Files.write(dataFile, lines);
        } catch (IOException e) { System.out.println("Error saving: " + e.getMessage()); }
    }

    private void loadData() {
        if (!Files.exists(dataFile)) return;
        try {
            List<String> lines = Files.readAllLines(dataFile);
            for (String line : lines) {
                String[] p = line.split(",");
                if (p.length == 5) {
                    reservations.add(new Reservation(p[0], p[1], Integer.parseInt(p[2]), Integer.parseInt(p[3]), Double.parseDouble(p[4])));
                    Room room = getRoom(Integer.parseInt(p[2]));
                    if (room != null) room.setBooked(true);
                }
            }
        } catch (Exception e) { System.out.println("Error loading: " + e.getMessage()); }
    }
}