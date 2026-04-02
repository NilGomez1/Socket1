package ServidorTickets.Solucion2;

import java.io.*;
import java.net.*;

public class ServidorTicketHilos {
    private static int ticket = 1;

    public static void main(String[] args) {
        int puerto = 12347;
        try (ServerSocket servidor = new ServerSocket(puerto)) {
            System.out.println("Servidor de Tickets (Multihilo) iniciado en puerto " + puerto);

            while (true) {
                Socket cliente = servidor.accept();
                System.out.println("Cliente conectado.");

                new Thread(new ManejadorCliente(cliente)).start();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static class ManejadorCliente implements Runnable {
        private Socket socket;

        public ManejadorCliente(Socket socket) {
            this.socket = socket;
        }

        @Override
        public void run() {
            try (PrintWriter out = new PrintWriter(socket.getOutputStream(), true)) {
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                }

                // Sincronización básica para no dar el mismo ticket
                int miTicket;
                synchronized (ServidorTicketHilos.class) {
                    miTicket = ticket++;
                }

                out.println("SU TICKET ES: " + miTicket);

                BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                try {
                    in.readLine();
                } catch (IOException e) {
                    // ignoramos errores de desconexión
                }
            } catch (IOException e) {
                e.printStackTrace();
            } finally {
                try {
                    socket.close();
                } catch (IOException e) {
                }
            }
        }
    }
}
