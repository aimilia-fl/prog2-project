package gr.aueb.dmst.javengers.elevator.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;

import org.junit.Test;

public class StopQueueTest {
  @Test
  public void testAddStop() {
    StopQueue queue = new StopQueue();
    Stop stop = new Stop(6, StopType.DROP_OFF);

    queue.addStop(stop);

    assertEquals(1, queue.getRemainingStops());
    assertEquals(stop, queue.getNextStop());
    assertFalse(queue.isQueueEmpty());
  }

  @Test
  public void testAddDuplicateStop() {
    StopQueue queue = new StopQueue();
    Stop stop1 = new Stop(6, StopType.DROP_OFF);
    Stop doublestop1 = new Stop(6, StopType.DROP_OFF);

    queue.addStop(stop1);
    queue.addStop(doublestop1);

    assertEquals(1, queue.getRemainingStops());
    assertEquals(stop1, queue.getNextStop());
  }

  @Test
  public void testAddNullStop() {
    StopQueue queue = new StopQueue();

    assertThrows(IllegalArgumentException.class, () -> queue.addStop(null));
    assertEquals(0, queue.getRemainingStops());
  }

  @Test
  public void testGetNextStop() {
    StopQueue queue = new StopQueue();

    assertNull(queue.getNextStop());
  }

  @Test
  public void testRemoveNestStop() {
    StopQueue queue = new StopQueue();

    Stop stop1 = new Stop(7, StopType.PICK_UP);
    Stop stop2 = new Stop(13, StopType.DROP_OFF);

    queue.addStop(stop1);
    queue.addStop(stop2);

    queue.removeNextStop();

    assertEquals(1, queue.getRemainingStops());
    assertEquals(stop2, queue.getNextStop());
  }

  @Test
  public void testRemoveNextStopWhenQueueIsEmtpy() {
    StopQueue queue = new StopQueue();

    assertThrows(IllegalStateException.class, () -> queue.removeNextStop());
  }

  @Test
  public void testSortStopWhenUp() {
    StopQueue queue = new StopQueue();

    Stop stop1 = new Stop(11, StopType.PICK_UP);
    Stop stop2 = new Stop(3, StopType.DROP_OFF);
    Stop stop3 = new Stop(8, StopType.PICK_UP);
    Stop stop4 = new Stop(6, StopType.DROP_OFF);

    queue.addStop(stop1);
    queue.addStop(stop2);
    queue.addStop(stop3);
    queue.addStop(stop4);

    queue.sortStop(5, Direction.UP);

    assertEquals(stop4, queue.getNextStop());
    queue.removeNextStop();

    assertEquals(stop3, queue.getNextStop());
    queue.removeNextStop();

    assertEquals(stop1, queue.getNextStop());
    queue.removeNextStop();

    assertEquals(stop2, queue.getNextStop());
  }

  @Test
  public void testSortStopWhenDown() {
    StopQueue queue = new StopQueue();

    Stop stop1 = new Stop(10, StopType.PICK_UP);
    Stop stop2 = new Stop(3, StopType.DROP_OFF);
    Stop stop3 = new Stop(1, StopType.PICK_UP);
    Stop stop4 = new Stop(6, StopType.DROP_OFF);

    queue.addStop(stop1);
    queue.addStop(stop2);
    queue.addStop(stop3);
    queue.addStop(stop4);

    queue.sortStop(7, Direction.DOWN);

    assertEquals(stop4, queue.getNextStop());
    queue.removeNextStop();

    assertEquals(stop2, queue.getNextStop());
    queue.removeNextStop();

    assertEquals(stop3, queue.getNextStop());
    queue.removeNextStop();

    assertEquals(stop1, queue.getNextStop());
  }

  @Test
  public void testSortStopWhenIdle() {
    StopQueue queue = new StopQueue();

    Stop stop1 = new Stop(15, StopType.PICK_UP);
    Stop stop2 = new Stop(2, StopType.DROP_OFF);
    Stop stop3 = new Stop(9, StopType.PICK_UP);

    queue.addStop(stop1);
    queue.addStop(stop2);
    queue.addStop(stop3);

    queue.sortStop(4, Direction.IDLE);

    assertEquals(stop1, queue.getNextStop());
    queue.removeNextStop();

    assertEquals(stop2, queue.getNextStop());
    queue.removeNextStop();

    assertEquals(stop3, queue.getNextStop());
  }
}
