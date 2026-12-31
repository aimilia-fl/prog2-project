package gr.aueb.dmst.javengers.elevator.model;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class SafetyGuardTest {
  @Test
  public void testMoveElevator() {
    ElevatorConfig config = new ElevatorConfig(1, 200, 2.5, 550);
    Elevator elevator = new Elevator("C", 22, config);
    Elevator maxElevator = new Elevator("D", 200, config);
    Elevator minElevator = new Elevator("A", 1, config);
    SafetyGuard safetyGuard = new SafetyGuard();

    assertTrue(safetyGuard.moveElevator(elevator, Direction.UP));
    assertTrue(safetyGuard.moveElevator(elevator, Direction.DOWN));

    assertFalse(safetyGuard.moveElevator(elevator, null));
    assertFalse(safetyGuard.moveElevator(elevator, Direction.IDLE));
    assertFalse(safetyGuard.moveElevator(null, Direction.DOWN));

    assertFalse(safetyGuard.moveElevator(maxElevator, Direction.UP));
    assertFalse(safetyGuard.moveElevator(minElevator, Direction.DOWN));
  }

  @Test
  public void testOpenDoors() {
    ElevatorConfig config = new ElevatorConfig(1, 200, 2.5, 550);
    Elevator elevator = new Elevator("C", 22, config);
    SafetyGuard safetyGuard = new SafetyGuard();

    assertTrue(safetyGuard.openDoors(elevator, StopType.PICK_UP));
    assertTrue(safetyGuard.openDoors(elevator, StopType.DROP_OFF));

    assertFalse(safetyGuard.openDoors(elevator, null));
    assertFalse(safetyGuard.openDoors(null, StopType.PICK_UP));
  }

  @Test
  public void testAddWeight() {
    ElevatorConfig config = new ElevatorConfig(1, 200, 2.5, 550);
    Elevator elevator = new Elevator("c", 22, config);
    SafetyGuard safetyGuard = new SafetyGuard();

    assertTrue(safetyGuard.addWeight(elevator, 300));
    assertTrue(safetyGuard.addWeight(elevator, 550));

    assertFalse(safetyGuard.addWeight(elevator, 0));
    assertFalse(safetyGuard.addWeight(elevator, 650));
    assertFalse(safetyGuard.addWeight(elevator, -200));
    assertFalse(safetyGuard.addWeight(null, 150));
  }
}
