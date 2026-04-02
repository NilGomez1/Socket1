package ServidorTickets.Solucion1;

import java.io.*;
import java.net.*;

public class ServidorTicketSecuencial {
    private static int ticket = 1;

    public static void main(String[] args) {
        int puerto = 12346;
        try (ServerSocket servidor = new ServerSocket(puerto)) {
            System.out.println("Servidor de Tickets (Secuencial) iniciado en puerto " + puerto);

            while (true) {
                Socket cliente = servidor.accept();
                System.out.println("Cliente conectado. Asignando ticket...");

                PrintWriter out = new PrintWriter(cliente.getOutputStream(), true);
                BufferedReader in = new BufferedReader(new InputStreamReader(cliente.getInputStream()));

                // Entregamos el ticket inmediatamente
                out.println("SU TICKET ES: " + ticket);
                ticket++;

                try {
                    System.out.println("Esperando a que el cliente libere la conexión (ej. Telnet sigue abierto)...");
                    in.readLine(); // <-- BLOQUEO DEL SERVIDOR AQUÍ SI EL CLIENTE NO CIERRA.
                } catch (IOException e) {
                }

                cliente.close();
                System.out.println("Sesión cerrada. Servidor listo para el siguiente cliente.");
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
