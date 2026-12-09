# Next Lifts - Smart Elevator System

## Maven Wrapper

Use the project Maven Wrapper instead of relying on a system Maven installation.

On Windows:

```powershell
.\mvnw.cmd clean verify
```

On Linux/macOS:

```bash
./mvnw clean verify
```

The wrapper uses Maven 3.9.11 and downloads it automatically on first use.

**Team Name:** Javengers

**Team Members:**

- **Κωνσταντίνος Αλεξόπουλος :** Project Manager, API Developer, Build, CI & Integration Lead, Testing Engineer

- **Ιωάννης Βασταρδής:** Back-end Developer, API Developer, Testing Engineer

- **Ανδριάνα Βόγλη:** Elevator System Developer, Presentation Designer, Testing Engineer

- **Στέφανος Μουράτογλου:** Back-end Developer, UI Developer , Testing Engineer

- **Κυριάκος Σπανάκης:** Project Manager, Evaluation Engineer, Testing Engineer

- **Μενέλαος-Γεώργιος Τσίτας:** UI Developer, Testing Engineer

- **Αιμιλία Φλωρά:** Evaluation Engineer, Build, CI & Integration Lead, Testing Engineer

- **Δήμητρα Ναυπλιώτου:** Elevator System Developer, Presentation Designer, Testing Engineer

## Project Tree




