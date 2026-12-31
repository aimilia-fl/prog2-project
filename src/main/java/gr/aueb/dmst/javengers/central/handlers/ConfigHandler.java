package gr.aueb.dmst.javengers.central.handlers;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import gr.aueb.dmst.javengers.central.CentralApp;
import gr.aueb.dmst.javengers.common.dto.ConfigResponse;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

/** Handles GET requests for the central system configuration. */
public class ConfigHandler implements HttpHandler {

  private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();
  private final CentralApp centralApp;

  public ConfigHandler(CentralApp centralApp) {
    this.centralApp = centralApp;
  }

  @Override
  public void handle(HttpExchange exchange) throws IOException {
    if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
      sendResponse(exchange, 405, "{\"error\": \"Method not allowed. Use GET\"}");
      return;
    }

    ConfigResponse config = centralApp.getConfigResponse();
    String json = OBJECT_MAPPER.writeValueAsString(config);
    sendResponse(exchange, 200, json);
  }

  private void sendResponse(HttpExchange exchange, int statusCode, String body) throws IOException {
    byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
    exchange.getResponseHeaders().set("Content-Type", "application/json");
    exchange.sendResponseHeaders(statusCode, bytes.length);
    try (OutputStream os = exchange.getResponseBody()) {
      os.write(bytes);
    }
  }
}
