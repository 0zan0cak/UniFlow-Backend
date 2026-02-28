
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class UniFlowBackend {

    private static List<Task> taskList = new ArrayList<>();
    private static int idCounter = 1;

    public static void main(String[] args) {
        try {
            HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);

            server.createContext("/api/ping", new PingHandler());
            server.createContext("/api/tasks", new TaskHandler());
            server.setExecutor(null);
            server.start();
            System.out.println("UniFlow REST API Server is running on port 8080...");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    static class PingHandler implements HttpHandler {

        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String jsonResponse = "{\"status\": \"ok\", \"message\": \"UniFlow Backend is live!\"}";
            exchange.sendResponseHeaders(200, jsonResponse.length());
            OutputStream os = exchange.getResponseBody();
            os.write(jsonResponse.getBytes());
            os.close();
        }
    }

    static class TaskHandler implements HttpHandler {

        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String method = exchange.getRequestMethod();

            if ("POST".equals(method)) {
                InputStream is = exchange.getRequestBody();
                Scanner scanner = new Scanner(is).useDelimiter("\\A");
                String requestBody = scanner.hasNext() ? scanner.next() : "";
                scanner.close();

                try {
                    String course = requestBody.split("\"course\"\\s*:\\s*\"")[1].split("\"")[0];
                    String taskDetails = requestBody.split("\"taskDetails\"\\s*:\\s*\"")[1].split("\"")[0];

                    Task newTask = new Task(idCounter++, course, taskDetails);
                    taskList.add(newTask);
                    System.out.println("New Task Created: ID=" + newTask.id + " | Course=" + newTask.course);

                    String jsonResponse = "{\"status\": \"success\", \"message\": \"Task successfully added\"}";
                    exchange.sendResponseHeaders(200, jsonResponse.getBytes().length);
                    OutputStream os = exchange.getResponseBody();
                    os.write(jsonResponse.getBytes());
                    os.close();
                } catch (Exception e) {
                    String errorResponse = "{\"status\": \"error\", \"message\": \"Invalid JSON format\"}";
                    exchange.sendResponseHeaders(400, errorResponse.getBytes().length);
                    OutputStream os = exchange.getResponseBody();
                    os.write(errorResponse.getBytes());
                    os.close();
                }

            } else if ("GET".equals(method)) {
                StringBuilder jsonBuilder = new StringBuilder("[");
                for (int i = 0; i < taskList.size(); i++) {
                    jsonBuilder.append(taskList.get(i).toJson());
                    if (i < taskList.size() - 1) {
                        jsonBuilder.append(",");
                    }
                }
                jsonBuilder.append("]");

                String jsonResponse = jsonBuilder.toString();
                exchange.sendResponseHeaders(200, jsonResponse.getBytes().length);
                OutputStream os = exchange.getResponseBody();
                os.write(jsonResponse.getBytes());
                os.close();
            } else if ("DELETE".equals(method)) {
                String query = exchange.getRequestURI().getQuery();

                if (query != null && query.startsWith("id=")) {
                    try {
                        int idToDelete = Integer.parseInt(query.split("=")[1]);

                        boolean removed = taskList.removeIf(task -> task.id == idToDelete);

                        if (removed) {
                            System.out.println("Task Deleted: ID=" + idToDelete);
                            String jsonResponse = "{\"status\": \"success\", \"message\": \"Task successfully deleted\"}";
                            exchange.sendResponseHeaders(200, jsonResponse.getBytes().length);
                            OutputStream os = exchange.getResponseBody();
                            os.write(jsonResponse.getBytes());
                            os.close();
                        } else {
                            String error = "{\"status\": \"error\", \"message\": \"Task not found\"}";
                            exchange.sendResponseHeaders(404, error.getBytes().length);
                            OutputStream os = exchange.getResponseBody();
                            os.write(error.getBytes());
                            os.close();
                        }
                    } catch (NumberFormatException e) {
                        String error = "{\"status\": \"error\", \"message\": \"Invalid ID format\"}";
                        exchange.sendResponseHeaders(400, error.getBytes().length);
                        OutputStream os = exchange.getResponseBody();
                        os.write(error.getBytes());
                        os.close();
                    }
                } else {
                    String error = "{\"status\": \"error\", \"message\": \"Missing task ID (e.g., ?id=1)\"}";
                    exchange.sendResponseHeaders(400, error.getBytes().length);
                    OutputStream os = exchange.getResponseBody();
                    os.write(error.getBytes());
                    os.close();
                }
            } else {
                String error = "Only GET and POST methods are supported";
                exchange.sendResponseHeaders(405, error.getBytes().length);
                OutputStream os = exchange.getResponseBody();
                os.write(error.getBytes());
                os.close();
            }
        }
    }

    static class Task {

        int id;
        String course;
        String taskDetails;

        public Task(int id, String course, String taskDetails) {
            this.id = id;
            this.course = course;
            this.taskDetails = taskDetails;
        }

        public String toJson() {
            return String.format("{\"id\": %d, \"course\": \"%s\", \"taskDetails\": \"%s\"}", id, course, taskDetails);
        }
    }
}
