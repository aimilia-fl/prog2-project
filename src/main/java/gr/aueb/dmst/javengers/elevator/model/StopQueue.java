package gr.aueb.dmst.javengers.elevator.model;

import java.util.ArrayList;

public class StopQueue {

  private final ArrayList<Stop> queue = new ArrayList<>();

  public void addStop(Stop elevStop) {
    if (elevStop == null) {
      throw new IllegalArgumentException("A stop cannot be null");
    }
    for (int i = 0; i < queue.size(); i++) {
      Stop currentStop = queue.get(i);
      if (currentStop.getTargetFloor() == elevStop.getTargetFloor()
          && currentStop.getStopType() == elevStop.getStopType()) {
        return;
      }
    }
    queue.add(elevStop);
  }

  public Stop getNextStop() {
    if (queue.size() == 0) {
      return null;
    }
    return queue.get(0);
  }

  public void removeNextStop() {
    if (queue.isEmpty()) {
      throw new IllegalStateException("You cannot remove a stop from an empty queue");
    }
    queue.remove(0);
  }

  public int getRemainingStops() {
    return queue.size();
  }

  public boolean isQueueEmpty() {
    return queue.isEmpty();
  }

  public void sortStop(int currentFloor, Direction direction) {
    if (direction == Direction.IDLE) {
      return;
    }
    if (direction == Direction.UP) {
      ArrayList<Stop> upStops = new ArrayList<>();
      ArrayList<Stop> downStops = new ArrayList<>();
      for (int k = 0; k < queue.size(); k++) {
        Stop currentStop = queue.get(k);
        if (currentStop.getTargetFloor() >= currentFloor) {
          upStops.add(currentStop);
        } else {
          downStops.add(currentStop);
        }
      }
      for (int i = 0; i < upStops.size(); i++) {
        for (int j = i + 1; j < upStops.size(); j++) {
          if (upStops.get(i).getTargetFloor() > upStops.get(j).getTargetFloor()
              || (upStops.get(i).getTargetFloor() == upStops.get(j).getTargetFloor()
                  && upStops.get(i).getStopType() == StopType.PICK_UP
                  && upStops.get(j).getStopType() == StopType.DROP_OFF)) {
            Stop temporaryStop = upStops.get(i);
            upStops.set(i, upStops.get(j));
            upStops.set(j, temporaryStop);
          }
        }
      }
      for (int i = 0; i < downStops.size(); i++) {
        for (int j = i + 1; j < downStops.size(); j++) {
          if (downStops.get(i).getTargetFloor() < downStops.get(j).getTargetFloor()
              || (downStops.get(i).getTargetFloor() == downStops.get(j).getTargetFloor()
                  && downStops.get(i).getStopType() == StopType.PICK_UP
                  && downStops.get(j).getStopType() == StopType.DROP_OFF)) {
            Stop temporaryStop = downStops.get(i);
            downStops.set(i, downStops.get(j));
            downStops.set(j, temporaryStop);
          }
        }
      }
      queue.clear();
      queue.addAll(upStops);
      queue.addAll(downStops);
    }
    if (direction == Direction.DOWN) {
      ArrayList<Stop> downStops = new ArrayList<>();
      ArrayList<Stop> upStops = new ArrayList<>();
      for (int k = 0; k < queue.size(); k++) {
        Stop currentStop = queue.get(k);
        if (currentStop.getTargetFloor() <= currentFloor) {
          downStops.add(currentStop);
        } else {
          upStops.add(currentStop);
        }
      }
      for (int i = 0; i < upStops.size(); i++) {
        for (int j = i + 1; j < upStops.size(); j++) {
          if (upStops.get(i).getTargetFloor() > upStops.get(j).getTargetFloor()
              || (upStops.get(i).getTargetFloor() == upStops.get(j).getTargetFloor()
                  && upStops.get(i).getStopType() == StopType.PICK_UP
                  && upStops.get(j).getStopType() == StopType.DROP_OFF)) {
            Stop temporaryStop = upStops.get(i);
            upStops.set(i, upStops.get(j));
            upStops.set(j, temporaryStop);
          }
        }
      }
      for (int i = 0; i < downStops.size(); i++) {
        for (int j = i + 1; j < downStops.size(); j++) {
          if (downStops.get(i).getTargetFloor() < downStops.get(j).getTargetFloor()
              || (downStops.get(i).getTargetFloor() == downStops.get(j).getTargetFloor()
                  && downStops.get(i).getStopType() == StopType.PICK_UP
                  && downStops.get(j).getStopType() == StopType.DROP_OFF)) {
            Stop temporaryStop = downStops.get(i);
            downStops.set(i, downStops.get(j));
            downStops.set(j, temporaryStop);
          }
        }
      }
      queue.clear();
      queue.addAll(downStops);
      queue.addAll(upStops);
    }
  }
}
