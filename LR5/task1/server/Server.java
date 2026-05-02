package task1.server;

import task1.common.Result;
import task1.common.Task;

import java.io.*;
import java.net.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Server {
    private static final int PORT = 8080;
    private static final String CLASS_DIR = "received_classes/";

    public static void main(String[] args) {
        // Create directory for received class files if it doesn't exist
        new File(CLASS_DIR).mkdirs();
        
        // Thread pool to handle multiple clients concurrently
        ExecutorService threadPool = Executors.newFixedThreadPool(10);
        
        System.out.println("Server started on port " + PORT);

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            while (true) {
                Socket clientSocket = serverSocket.accept();
                threadPool.execute(new ClientHandler(clientSocket));
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static class ClientHandler implements Runnable {
        private final Socket socket;

        public ClientHandler(Socket socket) {
            this.socket = socket;
        }

        @Override
        public void run() {
            try (DataInputStream dataIn = new DataInputStream(socket.getInputStream());
                 DataOutputStream dataOut = new DataOutputStream(socket.getOutputStream())) {

                System.out.println("Client connected: " + socket.getInetAddress());

                // 1. Get the class name from the client
                String className = dataIn.readUTF();
                File classFile = new File(CLASS_DIR + className + ".class");

                // 2. Check if the class file already exists on the server
                if (classFile.exists()) {
                    dataOut.writeBoolean(true); // File exists, no need to send
                    System.out.println("Class " + className + " already exists on server.");
                } else {
                    dataOut.writeBoolean(false); // File doesn't exist, expecting bytes
                    int classSize = dataIn.readInt();
                    byte[] classData = new byte[classSize];
                    dataIn.readFully(classData);

                    try (FileOutputStream fos = new FileOutputStream(classFile)) {
                        fos.write(classData);
                    }
                    System.out.println("New class loaded: " + className);
                }

                // 3. Set up a custom class loader that can load classes from the CLASS_DIR
                URL[] urls = { new File(CLASS_DIR).toURI().toURL() };
                try (URLClassLoader urlClassLoader = new URLClassLoader(urls, this.getClass().getClassLoader());
                     // Use DynamicObjectInputStream to ensure it uses our custom class loader
                     ObjectInputStream objIn = new DynamicObjectInputStream(socket.getInputStream(), urlClassLoader);
                     ObjectOutputStream objOut = new ObjectOutputStream(socket.getOutputStream())) {

                    // 4. Get the task object from the client and execute it
                    Task<?> task = (Task<?>) objIn.readObject();
                    System.out.println("Executing task: " + className);

                    long start = System.currentTimeMillis();
                    Object resultData = task.execute();
                    long end = System.currentTimeMillis();

                    // 5. Send the result back to the client along with execution time
                    Result<?> result = new TaskResult<>(resultData, (end - start));
                    objOut.writeObject(result);
                    objOut.flush();
                }

            } catch (Exception e) {
                System.err.println("Error in client handler " + Thread.currentThread().getId() + ": " + e.getMessage());
            } finally {
                try { socket.close(); } catch (IOException ignored) {}
            }
        }
    }
}