import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.Scanner;

final class CalculatorHttpServer {
  private static final int PORT = 8080;
  private static final int MAX_REQUEST_BYTES = 4096;

  private CalculatorHttpServer() {
  }

  static void start() throws IOException {
    HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);
    server.createContext("/calculate", CalculatorHttpServer::calculate);
    server.start();
  }

  private static void calculate(HttpExchange exchange) throws IOException {
    try (exchange) {
      if (!exchange.getRequestURI().getPath().equals("/calculate")) {
        respond(exchange, 404, "Маршрут не найден\n");
        return;
      }

      if (!exchange.getRequestMethod().equals("POST")) {
        exchange.getResponseHeaders().set("Allow", "POST");
        respond(exchange, 405, "Используйте POST\n");
        return;
      }

      byte[] body = exchange.getRequestBody().readNBytes(MAX_REQUEST_BYTES + 1);
      if (body.length > MAX_REQUEST_BYTES) {
        respond(exchange, 413, "Слишком длинное выражение\n");
        return;
      }

      ByteArrayOutputStream result = new ByteArrayOutputStream();
      try (Scanner scanner = new Scanner(new String(body, StandardCharsets.UTF_8));
           PrintStream output = new PrintStream(result, false, StandardCharsets.UTF_8)) {
        scanner.useLocale(Locale.ROOT);
        Main.calculate(scanner, output);
      } catch (NoSuchElementException e) {
        respond(exchange, 400, "Некорректное выражение\n");
        return;
      }

      if (result.size() == 0) {
        respond(exchange, 400, "Введите хотя бы одну операцию\n");
        return;
      }

      respond(exchange, 200, result.toString(StandardCharsets.UTF_8));
    }
  }

  private static void respond(HttpExchange exchange, int status, String message) throws IOException {
    byte[] body = message.getBytes(StandardCharsets.UTF_8);
    exchange.getResponseHeaders().set("Content-Type", "text/plain; charset=UTF-8");
    exchange.sendResponseHeaders(status, body.length);
    exchange.getResponseBody().write(body);
  }
}
