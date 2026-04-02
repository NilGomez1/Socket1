package ApacheVsNginx;

import java.io.*;
import java.net.*;

public class ClienteTest {
    public static void main(String[] args) {
        String host = "127.0.0.1";
        testServidor(host, 8081, "Apache");
        testServidor(host, 8082, "Nginx");
    }

    private static void testServidor(String host, int puerto, String serverName) {
        System.out.println("--- Probando " + serverName + " ---");
        try (Socket socket = new Socket(host, puerto);
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {
            
            // Enviar petición HTTP básica
            out.println("GET / HTTP/1.1");
            out.println("Host: " + host);
            out.println();

            String linea;
            while ((linea = in.readLine()) != null) {
                System.out.println("< " + linea);
            }
        } catch (IOException e) {
            System.out.println("Error conectando a " + serverName + ": " + e.getMessage());
        }
    }
}
