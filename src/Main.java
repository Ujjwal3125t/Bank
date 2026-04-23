import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.*;
import java.net.InetSocketAddress;
import java.nio.file.*;

/**
 * Main.java
 * =========
 * Entry point — starts the Java HTTP server on port 8080.
 * Serves the web frontend (static files) and REST API endpoints.
 * 
 * No external frameworks — uses JDK's built-in com.sun.net.httpserver.
 */
public class Main {

    private static final int PORT = 8080;
    private static final BankSystem bankSystem = new BankSystem();

    public static void main(String[] args) throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);

        // Register the REST API handler for all /api/ routes
        BankAPIHandler apiHandler = new BankAPIHandler(bankSystem);
        server.createContext("/api/", apiHandler);

        // Serve static files (HTML, CSS, JS) from the /web directory
        server.createContext("/", new StaticFileHandler());

        server.setExecutor(null); // Default executor
        server.start();

        System.out.println("╔══════════════════════════════════════════════════════╗");
        System.out.println("║     NATIONAL DIGITAL BANK OF INDIA                  ║");
        System.out.println("║     Web Server Started Successfully!                ║");
        System.out.println("╠══════════════════════════════════════════════════════╣");
        System.out.println("║                                                      ║");
        System.out.println("║     Open your browser and go to:                     ║");
        System.out.println("║     http://localhost:" + PORT + "                          ║");
        System.out.println("║                                                      ║");
        System.out.println("║     Press Ctrl+C to stop the server.                 ║");
        System.out.println("╚══════════════════════════════════════════════════════╝");
    }

    /**
     * Serves static files from the 'web' directory.
     */
    static class StaticFileHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String requestPath = exchange.getRequestURI().getPath();

            // Default to index.html
            if (requestPath.equals("/")) {
                requestPath = "/index.html";
            }

            // Resolve relative to the 'web' directory
            // Try multiple possible locations for the web folder
            Path filePath = findWebFile(requestPath);

            if (filePath != null && Files.exists(filePath) && !Files.isDirectory(filePath)) {
                // Determine content type
                String contentType = getContentType(requestPath);
                exchange.getResponseHeaders().set("Content-Type", contentType);

                byte[] fileBytes = Files.readAllBytes(filePath);
                exchange.sendResponseHeaders(200, fileBytes.length);
                OutputStream os = exchange.getResponseBody();
                os.write(fileBytes);
                os.close();
            } else {
                // 404
                String notFound = "<html><body><h1>404 - File Not Found</h1><p>Could not find: "
                        + requestPath + "</p></body></html>";
                exchange.getResponseHeaders().set("Content-Type", "text/html");
                byte[] bytes = notFound.getBytes();
                exchange.sendResponseHeaders(404, bytes.length);
                OutputStream os = exchange.getResponseBody();
                os.write(bytes);
                os.close();
            }
        }

        private Path findWebFile(String requestPath) {
            // Try relative to working directory
            String[] searchPaths = {
                "web" + requestPath,
                "../web" + requestPath,
                "BANK/web" + requestPath
            };

            for (String sp : searchPaths) {
                Path p = Paths.get(sp);
                if (Files.exists(p)) return p;
            }

            // Also try absolute path based on user.dir
            String userDir = System.getProperty("user.dir");
            Path p = Paths.get(userDir, "web", requestPath);
            if (Files.exists(p)) return p;

            return Paths.get("web" + requestPath);
        }

        private String getContentType(String path) {
            if (path.endsWith(".html")) return "text/html; charset=UTF-8";
            if (path.endsWith(".css")) return "text/css; charset=UTF-8";
            if (path.endsWith(".js")) return "application/javascript; charset=UTF-8";
            if (path.endsWith(".json")) return "application/json; charset=UTF-8";
            if (path.endsWith(".png")) return "image/png";
            if (path.endsWith(".jpg") || path.endsWith(".jpeg")) return "image/jpeg";
            if (path.endsWith(".svg")) return "image/svg+xml";
            if (path.endsWith(".ico")) return "image/x-icon";
            return "text/plain";
        }
    }
}
