package ServidorTickets.Solucion3;

import java.io.*;
import java.net.*;

public class ClienteSimuladorMultiple {
    public static void main(String[] args) {
        String host = "127.0.0.1";
        int puerto = 12348; // Usar con ServidorTicketSync o Atomic

        System.out.println("Iniciando simulador de múltiples peticiones...");

        // Simulamos 50 clientes conectados a la vez
        for (int i = 0; i < 50; i++) {
            int currentId = i;
            new Thread(() -> {
                try (Socket socket = new Socket(host, puerto);
                     BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {
                    
                    String ticket = in.readLine();
                    System.out.println("Cliente " + currentId + " recibió: " + ticket);

                } catch (IOException e) {
                    System.out.println("Cliente " + currentId + " falló en conexión.");
                }
            }).start();
        }
    }
}
