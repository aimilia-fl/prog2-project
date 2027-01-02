package gr.aueb.dmst.javengers.elevator.server;

import com.sun.net.httpserver.HttpServer;
import gr.aueb.dmst.javengers.common.dto.ElevatorStatus;
import gr.aueb.dmst.javengers.elevator.handlers.StatusHandler;
import gr.aueb.dmst.javengers.elevator.handlers.StopAdder;
import gr.aueb.dmst.javengers.elevator.handlers.StopsHandler;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.function.Supplier;

/** Http Server of one elevator. */
public final class ElevatorServer {

  private static final String BASE = "/api/v1/elevators/";
  private final HttpServer server;
  private final String elevatorId;

  /**
   * Creates the elevator server and connect the URL with its handler.
   *
   * @param elevatorId the id of the elevator
   * @param port the server port
   * @param status gives the current status of the elevator
   * @param stopAdder add a stop to the elevator
   */
  public ElevatorServer(
      String elevatorId, int port, Supplier<ElevatorStatus> status, StopAdder stopAdder)
      throws IOException {

    if (elevatorId == null) {
      throw new IllegalArgumentException("ElevatorId cannot be null");
    }

    if (status == null) {
      throw new IllegalArgumentException("ElevatorStatus cannot be null");
    }

    if (stopAdder == null) {
      throw new IllegalArgumentException("StopAdder cannot be null");
    }

    this.elevatorId = elevatorId;
    this.server = HttpServer.create(new InetSocketAddress(port), 0);

    String path = BASE + elevatorId;
    server.createContext(path + "/status", new StatusHandler(status));
    server.createContext(path + "/stops", new StopsHandler(elevatorId, stopAdder));
  }

  /** Starts the server. */
  public void start() {
    server.start();
    System.out.println("Elevator " + elevatorId + " is running on port " + getPort());
  }

  /** Stops the server. */
  public void stop() {
    server.stop(0);
  }

  /** Returns the server's port number. */
  public int getPort() {
    return server.getAddress().getPort();
  }
}
