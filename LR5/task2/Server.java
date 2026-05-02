package task2;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;

public class Server {
    // Listener-port
    private static final int SERVER_PORT = 8080;
    
    // Stream-safe Set for storing registered clients (IP:Port)
    private static final Set<String> registeredClients = new CopyOnWriteArraySet<>();

    public static void main(String[] args) {
        System.out.println("UDP Server running on port " + SERVER_PORT + ". Waiting for clients...");

        // Create a DatagramSocket to listen for incoming packets on the specified port
        try (DatagramSocket serverSocket = new DatagramSocket(SERVER_PORT)) {
            // Buffer for receiving incoming packets
            byte[] receiveBuffer = new byte[1024];

            while (true) {
                // 1. Get the incoming packet from a client
                DatagramPacket receivePacket = new DatagramPacket(receiveBuffer, receiveBuffer.length);
                serverSocket.receive(receivePacket);

                // 2. Extract client's IP and port from the received packet
                InetAddress clientAddress = receivePacket.getAddress();
                int clientPort = receivePacket.getPort();
                String clientCoordinates = clientAddress.getHostAddress() + ":" + clientPort;

                System.out.println("Request from client: " + clientCoordinates);

                // 3. Register the client (add to the set of registered clients)
                registeredClients.add(clientCoordinates);

                // 4. Form the response containing the list of all registered clients
                StringBuilder responseBuilder = new StringBuilder("=== List of registered clients ===\n");
                for (String client : registeredClients) {
                    responseBuilder.append("- ").append(client).append("\n");
                }
                
                byte[] sendData = responseBuilder.toString().getBytes();

                // 5. Send the response back to the client
                DatagramPacket sendPacket = new DatagramPacket(
                        sendData, sendData.length, clientAddress, clientPort);
                serverSocket.send(sendPacket);
            }
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
        }
    }
}