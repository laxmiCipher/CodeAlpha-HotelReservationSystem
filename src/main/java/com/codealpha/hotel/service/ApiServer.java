package com.codealpha.hotel.service;

import com.codealpha.hotel.model.Reservation;
import com.codealpha.hotel.model.Room;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class ApiServer {
    private final HotelManager hotelManager;
    private final Path webRoot;

    public ApiServer(String webRootPath) {
        this.hotelManager = new HotelManager();
        this.webRoot = Paths.get(webRootPath);
    }

    public void start(int port) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/api/rooms", this::handleRooms);
        server.createContext("/api/book", this::handleBook);
        server.createContext("/api/cancel", this::handleCancel);
        server.createContext("/api/reservations", this::handleReservations);
        server.createContext("/", this::handleStatic);
        server.setExecutor(null);
        server.start();
        System.out.println("✔ Hotel Server running at  http://localhost:" + port);
    }

    private void handleRooms(HttpExchange ex) throws IOException {
        StringBuilder json = new StringBuilder("[");
        for (int i = 0; i < hotelManager.getAllRooms().size(); i++) {
            Room r = hotelManager.getAllRooms().get(i);
            json.append(String.format("{\"room\":%d, \"type\":\"%s\", \"price\":%.2f, \"location\":\"%s\", \"booked\":%b}", 
                    r.getRoomNumber(), r.getType(), r.getPricePerNight(), r.getLocation(), r.isBooked()));
            if (i < hotelManager.getAllRooms().size() - 1) json.append(",");
        }
        json.append("]");
        sendJson(ex, 200, json.toString());
    }

    private void handleReservations(HttpExchange ex) throws IOException {
        StringBuilder json = new StringBuilder("[");
        for (int i = 0; i < hotelManager.getAllReservations().size(); i++) {
            Reservation r = hotelManager.getAllReservations().get(i);
            json.append(String.format("{\"guest\":\"%s\", \"phone\":\"%s\", \"room\":%d, \"nights\":%d, \"cost\":%.2f}", 
                    r.getGuestName(), r.getPhone(), r.getRoomNumber(), r.getNights(), r.getTotalCost()));
            if (i < hotelManager.getAllReservations().size() - 1) json.append(",");
        }
        json.append("]");
        sendJson(ex, 200, json.toString());
    }

    private void handleBook(HttpExchange ex) throws IOException {
        if (!"POST".equals(ex.getRequestMethod())) { sendJson(ex, 405, "{}"); return; }
        String body = new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        String name = getVal(body, "name");
        String phone = getVal(body, "phone");
        int room = Integer.parseInt(getVal(body, "room"));
        int nights = Integer.parseInt(getVal(body, "nights"));
        
        String result = hotelManager.bookRoom(name, phone, room, nights);
        if (result.startsWith("SUCCESS")) {
            sendJson(ex, 200, "{\"message\":\"Booked successfully!\"}");
        } else {
            sendJson(ex, 400, "{\"error\":\"" + result + "\"}");
        }
    }

    private void handleCancel(HttpExchange ex) throws IOException {
        if (!"POST".equals(ex.getRequestMethod())) { sendJson(ex, 405, "{}"); return; }
        String body = new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        int room = Integer.parseInt(getVal(body, "room"));
        if (hotelManager.cancelReservation(room)) sendJson(ex, 200, "{\"message\":\"Cancelled\"}");
        else sendJson(ex, 400, "{\"error\":\"Not found\"}");
    }

    private void handleStatic(HttpExchange ex) throws IOException {
        String path = ex.getRequestURI().getPath();
        if (path.equals("/")) path = "/index.html";
        Path file = webRoot.resolve(path.substring(1)).normalize();
        if (!Files.exists(file)) { sendJson(ex, 404, "{\"error\":\"Not found\"}"); return; }
        byte[] bytes = Files.readAllBytes(file);
        String contentType = path.endsWith(".html") ? "text/html" : (path.endsWith(".css") ? "text/css" : "application/javascript");
        ex.getResponseHeaders().add("Content-Type", contentType);
        ex.sendResponseHeaders(200, bytes.length);
        try (OutputStream os = ex.getResponseBody()) { os.write(bytes); }
    }

    private void sendJson(HttpExchange ex, int code, String json) throws IOException {
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().add("Content-Type", "application/json");
        ex.sendResponseHeaders(code, bytes.length);
        try (OutputStream os = ex.getResponseBody()) { os.write(bytes); }
    }

    private String getVal(String json, String key) {
        String needle = "\"" + key + "\":\"";
        int s = json.indexOf(needle) + needle.length();
        if (s < needle.length()) {
            needle = "\"" + key + "\":";
            s = json.indexOf(needle) + needle.length();
            if (s < needle.length()) return "0";
            int e = json.indexOf("}", s);
            if (e == -1) e = json.indexOf(",", s);
            if (e == -1) e = json.length();
            return json.substring(s, e).trim();
        }
        int e = json.indexOf("\"", s);
        return json.substring(s, e);
    }
}