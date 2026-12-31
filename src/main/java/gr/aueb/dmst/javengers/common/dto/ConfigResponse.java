package gr.aueb.dmst.javengers.common.dto;

import java.util.List;

public class ConfigResponse {
  private int minFloor;
  private int maxFloor;
  private int totalFloors;
  private int totalElevators;
  private List<String> elevatorIds;
  private double maxWeightKg;
  private double speedFloorsPerSecond;

  public ConfigResponse() {}

  public ConfigResponse(
      int minFloor,
      int maxFloor,
      int totalFloors,
      int totalElevators,
      List<String> elevatorIds,
      double maxWeightKg,
      double speedFloorsPerSecond) {
    this.minFloor = minFloor;
    this.maxFloor = maxFloor;
    this.totalFloors = totalFloors;
    this.totalElevators = totalElevators;
    this.elevatorIds = elevatorIds;
    this.maxWeightKg = maxWeightKg;
    this.speedFloorsPerSecond = speedFloorsPerSecond;
  }

  public int getMinFloor() {
    return minFloor;
  }

  public void setMinFloor(int minFloor) {
    this.minFloor = minFloor;
  }

  public int getMaxFloor() {
    return maxFloor;
  }

  public void setMaxFloor(int maxFloor) {
    this.maxFloor = maxFloor;
  }

  public int getTotalFloors() {
    return totalFloors;
  }

  public void setTotalFloors(int totalFloors) {
    this.totalFloors = totalFloors;
  }

  public int getTotalElevators() {
    return totalElevators;
  }

  public void setTotalElevators(int totalElevators) {
    this.totalElevators = totalElevators;
  }

  public List<String> getElevatorIds() {
    return elevatorIds;
  }

  public void setElevatorIds(List<String> elevatorIds) {
    this.elevatorIds = elevatorIds;
  }

  public double getMaxWeightKg() {
    return maxWeightKg;
  }

  public void setMaxWeightKg(double maxWeightKg) {
    this.maxWeightKg = maxWeightKg;
  }

  public double getSpeedFloorsPerSecond() {
    return speedFloorsPerSecond;
  }

  public void setSpeedFloorsPerSecond(double speedFloorsPerSecond) {
    this.speedFloorsPerSecond = speedFloorsPerSecond;
  }
}
