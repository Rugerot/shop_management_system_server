package com.shop.server;

import com.shop.dao.ShopServiceImplementation;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class ServerMain {
    public static void main(String[] args) {
        try {
            // Guideline Requirement: Port range [3000-4000]
            int port = 3000;
            
            // Create the Registry on port 3000
            Registry registry = LocateRegistry.createRegistry(port);
            
            // Bind our implementation
            registry.rebind("ShopService", new ShopServiceImplementation());
            
            System.out.println("Server is running on port " + port);
            System.out.println("Hibernate is configured and ready.");
            
            // --- START ACTIVE MQ CONSUMER (The Email Listener) ---
            // This starts the background thread that listens for OTPs
            Thread emailThread = new Thread(new com.shop.util.EmailConsumer());
            emailThread.start();
            // -----------------------------------------------------
            
        } catch (Exception e) {
            // This is the part that was missing or had "..."
            System.err.println("Server failed to start: " + e.getMessage());
            e.printStackTrace();
        }
    }
}