package gr.aueb.dmst.javengers.Evaluation.Handlers;

import com.fasterxml.jackson.databind.ObjectMapper;
import gr.aueb.dmst.javengers.Evaluation.Generator.RandomGenerator;
import gr.aueb.dmst.javengers.Evaluation.Storage.DataStorage;
import gr.aueb.dmst.javengers.common.dto.ConfigResponse;
import gr.aueb.dmst.javengers.common.dto.ElevatorResponse;
import gr.aueb.dmst.javengers.common.dto.ElevatorStatus;
import gr.aueb.dmst.javengers.common.dto.PassengerRequest;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class EvaluationClient {
  private final String CentralBaseUrl;
  private final HttpClient httpClient;
  private final ObjectMapper objectMapper;

  public EvaluationClient(String centralBaseUrl, HttpClient httpClient, ObjectMapper objectMapper) {
    this.CentralBaseUrl = centralBaseUrl;
    this.httpClient = httpClient;
    this.objectMapper = objectMapper;
  }

  public ConfigResponse getCentralConfig() throws Exception {

    HttpRequest request =
        HttpRequest.newBuilder()
            .uri(URI.create(CentralBaseUrl + "/api/v1/central/config"))
            .header("Accept", "application/json")
            .GET()
            .build();

    HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

    if (response.statusCode() == 200) {
      return objectMapper.readValue(response.body(), ConfigResponse.class);
    } else {
      throw new RuntimeException("Failed to get central config: " + response.statusCode());
    }
  }

  public ElevatorResponse sendPassengerRequest(PassengerRequest passengerRequest) throws Exception {

    String requestBody = objectMapper.writeValueAsString(passengerRequest);

    HttpRequest request =
        HttpRequest.newBuilder()
            .uri(URI.create(CentralBaseUrl + "/api/v1/central/request"))
            .header("Content-Type", "application/json")
            .POST(HttpRequest.BodyPublishers.ofString(requestBody))
            .build();

    HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

    if (response.statusCode() == 200) {
      return objectMapper.readValue(response.body(), ElevatorResponse.class);
    } else {
      throw new RuntimeException("Failed to send passenger request: " + response.statusCode());
    }
  }

  private RandomGenerator randomGenerator;

  public void setRandomGenerator(RandomGenerator randomGenerator) {
    this.randomGenerator = randomGenerator;
  }

  private DataStorage dataStorage;

  public void setDataStorage(DataStorage dataStorage) {
    this.dataStorage = dataStorage;
  }

  public void sendPassengerRequestAsync(PassengerRequest passengerRequest) {
    new Thread(
            () -> {
              long requestTimeMs = System.currentTimeMillis();
              try {
                ElevatorResponse response = sendPassengerRequest(passengerRequest);
                if (randomGenerator != null) {
                  randomGenerator.RequestSentSuccessfully();
                }
                if (dataStorage != null
                    && response != null
                    && response.getAssignedElevator() != null) {
                  dataStorage.addPendingPassenger(
                      response.getAssignedElevator(),
                      passengerRequest.getSourceFloor(),
                      passengerRequest.getDestinationFloor(),
                      requestTimeMs);
                }
              } catch (Exception e) {
                System.err.println("Failed to send passenger request: " + e.getMessage());
              }
            })
        .start();
  }

  private boolean isPolling = false;

  public void startPollingElevatorStatus() {
    if (isPolling) {
      return;
    }
    isPolling = true;

    new Thread(
            () -> {
              while (isPolling) {
                for (String elevatorId : dataStorage.getActiveElevatorIds()) {
                  try {
                    HttpRequest request =
                        HttpRequest.newBuilder()
                            .uri(
                                URI.create(
                                    CentralBaseUrl
                                        + "/api/v1/central/elevator/"
                                        + elevatorId
                                        + "/status"))
                            .header("Accept", "application/json")
                            .GET()
                            .build();

                    HttpResponse<String> response =
                        httpClient.send(request, HttpResponse.BodyHandlers.ofString());

                    if (response.statusCode()
                        == 200) { // den einai akoma sigoyros an einai swsto to status code
                      dataStorage.updateElevatorStatus(
                          objectMapper.readValue(response.body(), ElevatorStatus.class));
                    }
                  } catch (Exception e) {
                    System.err.println(
                        "Failed to poll elevator status for elevator "
                            + elevatorId
                            + ": "
                            + e.getMessage());
                  }
                }
                try {
                  Thread.sleep(300);
                } catch (InterruptedException e) {
                  break;
                }
              }
            })
        .start();
  }

  public void stopPollingElevatorStatus() {
    isPolling = false;
  }
}
