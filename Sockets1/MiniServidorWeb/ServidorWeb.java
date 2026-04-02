package MiniServidorWeb;

import java.io.*;
import java.net.*;
import java.nio.file.*;
import java.util.Properties;

public class ServidorWeb {
    private static int PUERTO = 8080;
    private static String DOCUMENT_ROOT = "MiniServidorWeb/www";
    private static String DEFAULT_PAGE = "index.html";

    public static void main(String[] args) {
        cargarConfiguracion();

        try (ServerSocket servidor = new ServerSocket(PUERTO)) {
            System.out.println("Mini Servidor Web arrancado en puerto " + PUERTO);
            System.out.println("Directorio base: " + DOCUMENT_ROOT);

            while (true) {
                Socket cliente = servidor.accept();
                new Thread(new HttpHandler(cliente)).start();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static void cargarConfiguracion() {
        Properties prop = new Properties();
        File configFile = new File("MiniServidorWeb/config.properties");
        if (configFile.exists()) {
            try (FileInputStream fis = new FileInputStream(configFile)) {
                prop.load(fis);
                PUERTO = Integer.parseInt(prop.getProperty("port", "8080"));
                DOCUMENT_ROOT = prop.getProperty("document_root", "MiniServidorWeb/www");
                DEFAULT_PAGE = prop.getProperty("default_page", "index.html");
            } catch (IOException e) {
                System.out.println("Error leyendo config.properties: usar por defecto.");
            }
        }
    }

    private static class HttpHandler implements Runnable {
        private Socket socket;

        public HttpHandler(Socket socket) {
            this.socket = socket;
        }

        @Override
        public void run() {
            try (BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                    OutputStream out = socket.getOutputStream();
                    PrintWriter writer = new PrintWriter(out, true)) {

                String requestLine = in.readLine();
                if (requestLine == null || requestLine.isEmpty())
                    return;

                System.out.println("Petición: " + requestLine);
                String[] partes = requestLine.split(" ");
                if (partes.length < 3 || !partes[0].equals("GET")) {
                    enviarError(writer, 400, "Bad Request");
                    return;
                }

                String path = partes[1];
                if (path.equals("/")) {
                    path = "/" + DEFAULT_PAGE;
                }

                File file = new File(DOCUMENT_ROOT + path);
                if (file.exists() && file.isFile()) {
                    enviarOkVacio(writer);
                    Files.copy(file.toPath(), out);
                    out.flush();
                } else {
                    enviarError(writer, 404, "Not Found");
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

        private void enviarOkVacio(PrintWriter writer) {
            writer.println("HTTP/1.1 200 OK");
            writer.println("Content-Type: text/html");
            writer.println("Connection: close");
            writer.println(); // Línea en blanco indispensable
        }

        private void enviarError(PrintWriter writer, int code, String msg) {
            writer.println("HTTP/1.1 " + code + " " + msg);
            writer.println("Content-Type: text/html");
            writer.println("Connection: close");
            writer.println();
            writer.println("<html><body><h1>" + code + " " + msg + "</h1></body></html>");
        }
    }
}
