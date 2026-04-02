package ChatBasico;

import java.io.*;
import java.net.*;
import java.util.ArrayList;
import java.util.List;

public class ServidorChat {
    // Lista para guardar a los clientes conectados (soportará dos o más)
    private static List<ClientConnection> clientes = new ArrayList<>();

    public static void main(String[] args) {
        int puerto = 12345;
        try (ServerSocket servidor = new ServerSocket(puerto)) {
            System.out.println("Servidor de Chat iniciado en el puerto " + puerto + ".");
            System.out.println("Esperando a que se conecten dos clientes...");
            
            int id = 1;
            while (true) {
                Socket socket = servidor.accept();
                System.out.println("-> Cliente " + id + " conectado desde: " + socket.getInetAddress());
                
                ClientConnection conexion = new ClientConnection(socket, id);
                synchronized(clientes) {
                    clientes.add(conexion);
                }
                // Hilo dedicado a este cliente
                new Thread(conexion).start();
                id++;
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Clase interna que maneja cada cliente logueado
    private static class ClientConnection implements Runnable {
        private Socket socket;
        private int id;
        private PrintWriter out;

        public ClientConnection(Socket socket, int id) throws IOException {
            this.socket = socket;
            this.id = id;
            this.out = new PrintWriter(socket.getOutputStream(), true);
        }

        // Permite que otros le envíen mensajes a este cliente
        public void sendMessage(String msg) {
            out.println(msg);
        }

        @Override
        public void run() {
            try (BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {
                String mensaje;
                while ((mensaje = in.readLine()) != null) {
                    // El servidor "ve todo"
                    String msgFormateado = "Cliente " + id + ": " + mensaje;
                    System.out.println("[Interceptado por Servidor] " + msgFormateado);
                    
                    if ("FIN".equalsIgnoreCase(mensaje.trim())) {
                        System.out.println("El Cliente " + id + " se ha desconectado con FIN.");
                        break;
                    }
                    
                    // Retransmitimos el mensaje al OTRO cliente conectado
                    synchronized(clientes) {
                        for (ClientConnection c : clientes) {
                            if (c != this) {
                                c.sendMessage(msgFormateado);
                            }
                        }
                    }
                }
            } catch (IOException e) {
                System.out.println("Cliente " + id + " error: " + e.getMessage());
            } finally {
                synchronized(clientes) {
                    clientes.remove(this);
                }
                try { socket.close(); } catch (IOException e) {}
            }
        }
    }
}
