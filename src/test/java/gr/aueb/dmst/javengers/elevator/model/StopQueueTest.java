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
}
