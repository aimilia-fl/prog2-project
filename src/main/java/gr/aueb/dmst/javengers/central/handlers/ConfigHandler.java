package gr.aueb.dmst.javengers.central.handlers;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import gr.aueb.dmst.javengers.central.CentralApp;
import gr.aueb.dmst.javengers.common.dto.ConfigResponse;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Map;

/** Handles GET requests for the active central building and elevator configuration. */
public class ConfigHandler implements HttpHandler {

  private static final String EXPECTED_PATH = "/api/v1/central/config";
  private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

  private final CentralApp centralApp;

  /**
   * Creates a handler for central configuration requests.
   *
   * @param centralApp the central coordinator providing the active configuration
   * @throws IllegalArgumentException if {@code centralApp} is {@code null}
   */
  public ConfigHandler(CentralApp centralApp) {
    if (centralApp == null) {
      throw new IllegalArgumentException("CentralApp cannot be null");
    }
    this.centralApp = centralApp;
  }

  @Override
  public void handle(HttpExchange exchange) throws IOException {
    try {
      String path = exchange.getRequestURI() != null ? exchange.getRequestURI().getPath() : "";
      if (!EXPECTED_PATH.equals(path)) {
        sendError(exchange, 404, "Endpoint not found");
        return;
      }

      if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
        exchange.getResponseHeaders().set("Allow", "GET");
        sendError(exchange, 405, "Method not allowed. Please use GET");
        return;
      }

      ConfigResponse config = centralApp.getConfigResponse();
      if (config == null) {
        sendError(exchange, 503, "Configuration is not available");
        return;
      }

      if (config.getTotalElevators() <= 0 || config.getTotalFloors() <= 0) {
        sendError(exchange, 500, "Invalid system configuration");
        return;
      }

      String json = OBJECT_MAPPER.writeValueAsString(config);
      sendResponse(exchange, 200, json);
    } catch (Exception e) {
      sendError(exchange, 500, "Internal server error");
    }
  }

  private void sendError(HttpExchange exchange, int statusCode, String message) throws IOException {
    String safeMessage = (message == null || message.isBlank()) ? "Request failed" : message;
    String errorJson = OBJECT_MAPPER.writeValueAsString(Map.of("error", safeMessage));
    sendResponse(exchange, statusCode, errorJson);
  }

  private void sendResponse(HttpExchange exchange, int statusCode, String body) throws IOException {
    byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
    exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
    exchange.sendResponseHeaders(statusCode, bytes.length);
    try (OutputStream os = exchange.getResponseBody()) {
      os.write(bytes);
    }
  }
}
