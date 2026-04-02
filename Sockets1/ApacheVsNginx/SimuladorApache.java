package ApacheVsNginx;

import java.io.*;
import java.net.*;

public class SimuladorApache {
    public static void main(String[] args) {
        int puerto = 8081;
        try (ServerSocket servidor = new ServerSocket(puerto)) {
            System.out.println("Simulador Apache (Hilo por Conexión) en puerto " + puerto);

            while (true) {
                Socket cliente = servidor.accept();
                // Apache tradicionalmente crea un proceso/hilo nuevo por cada petición
                new Thread(new ProcesadorPeticion(cliente)).start();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static class ProcesadorPeticion implements Runnable {
        private Socket socket;

        public ProcesadorPeticion(Socket socket) {
            this.socket = socket;
        }

        @Override
        public void run() {
            try (BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                 PrintWriter out = new PrintWriter(socket.getOutputStream(), true)) {

                String linea = in.readLine();
                if (linea != null) {
                    System.out.println("[Apache Thread-" + Thread.currentThread().getId() + "] Petición recibida.");
                    // Simulamos trabajo pesado de backend bloqueante
                    Thread.sleep(100); 
                    out.println("HTTP/1.1 200 OK");
                    out.println("Content-Type: text/plain");
                    out.println();
                    out.println("Respuesta del Simulador Apache - Bloqueante.");
                }
            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                try { socket.close(); } catch (IOException e) {}
            }
        }
    }
}
