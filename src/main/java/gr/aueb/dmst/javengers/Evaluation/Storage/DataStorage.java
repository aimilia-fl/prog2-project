package gr.aueb.dmst.javengers.Evaluation.Storage;

import gr.aueb.dmst.javengers.common.dto.ElevatorStatus;
import gr.aueb.dmst.javengers.elevator.model.DoorState;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

public class DataStorage {

  private static class TrackedPassenger {

    final String elevatorId;
    final int sourceFloor;
    final int destinationFloor;
    final long requestTimeMs;
    Long pickupTimeMs;

    TrackedPassenger(String elevatorId, int sourceFloor, int destinationFloor, long requestTimeMs) {
      this.elevatorId = elevatorId;
      this.sourceFloor = sourceFloor;
      this.destinationFloor = destinationFloor;
      this.requestTimeMs = requestTimeMs;
      this.pickupTimeMs = null;
    }
  }

  private String scenarioId;
  private String status = "IDLE";

  private final List<TrackedPassenger> trackedPassengers = new ArrayList<>();
  private final List<Double> waitTimesSeconds = new ArrayList<>();
  private final List<Double> journeyTimesSeconds = new ArrayList<>();
  private int overloadedRejections = 0;

  public synchronized void startScenario(String scenarioId) {
    this.scenarioId = scenarioId;
    this.status = "RUNNING";
    this.trackedPassengers.clear();
    this.waitTimesSeconds.clear();
    this.journeyTimesSeconds.clear();
    this.overloadedRejections = 0;
  }

  public synchronized void finishScenario() {
    this.status = "COMPLETED";
  }

  public synchronized void reset() {
    this.scenarioId = null;
    this.status = "IDLE";
    this.trackedPassengers.clear();
    this.waitTimesSeconds.clear();
    this.journeyTimesSeconds.clear();
    this.overloadedRejections = 0;
  }

  public synchronized void addPendingPassenger(
      String elevatorId, int sourceFloor, int destinationFloor, long requestTimeMs) {
    trackedPassengers.add(
        new TrackedPassenger(elevatorId, sourceFloor, destinationFloor, requestTimeMs));
  }

  public synchronized void incrementOverloadedRejections() {
    overloadedRejections++;
  }

  public synchronized Set<String> getActiveElevatorIds() {
    Set<String> activeElevatorIds = new HashSet<>();
    for (TrackedPassenger passenger : trackedPassengers) {
      activeElevatorIds.add(passenger.elevatorId);
    }
    return activeElevatorIds;
  }

  public synchronized void updateElevatorStatus(ElevatorStatus status) {
    if (status == null || status.getDoorState() != DoorState.OPEN) {
      return;
    }

    long now = System.currentTimeMillis();
    String elevatorId = status.getElevatorId();
    int currentFloor = status.getCurrentFloor();

    Iterator<TrackedPassenger> iterator = trackedPassengers.iterator();
    while (iterator.hasNext()) {
      TrackedPassenger passenger = iterator.next();
      if (!passenger.elevatorId.equals(elevatorId)) {
        continue;
      }
      if (passenger.pickupTimeMs == null && passenger.sourceFloor == currentFloor) {
        passenger.pickupTimeMs = now;
      } else if (passenger.pickupTimeMs != null && passenger.destinationFloor == currentFloor) {
        double waitTimeSeconds = (passenger.pickupTimeMs - passenger.requestTimeMs) / 1000.0;
        double journeyTimeSeconds = (now - passenger.pickupTimeMs) / 1000.0;
        waitTimesSeconds.add(waitTimeSeconds);
        journeyTimesSeconds.add(journeyTimeSeconds);
        iterator.remove();
      }
    }
  }

  public synchronized List<Double> getWaitTimesSeconds() {
    return new ArrayList<>(waitTimesSeconds);
  }

  public synchronized List<Double> getJourneyTimesSeconds() {
    return new ArrayList<>(journeyTimesSeconds);
  }

  public synchronized int getOverloadedRejections() {
    return overloadedRejections;
  }

  public synchronized String getScenarioId() {
    return scenarioId;
  }

  public synchronized String getStatus() {
    return status;
  }
}
