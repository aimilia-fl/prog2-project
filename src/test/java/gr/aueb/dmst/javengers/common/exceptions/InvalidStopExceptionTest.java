package gr.aueb.dmst.javengers.common.exceptions;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class InvalidStopExceptionTest {
  @Test
  public void testGetMessage() {
    InvalidStopException stopException =
        new InvalidStopException("The requested floor does not exist!");
    assertEquals("The requested floor does not exist!", stopException.getMessage());
  }
}
