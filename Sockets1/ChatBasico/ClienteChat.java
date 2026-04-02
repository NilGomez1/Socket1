package ChatBasico;

import java.io.*;
import java.net.*;
import java.util.Scanner;

public class ClienteChat {
    public static void main(String[] args) {
        String host = "127.0.0.1";
        int puerto = 12345;

        try (Socket socket = new Socket(host, puerto);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
             Scanner scanner = new Scanner(System.in)) {

            System.out.println("Conectado al chat grupal. Escribe 'FIN' para salir.");

            // Necesitamos un HILO EXCLUSIVO para escuchar al otro cliente mientras nosotros escribimos
            Thread listenerThread = new Thread(() -> {
                try {
                    String respuesta;
                    // Cuando el servidor retransmite algo del otro cliente, lo capturamos
                    while ((respuesta = in.readLine()) != null) {
                        System.out.println("\n[Mensaje recibido] " + respuesta);
                        System.out.print("Tu mensaje: "); // Volver a mostrar el prompt para escribir
                    }
                } catch (IOException e) {
                    System.out.println("\nSe perdió la conexión con el servidor.");
                }
            });
            listenerThread.start();

            // Bucle principal para ENVIAR nuestros propios mensajes
            while (true) {
                System.out.print("Tu mensaje: ");
                String mensaje = scanner.nextLine();
                out.println(mensaje);

                if ("FIN".equalsIgnoreCase(mensaje.trim())) {
                    break;
                }
            }
            
            // Forzar el cierre rompe el in.readLine() del listener y finaliza todo.
            socket.close(); 
            System.out.println("Conexión finalizada ordenadamente.");
            
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
