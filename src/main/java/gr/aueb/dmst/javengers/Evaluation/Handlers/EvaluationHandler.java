package gr.aueb.dmst.javengers.Evaluation.Handlers;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import gr.aueb.dmst.javengers.Evaluation.Generator.RandomGenerator;
import gr.aueb.dmst.javengers.Evaluation.MathEvaluator.MathEvaluator;
import gr.aueb.dmst.javengers.Evaluation.Storage.DataStorage;
import gr.aueb.dmst.javengers.common.dto.MetricsResponse;
import gr.aueb.dmst.javengers.common.dto.ScenarioRequest;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

public class EvaluationHandler implements HttpHandler {

  private final ObjectMapper objectMapper;
  private final MathEvaluator mathEvaluator;
  private final DataStorage dataStorage;
  private final EvaluationClient evaluationClient;
  private final RandomGenerator randomGenerator;

  public EvaluationHandler(
      ObjectMapper objectMapper,
      RandomGenerator randomGenerator,
      MathEvaluator mathEvaluator,
      DataStorage dataStorage,
      EvaluationClient evaluationClient) {
    this.objectMapper = objectMapper;
    this.randomGenerator = randomGenerator;
    this.mathEvaluator = mathEvaluator;
    this.dataStorage = dataStorage;
    this.evaluationClient = evaluationClient;
  }

  @Override
  public void handle(HttpExchange exchange) throws IOException {

    String method = exchange.getRequestMethod();
    String path = exchange.getRequestURI().getPath();

    try {
      if ("POST".equalsIgnoreCase(method) && "/api/v1/evaluation".equals(path)) {
        handleStartScenario(exchange);
      } else if ("POST".equalsIgnoreCase(method) && "/api/v1/evaluation/stop".equals(path)) {
        handleResetScenario(exchange);
      } else if ("GET".equalsIgnoreCase(method) && "/api/v1/evaluation/results".equals(path)) {
        handleGetMetrics(exchange);
      } else {
        System.err.println("Endpoint not found: " + path);
        sendResponse(exchange, 404, "Not Found");
      }
    } catch (IOException e) {
      System.err.println("Error occurred while handling request: " + e.getMessage());
      sendResponse(exchange, 500, "Internal Server Error: " + e.getMessage());
    }
  }

  private void handleStartScenario(HttpExchange exchange) throws IOException {
    byte[] requestBodyBytes = exchange.getRequestBody().readAllBytes();
    if (requestBodyBytes.length == 0) {
      sendResponse(exchange, 400, "Bad Request: Request body is empty.");
      return;
    }
    ScenarioRequest request = objectMapper.readValue(requestBodyBytes, ScenarioRequest.class);
    if (request.getTotalFloors() <= 1 || request.getDurationMinutes() <= 0) {
      sendResponse(exchange, 400, "Bad Request: Invalid totalFloors or durationMinutes.");
      return;
    }

    randomGenerator.setTotalFloors(request.getTotalFloors());
    dataStorage.startScenario(request.getPassengerTrafficScenario());
    evaluationClient.startPollingElevatorStatus();
    randomGenerator.start(request.getDurationMinutes());

    sendResponse(exchange, 200, "Evaluation scenario started successfully.");
  }

  private void handleResetScenario(HttpExchange exchange) throws IOException {
    randomGenerator.stop();
    evaluationClient.stopPollingElevatorStatus();
    dataStorage.reset();

    sendResponse(exchange, 200, "Evaluation scenario reset successfully.");
  }

  private void handleGetMetrics(HttpExchange exchange) throws IOException {
    MetricsResponse.Metrics metrics =
        mathEvaluator.evaluate(
            dataStorage.getWaitTimesSeconds(),
            dataStorage.getJourneyTimesSeconds(),
            dataStorage.getOverloadedRejections());
    MetricsResponse metricsResponse =
        new MetricsResponse(dataStorage.getScenarioId(), dataStorage.getStatus(), metrics);
    String responseJson = objectMapper.writeValueAsString(metricsResponse);
    sendResponse(exchange, 200, responseJson);
  }

  private void sendResponse(HttpExchange exchange, int statusCode, String responseText)
      throws IOException {
    byte[] responseBytes = responseText.getBytes(StandardCharsets.UTF_8);
    exchange.getResponseHeaders().add("Content-Type", "application/json");
    exchange.sendResponseHeaders(statusCode, responseBytes.length);
    try (OutputStream os = exchange.getResponseBody()) {
      os.write(responseBytes);
    }
  }
}
