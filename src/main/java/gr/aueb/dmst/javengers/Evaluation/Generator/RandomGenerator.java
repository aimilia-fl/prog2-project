package gr.aueb.dmst.javengers.Evaluation.Generator;

import gr.aueb.dmst.javengers.Evaluation.Handlers.EvaluationClient;
import gr.aueb.dmst.javengers.common.dto.PassengerRequest;
import java.util.Random;

public class RandomGenerator {

  private final EvaluationClient evaluationClient;
  private int totalFloors;
  private final Random random;
  private volatile boolean running;
  private long endTimeMs;
  int sourceFloor;
  int destinationFloor;

  public RandomGenerator(EvaluationClient evaluationClient, int totalFloors) {
    if (totalFloors <= 0) {
      throw new IllegalArgumentException("Total floors must be greater than 0");
    }
    this.evaluationClient = evaluationClient;
    this.totalFloors = totalFloors;
    this.random = new Random();
    this.running = false;
    this.endTimeMs = 0L;
  }

  public void setTotalFloors(int totalFloors) {
    if (totalFloors <= 0) {
      throw new IllegalArgumentException("Total floors must be greater than 0");
    }
    this.totalFloors = totalFloors;
  }

  public void start(int durationMs) {
    if (durationMs <= 0) {
      throw new IllegalArgumentException("Duration must be greater than 0");
    }
    endTimeMs = System.currentTimeMillis() + (durationMs * 60_000L);
    running = true;
    generateRequests();
  }

  public void generateRequests() {

    if (running == false || System.currentTimeMillis() >= endTimeMs) {

      running = false;
      endTimeMs = 0L;
      return;
    }

    this.sourceFloor = random.nextInt(totalFloors);
    this.destinationFloor = random.nextInt(totalFloors);
    while (destinationFloor == sourceFloor) {
      destinationFloor = random.nextInt(totalFloors);
    }

    PassengerRequest passengerRequest = new PassengerRequest(sourceFloor, destinationFloor);
    evaluationClient.sendPassengerRequestAsync(passengerRequest);
  }

  public void stop() {
    running = false;
    endTimeMs = 0L;
  }

  public void RequestSentSuccessfully() {
    if (running == true && System.currentTimeMillis() < endTimeMs) {
      generateRequests();
    } else {
      running = false;
    }
  }
}
