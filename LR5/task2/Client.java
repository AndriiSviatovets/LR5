package task2;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;

public class Client {
    private static final String SERVER_IP = "localhost";
    private static final int SERVER_PORT = 8080;

    public static void main(String[] args) {
        // Create a DatagramSocket to send and receive packets
        try (DatagramSocket clientSocket = new DatagramSocket()) {
            
            InetAddress serverAddress = InetAddress.getByName(SERVER_IP);

            // 1. Form the registration request
            // The content of the message is not so important, the server needs the packet itself to get the IP/Port
            String message = "HELLO_SERVER_REGISTER_ME";
            byte[] sendData = message.getBytes();

            DatagramPacket sendPacket = new DatagramPacket(
                    sendData, sendData.length, serverAddress, SERVER_PORT);

            System.out.println("Sending registration request to server " + SERVER_IP + ":" + SERVER_PORT);
            
            // 2. Send the packet
            clientSocket.send(sendPacket);

            // 3. Wait for a response from the server (list of clients)
            byte[] receiveBuffer = new byte[1024];
            DatagramPacket receivePacket = new DatagramPacket(receiveBuffer, receiveBuffer.length);
            
            // The thread is blocked until a response is received
            clientSocket.receive(receivePacket);

            // 4. Display the received list on the screen
            String response = new String(receivePacket.getData(), 0, receivePacket.getLength());
            System.out.println("\nReceived response from server:\n");
            System.out.println(response);
            
            // Display our own coordinates for self-check
            System.out.println("My local port, assigned by OS: " + clientSocket.getLocalPort());

        } catch (Exception e) {
            System.err.println("Error occurred while working with the client: " + e.getMessage());
        }
    }
}