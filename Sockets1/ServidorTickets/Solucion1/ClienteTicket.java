package ServidorTickets.Solucion1;

import java.io.*;
import java.net.*;

public class ClienteTicket {
    public static void main(String[] args) {
        String host = "127.0.0.1";
        int puerto = 12346;

        try (Socket socket = new Socket(host, puerto)) {
            // Le damos solo 5 segundos para que responda. Si el servidor está atascado con
            // Telnet,
            // no llegará nada y saltará un error de Timeout (SocketTimeoutException)
            socket.setSoTimeout(5000);

            try (BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {
                System.out.println("Conectando al servidor...");
                String ticket = in.readLine();
                System.out.println("Respuesta del servidor: " + ticket);
            }
        } catch (SocketTimeoutException e) {
            System.out.println(
                    "¡DEMOSTRACIÓN DE BLOQUEO! Han pasado 5 segundos y el servidor no responde. ¡Está bloqueado por otro cliente (telnet)!");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
