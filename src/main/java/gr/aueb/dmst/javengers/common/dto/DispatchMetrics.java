package gr.aueb.dmst.javengers.common.dto;

public class DispatchMetrics {

    private String elevatorId;
    private boolean assigned;
    private double waitTimeSeconds;
    private double travelTimeSeconds;
    private int unavailableCount;

    public DispatchMetrics( String elevatorId,
                            boolean assigned,
                            double waitTimeSeconds,
                            double travelTimeSeconds,
                            int unavailableCount) {
    this.elevatorId = elevatorId;
    this.assigned = assigned;
    this.waitTimeSeconds = waitTimeSeconds;
    this.travelTimeSeconds = travelTimeSeconds;
    this.unavailableCount = unavailableCount;
  }

  public String getElevatorId(){
    return this.elevatorId;
  }

  public void setElevatorId(String elevatorId){
    this.elevatorId = elevatorId;
  }

  public boolean isAssigned(){
    return this.assigned;
  }
  public void setAssigned(boolean assigned) {
    this.assigned = assigned;
  }

  public double getWaitTimeSeconds(){
    return this.waitTimeSeconds;
  }
  public void setWaitTimeSeconds(double waitTimeSeconds){
    this.waitTimeSeconds = waitTimeSeconds;
  }
  public double getTravelTimeSeconds(){
    return this.travelTimeSeconds;
  }
  public void setTravelTimeSeconds(){
    this.travelTimeSeconds = travelTimeSeconds;
  }

  public int getUnavailableCount(){
    return this.unavailableCount;
  }
  public void setUnavailableCount(int unavailableCount){
    this.unavailableCount = unavailableCount;
  }

}