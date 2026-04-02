package ServidorTickets.Solucion3;

import java.io.*;
import java.net.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ServidorTicketRepetido {
    private static int ticket = 1;

    public static void main(String[] args) {
        int puerto = 12348;
        // Pool de tamaño fijo de threads
        ExecutorService pool = Executors.newFixedThreadPool(10);

        try (ServerSocket servidor = new ServerSocket(puerto)) {
            System.out.println("Servidor de Tickets (ThreadPool + synchronized) en puerto " + puerto);

            while (true) {
                Socket cliente = servidor.accept();
                pool.execute(new ManejadorClienteSync(cliente));
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static class ManejadorClienteSync implements Runnable {
        private Socket socket;

        public ManejadorClienteSync(Socket socket) {
            this.socket = socket;
        }

        @Override
        public void run() {
            try (PrintWriter out = new PrintWriter(socket.getOutputStream(), true)) {

                int miTicket = ticket;
                try {
                    Thread.sleep(10);
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                }
                ticket++;

                out.println("SU TICKET ES: " + miTicket);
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