```
Elevator_BackEnd
├─ .mailmap
├─ .mvn
│  ├─ jvm.config
│  └─ wrapper
│     └─ maven-wrapper.properties
├─ config
│  └─ checkstyle
│     └─ checkstyle.xml
├─ docs
│  ├─ API.md
│  └─ documentation.md
├─ LICENSE
├─ mvnw
├─ mvnw.cmd
├─ pom.xml
├─ README.md
├─ run.sh
└─ src
   ├─ main
   │  └─ java
   │     └─ gr
   │        └─ aueb
   │           └─ dmst
   │              └─ javengers
   │                 ├─ central
   │                 │  ├─ CentralApp.java
   │                 │  ├─ dispatch
   │                 │  │  ├─ DispatchAlgorithm.java
   │                 │  │  ├─ DispatchStrategy.java
   │                 │  │  └─ WeightGenerator.java
   │                 │  └─ handlers
   │                 │     ├─ RequestHandler.java
   │                 │     └─ StatusHandler.java
   │                 ├─ common
   │                 │  ├─ dto
   │                 │  │  ├─ ConfigResponse.java
   │                 │  │  ├─ DispatchMetrics.java
   │                 │  │  ├─ ElevatorResponse.java
   │                 │  │  ├─ ElevatorStatus.java
   │                 │  │  ├─ MetricsResponse.java
   │                 │  │  ├─ PassengerRequest.java
   │                 │  │  ├─ ResetResponse.java
   │                 │  │  ├─ ScenarioRequest.java
   │                 │  │  ├─ StopRequest.java
   │                 │  │  └─ StopResponse.java
   │                 │  └─ exceptions
   │                 │     ├─ BadRequestException.java
   │                 │     ├─ InvalidMethodException.java
   │                 │     ├─ InvalidStopException.java
   │                 │     └─ MissingSourceFloorException.java
   │                 ├─ elevator
   │                 │  ├─ ElevatorApp.java
   │                 │  ├─ handlers
   │                 │  │  ├─ StatusHandler.java
   │                 │  │  ├─ StopAdder.java
   │                 │  │  └─ StopsHandler.java
   │                 │  ├─ model
   │                 │  │  ├─ Direction.java
   │                 │  │  ├─ DoorState.java
   │                 │  │  ├─ Elevator.java
   │                 │  │  ├─ ElevatorConfig.java
   │                 │  │  ├─ OperatingState.java
   │                 │  │  ├─ Stop.java
   │                 │  │  ├─ StopQueue.java
   │                 │  │  └─ StopType.java
   │                 │  └─ server
   │                 │     └─ ElevatorServer.java
   │                 ├─ Evaluation
   │                 │  ├─ EvaluationMain.java
   │                 │  ├─ Generator
   │                 │  │  └─ RandomGenerator.java
   │                 │  ├─ MathEvaluator
   │                 │  │  └─ MathEvaluator.java
   │                 │  └─ Storage
   │                 │     └─ DataStorage.java
   │                 └─ ui
   │                    └─ UserInterface.java
   └─ test
      └─ java
         └─ gr
            └─ aueb
               └─ dmst
                  └─ javengers
                     ├─ central
                     │  ├─ handlers
                     │  │  ├─ TestRequestHandler.java
                     │  │  └─ TestStatusHandler.java
                     │  └─ TestCentralApp.java
                     ├─ common
                     │  └─ exceptions
                     │     └─ InvalidStopExceptionTest.java
                     ├─ elevator
                     │  ├─ handlers
                     │  │  ├─ StatusHandlerTest.java
                     │  │  └─ StopsHandlerTest.java
                     │  └─ model
                     │     ├─ ElevatorConfigTest.java
                     │     ├─ ElevatorTest.java
                     │     └─ StopTest.java
                     ├─ Evaluation
                     │  └─ MathEvaluator
                     │     └─ MathEvaluatorTest.java
                     └─ ui
                        └─ TestUserInterface.java

```
```
Elevator_BackEnd
├─ .mailmap
├─ .mvn
│  ├─ jvm.config
│  └─ wrapper
│     └─ maven-wrapper.properties
├─ config
│  └─ checkstyle
│     └─ checkstyle.xml
├─ docs
│  ├─ API.md
│  └─ documentation.md
├─ LICENSE
├─ mvnw
├─ mvnw.cmd
├─ pom.xml
├─ README.md
├─ run.sh
└─ src
   ├─ main
   │  └─ java
   │     └─ gr
   │        └─ aueb
   │           └─ dmst
   │              └─ javengers
   │                 ├─ central
   │                 │  ├─ CentralApp.java
   │                 │  ├─ dispatch
   │                 │  │  ├─ DispatchAlgorithm.java
   │                 │  │  ├─ DispatchStrategy.java
   │                 │  │  └─ WeightGenerator.java
   │                 │  └─ handlers
   │                 │     ├─ RequestHandler.java
   │                 │     └─ StatusHandler.java
   │                 ├─ common
   │                 │  ├─ dto
   │                 │  │  ├─ ConfigResponse.java
   │                 │  │  ├─ DispatchMetrics.java
   │                 │  │  ├─ ElevatorResponse.java
   │                 │  │  ├─ ElevatorStatus.java
   │                 │  │  ├─ MetricsResponse.java
   │                 │  │  ├─ PassengerRequest.java
   │                 │  │  ├─ ResetResponse.java
   │                 │  │  ├─ ScenarioRequest.java
   │                 │  │  ├─ StopRequest.java
   │                 │  │  └─ StopResponse.java
   │                 │  └─ exceptions
   │                 │     ├─ BadRequestException.java
   │                 │     ├─ InvalidMethodException.java
   │                 │     ├─ InvalidStopException.java
   │                 │     └─ MissingSourceFloorException.java
   │                 ├─ elevator
   │                 │  ├─ ElevatorApp.java
   │                 │  ├─ handlers
   │                 │  │  ├─ StatusHandler.java
   │                 │  │  ├─ StopAdder.java
   │                 │  │  └─ StopsHandler.java
   │                 │  ├─ model
   │                 │  │  ├─ Direction.java
   │                 │  │  ├─ DoorState.java
   │                 │  │  ├─ Elevator.java
   │                 │  │  ├─ ElevatorConfig.java
   │                 │  │  ├─ OperatingState.java
   │                 │  │  ├─ Stop.java
   │                 │  │  ├─ StopQueue.java
   │                 │  │  └─ StopType.java
   │                 │  └─ server
   │                 │     └─ ElevatorServer.java
   │                 ├─ Evaluation
   │                 │  ├─ EvaluationMain.java
   │                 │  ├─ Generator
   │                 │  │  └─ RandomGenerator.java
   │                 │  ├─ MathEvaluator
   │                 │  │  └─ MathEvaluator.java
   │                 │  └─ Storage
   │                 │     └─ DataStorage.java
   │                 └─ ui
   │                    └─ UserInterface.java
   └─ test
      └─ java
         └─ gr
            └─ aueb
               └─ dmst
                  └─ javengers
                     ├─ central
                     │  ├─ handlers
                     │  │  ├─ TestRequestHandler.java
                     │  │  └─ TestStatusHandler.java
                     │  └─ TestCentralApp.java
                     ├─ common
                     │  └─ exceptions
                     │     └─ InvalidStopExceptionTest.java
                     ├─ elevator
                     │  ├─ handlers
                     │  │  ├─ StatusHandlerTest.java
                     │  │  └─ StopsHandlerTest.java
                     │  └─ model
                     │     ├─ ElevatorConfigTest.java
                     │     ├─ ElevatorTest.java
                     │     └─ StopTest.java
                     ├─ Evaluation
                     │  └─ MathEvaluator
                     │     └─ MathEvaluatorTest.java
                     └─ ui
                        └─ TestUserInterface.java

```