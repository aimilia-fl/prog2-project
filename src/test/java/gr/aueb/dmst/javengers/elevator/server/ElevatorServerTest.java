package gr.aueb.dmst.javengers.elevator.server;

import gr.aueb.dmst.javengers.common.dto.ElevatorStatus;
import gr.aueb.dmst.javengers.elevator.handlers.StopAdder;
import gr.aueb.dmst.javengers.elevator.model.Stop;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

public class ElevatorServerTest {

  private static final String STATUSPATH = "/api/v1/elevators/A/status";
  private static final String STOPSPATH = "/api/v1/elevators/A/stops";

  private ElevatorServer server;
  private HttpClient client = HttpClient.newHttpClient();
  private List<Stop> receivedStops;
  private Supplier<ElevatorStatus> elevatorStatusSupplier;
  private StopAdder stopAdder;

  @Before
  public void setUp() throws IOException {
    receivedStops = new ArrayList<>();
    final ElevatorStatus status = new ElevatorStatus();

    elevatorStatusSupplier =
        new Supplier<ElevatorStatus>() {

          @Override
          public ElevatorStatus get() {
            return status;
          }
        };

    stopAdder =
        new StopAdder() {

          @Override
          public void addStop(Stop stop) {
            receivedStops.add(stop);
          }
        };

    server = new ElevatorServer("A", 0, elevatorStatusSupplier, stopAdder);
    server.start();
  }

  @After
  public void tearDown() {
    server.stop();
  }

  private HttpResponse<String> sendRequest(String requestType, String path, String body)
      throws Exception {

    String url = "http://localhost:" + server.getPort() + path;

    HttpRequest request =
        HttpRequest.newBuilder()
            .uri(URI.create(url))
            .header("Content-Type", "application/json")
            .method(requestType, HttpRequest.BodyPublishers.ofString(body))
            .build();

    return client.send(request, HttpResponse.BodyHandlers.ofString());
  }

  /** Checks that the status path of the elevator returns 200. */
  @Test
  public void testStatusPath() throws Exception {

    HttpResponse<String> response = sendRequest("GET", STATUSPATH, "");

    Assert.assertEquals(200, response.statusCode());
  }

  /** Checks that a valid stop returns 200. */
  @Test
  public void testStopsPath() throws Exception {

    String body = "{\"targetFloor\": 10, \"type\":\"PICK_UP\"}";

    HttpResponse<String> response = sendRequest("POST", STOPSPATH, body);

    Assert.assertEquals(200, response.statusCode());
    Assert.assertEquals(1, receivedStops.size());
    Assert.assertEquals(10, receivedStops.get(0).getTargetFloor());
  }

  /** Checks that an unknown path returns 404. */
  @Test
  public void testUnknownPath() throws Exception {

    HttpResponse<String> response = sendRequest("GET", "/api/v1/elevators/A/abc", "");

    Assert.assertEquals(404, response.statusCode());
  }

  /** Checks that a wrong elevator Id returns 404. */
  @Test
  public void testWrongElevatorId() throws Exception {

    HttpResponse<String> response = sendRequest("GET", "/api/v1/elevators/Z/status", "");

    Assert.assertEquals(404, response.statusCode());
  }

  /** Checks that null elevator id is rejected. */
  @Test
  public void testNullElevatorIdIsRejected() throws Exception {

    try {
      ElevatorServer server = new ElevatorServer(null, 0, elevatorStatusSupplier, stopAdder);

      Assert.fail("Null value should be rejected");
    } catch (IllegalArgumentException e) {
      // Expected.
    }
  }

  /** Checks that a null status supplier is rejected. */
  @Test
  public void testNullStatusSupplierIsRejected() throws Exception {

    try {
      ElevatorServer server = new ElevatorServer("A", 0, null, stopAdder);

      Assert.fail("Null value should be rejected");
    } catch (IllegalArgumentException e) {
      // Expected.
    }
  }

  /** Checks that a null stop adder is rejected. */
  @Test
  public void testNullStopAdderIsRejected() throws Exception {

    try {
      ElevatorServer server = new ElevatorServer("A", 0, elevatorStatusSupplier, null);

      Assert.fail("Null value should be rejected");
    } catch (IllegalArgumentException e) {
      // Expected.
    }
  }
}
