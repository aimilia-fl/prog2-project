package gr.aueb.dmst.javengers.common.dto;

import gr.aueb.dmst.javengers.elevator.model.Direction;
import gr.aueb.dmst.javengers.elevator.model.DoorState;
import gr.aueb.dmst.javengers.elevator.model.OperatingState;
import java.util.ArrayList;
import java.util.List;
import org.junit.Assert;
import org.junit.Test;

public class ElevatorStatusTest {
  /** Checks that the constructor and getters store and return values correctly */
  @Test
  public void elevatorStatusStoresGivenValues() {

    List<Integer> stops = new ArrayList<>();
    stops.add(3);
    stops.add(17);

    ElevatorStatus status =
        new ElevatorStatus(
            "A", OperatingState.NORMAL, 1, Direction.UP, DoorState.CLOSED, 180.0, stops);

    Assert.assertEquals("A", status.getElevatorId());
    Assert.assertEquals(OperatingState.NORMAL, status.getOperatingState());
    Assert.assertEquals(1, status.getCurrentFloor());
    Assert.assertEquals(Direction.UP, status.getDirection());
    Assert.assertEquals(DoorState.CLOSED, status.getDoorState());
    Assert.assertEquals(180.0, status.getCurrentWeight(), 0.001);
    Assert.assertEquals(stops, status.getNextStops());
  }

  /** Checks that the setters update the values correctly */
  @Test
  public void testSettersUpdateValuesCorrectly() {

    ElevatorStatus status = new ElevatorStatus();

    status.setElevatorId("C");
    status.setCurrentFloor(19);
    status.setCurrentWeight(92.0);

    Assert.assertEquals("C", status.getElevatorId());
    Assert.assertEquals(19, status.getCurrentFloor());
    Assert.assertEquals(92.0, status.getCurrentWeight(), 0.001);
  }

  /** Checks that the empty constructor sets default values */
  @Test
  public void testEmptyConstructor() {

    ElevatorStatus status = new ElevatorStatus();

    Assert.assertNull(status.getElevatorId());
    Assert.assertNull(status.getOperatingState());
    Assert.assertEquals(0, status.getCurrentFloor());
    Assert.assertNull(status.getDirection());
    Assert.assertNull(status.getDoorState());
    Assert.assertEquals(0.0, status.getCurrentWeight(), 0.001);
    Assert.assertNull(status.getNextStops());
  }

  /** Checks that the enum and list setters update the values correctly */
  @Test
  public void testEnumAndListSettersUpdateValuesCorrectly() {

    ElevatorStatus status = new ElevatorStatus();
    List<Integer> stops = new ArrayList<>();
    stops.add(7);

    status.setOperatingState(OperatingState.OVERLOAD);
    status.setDirection(Direction.DOWN);
    status.setDoorState(DoorState.OPEN);
    status.setNextStops(stops);

    Assert.assertEquals(OperatingState.OVERLOAD, status.getOperatingState());
    Assert.assertEquals(Direction.DOWN, status.getDirection());
    Assert.assertEquals(DoorState.OPEN, status.getDoorState());
    Assert.assertEquals(stops, status.getNextStops());
  }

  /** Checks that toString returns the correct elevator information */
  @Test
  public void testToString() {

    List<Integer> stops = new ArrayList<>();

    ElevatorStatus status =
        new ElevatorStatus(
            "A", OperatingState.NORMAL, 3, Direction.UP, DoorState.CLOSED, 180.0, stops);

    String result = status.toString();

    Assert.assertTrue(result.contains("ElevatorId: A"));
    Assert.assertTrue(result.contains("OperatingState: NORMAL"));
    Assert.assertTrue(result.contains("CurrentFloor: 3"));
    Assert.assertTrue(result.contains("Direction: UP"));
    Assert.assertTrue(result.contains("DoorState: CLOSED"));
    Assert.assertTrue(result.contains("CurrentWeight: 180.0"));
    Assert.assertTrue(result.contains("NextStops: []"));
  }
}
