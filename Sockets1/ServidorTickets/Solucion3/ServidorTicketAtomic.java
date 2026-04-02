package ServidorTickets.Solucion3;

import java.io.*;
import java.net.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

public class ServidorTicketAtomic {
    // Variable atómica en lugar de lock explícito
    private static AtomicInteger ticket = new AtomicInteger(1);

    public static void main(String[] args) {
        int puerto = 12348;
        ExecutorService pool = Executors.newFixedThreadPool(10); 

        try (ServerSocket servidor = new ServerSocket(puerto)) {
            System.out.println("Servidor de Tickets (ThreadPool + Atomic) en puerto " + puerto);

            while (true) {
                Socket cliente = servidor.accept();
                pool.execute(new ManejadorClienteAtomic(cliente));
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static class ManejadorClienteAtomic implements Runnable {
        private Socket socket;

        public ManejadorClienteAtomic(Socket socket) {
            this.socket = socket;
        }

        @Override
        public void run() {
            try (PrintWriter out = new PrintWriter(socket.getOutputStream(), true)) {
                
                // getAndIncrement() asegura atómicidad libre de bloqueos
                int miTicket = ticket.getAndIncrement();

                out.println("SU TICKET ES: " + miTicket);
            } catch (IOException e) {
                e.printStackTrace();
            } finally {
                try { socket.close(); } catch (IOException e) {}
            }
        }
    }
}
