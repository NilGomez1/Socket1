package ApacheVsNginx;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.*;
import java.util.Iterator;
import java.util.Set;

public class SimuladorNginx {
    public static void main(String[] args) {
        int puerto = 8082;
        try (Selector selector = Selector.open();
             ServerSocketChannel serverSocket = ServerSocketChannel.open()) {

            serverSocket.bind(new InetSocketAddress(puerto));
            // Configurar servidor como no bloqueante
            serverSocket.configureBlocking(false);
            serverSocket.register(selector, SelectionKey.OP_ACCEPT);

            System.out.println("Simulador Nginx (Event-Driven / NIO) en puerto " + puerto);

            while (true) {
                selector.select();
                Set<SelectionKey> selectedKeys = selector.selectedKeys();
                Iterator<SelectionKey> iter = selectedKeys.iterator();

                while (iter.hasNext()) {
                    SelectionKey key = iter.next();

                    if (key.isAcceptable()) {
                        SocketChannel client = serverSocket.accept();
                        client.configureBlocking(false);
                        // Registrar para lectura
                        client.register(selector, SelectionKey.OP_READ);
                        System.out.println("[Nginx NIO] Nueva conexión aceptada.");
                    } else if (key.isReadable()) {
                        SocketChannel client = (SocketChannel) key.channel();
                        ByteBuffer buffer = ByteBuffer.allocate(1024);
                        int bytesRead = client.read(buffer);

                        if (bytesRead == -1) {
                            client.close();
                        } else {
                            // Responder a la lectura de manera asíncrona
                            String response = "HTTP/1.1 200 OK\r\nContent-Type: text/plain\r\n\r\nRespuesta del Simulador Nginx - No Bloqueante.";
                            client.write(ByteBuffer.wrap(response.getBytes()));
                            client.close(); // Cerramos emulando stateless HTTP
                        }
                    }
                    iter.remove();
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
