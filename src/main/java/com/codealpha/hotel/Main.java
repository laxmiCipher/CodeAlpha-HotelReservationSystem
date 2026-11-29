package com.codealpha.hotel;

import com.codealpha.hotel.service.ApiServer;

public class Main {
    public static void main(String[] args) throws Exception {
        // Change "web" to "src/main/webapp" based on your Eclipse project layout
        new ApiServer("src/main/webapp").start(8083);
    }
}