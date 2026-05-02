package task1.client;

import task1.common.Result;
import task1.common.Task;

import java.io.*;
import java.net.Socket;
import java.math.BigInteger;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Client {
    private static final String HOST = "localhost";
    private static final int PORT = 8080;

    public static void main(String[] args) {
        // Test with multiple tasks to see concurrent handling on the server
        ExecutorService executor = Executors.newFixedThreadPool(3);
        executor.submit(() -> sendTask(new FactorialTask(10), "FactorialTask"));
        executor.submit(() -> sendTask(new FactorialTask(20), "FactorialTask"));
        executor.submit(() -> sendTask(new FactorialTask(30), "FactorialTask"));

        executor.shutdown();
    }

    private static void sendTask(Task<BigInteger> task, String className) {
        try (Socket socket = new Socket(HOST, PORT);
             DataOutputStream dataOut = new DataOutputStream(socket.getOutputStream());
             DataInputStream dataIn = new DataInputStream(socket.getInputStream())) {

            System.out.println("Stream " + Thread.currentThread().getId() + ": Connected to server.");

            // 1. Send the class name first
            dataOut.writeUTF(className);

            // 2. Wait for server response on whether it already has the class
            boolean serverHasClass = dataIn.readBoolean();
            if (!serverHasClass) {
                System.out.println("Server asked for class file. Sending " + className + ".class...");
                sendClassFile(dataOut, className);
            } else {
                System.out.println("Class " + className + " already exists on server. No need to send.");
            }

            // 3. Send the task object
            try (ObjectOutputStream objOut = new ObjectOutputStream(socket.getOutputStream());
                 ObjectInputStream objIn = new ObjectInputStream(socket.getInputStream())) {
                 
                objOut.writeObject(task);
                objOut.flush();

                // 4. Wait for the result from the server
                @SuppressWarnings("unchecked")
                Result<BigInteger> result = (Result<BigInteger>) objIn.readObject();

                // 5. Print the result and execution time
                System.out.println("--------------------------------------------------");
                System.out.println("Stream " + Thread.currentThread().getId() + " received result:");
                System.out.println("Execution time: " + result.getExecutionTimeMs() + " ms.");
                System.out.println("Calculation result: " + result.getResultData());
                System.out.println("--------------------------------------------------");
            }

        } catch (Exception e) {
            System.err.println("Error in client thread " + Thread.currentThread().getId() + ": " + e.getMessage());
        }
    }

    // Method to send the class file to the
    private static void sendClassFile(DataOutputStream dataOut, String className) throws IOException {
        String classPath = className + ".class";
        try (InputStream classStream = Client.class.getResourceAsStream(classPath)) {
            if (classStream == null) {
                throw new IOException("Failed to find file " + classPath);
            }
            byte[] classData = classStream.readAllBytes();
            dataOut.writeInt(classData.length);
            dataOut.write(classData);
            dataOut.flush();
        }
    }
}