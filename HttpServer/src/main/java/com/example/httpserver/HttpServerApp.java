package com.example.httpserver;

import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.concurrent.Executors;

public class HttpServerApp {

    public static final int PORT = 8081;

    public static void main(String[] args) throws IOException {
        RoomService roomService = new RoomService();
        HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);
        RoomHttpHandler roomHttpHandler = new RoomHttpHandler(roomService);
        server.createContext("/room/create", roomHttpHandler);
        server.createContext("/room/join", roomHttpHandler);
        server.createContext("/room/update", roomHttpHandler);
        server.createContext("/room/state", roomHttpHandler);
        server.setExecutor(Executors.newCachedThreadPool());
        server.start();
        System.out.println("HTTP server started on port " + PORT);
    }
}
