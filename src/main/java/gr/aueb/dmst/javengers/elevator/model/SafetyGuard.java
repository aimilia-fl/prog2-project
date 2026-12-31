package gr.aueb.dmst.javengers.elevator.model;

public class SafetyGuard {
  public boolean moveElevator(Elevator elevator, Direction requestedDirection) {
    if (elevator == null || requestedDirection == null) {
      return false;
    }
    if (requestedDirection == Direction.IDLE) {
      return false;
    }
    if (elevator.getOperatingState() != OperatingState.NORMAL) {
      return false;
    }
    if (elevator.getDoorState() != DoorState.CLOSED) {
      return false;
    }
    if (elevator.getCurrentWeight() < 0
        || elevator.getCurrentWeight() > elevator.getElevatorConfig().getMaxWeight()) {
      return false;
    }
    if (requestedDirection == Direction.UP
        && elevator.getCurrentFloor() >= elevator.getElevatorConfig().getMaxFloor()) {
      return false;
    }
    if (requestedDirection == Direction.DOWN
        && elevator.getCurrentFloor() <= elevator.getElevatorConfig().getMinFloor()) {
      return false;
    }
    return true;
  }

  public boolean openDoors(Elevator elevator, StopType stopType) {
    if (elevator == null || stopType == null) {
      return false;
    }
    if (elevator.getDirection() != Direction.IDLE) {
      return false;
    }
    if (elevator.getOperatingState() == OperatingState.NORMAL) {
      return true;
    }
    if (elevator.getOperatingState() == OperatingState.OVERLOAD) {
      return stopType == StopType.DROP_OFF;
    }
    return false;
  }

  public boolean addWeight(Elevator elevator, double addedWeight) {
    if (elevator == null || addedWeight <= 0) {
      return false;
    }
    if (elevator.getOperatingState() != OperatingState.NORMAL) {
      return false;
    }
    if (elevator.getCurrentWeight() < 0) {
      return false;
    }
    double totalWeight = elevator.getCurrentWeight() + addedWeight;
    return totalWeight <= elevator.getElevatorConfig().getMaxWeight();
  }
}
