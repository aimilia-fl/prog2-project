# Smart Elevators (Destination Dispatch) — REST API Specification

- **Team:** JAVENGERS
- **API Version:** `v1`
- **Base URL (Local):** `http://localhost:8080`
- **Content-Type:** `application/json; charset=UTF-8`
- **Scale Constraints:** `2–20` elevators, `0–200` floors

---

## 1. Endpoints Overview

| Caller Subsystem | Method | Endpoint | Description |
| --- | --- | --- | --- |
| User Interface | `POST` | `/api/v1/central/requests` | Submit a passenger trip request and receive an assigned elevator |
| Central Control | `POST` | `/api/v1/elevators/{elevatorId}/stops` | Assign a new stop (`PICK_UP` or `DROP_OFF`) to an elevator |
| Central / Evaluation | `GET` | `/api/v1/elevators/{elevatorId}/status` | Retrieve real-time elevator telemetry and queue state |
| Evaluation System | `GET` | `/api/v1/central/config` | Retrieve active building and elevator configuration |
| Evaluation System | `POST` | `/api/v1/evaluation/scenarios` | Start a simulation scenario and begin metric recording |
| Evaluation System | `GET` | `/api/v1/evaluation/scenarios/{scenarioId}/metrics` | Retrieve simulation performance metrics (KPIs) |
| Evaluation System | `POST` | `/api/v1/evaluation/reset` | Reset system state and clear evaluation memory |

---

## 2. Data Types & Conventions

| Field | Type | Allowed Values / Range |
| --- | --- | --- |
| `elevatorId` | `string` | `"A"` – `"T"` (up to 20 elevators) |
| `floor` / `sourceFloor` / `destinationFloor` / `targetFloor` | `integer` | `0` – `200` (`0` = ground floor) |
| `direction` | `string` (enum) | `"UP"`, `"DOWN"`, `"IDLE"` |
| `doorState` | `string` (enum) | `"OPEN"`, `"CLOSED"`, `"OPENING"`, `"CLOSING"` |
| `operatingState` | `string` (enum) | `"NORMAL"`, `"OVERLOAD"`, `"OUT_OF_SERVICE"`, `"EMERGENCY_STOP"` |
| `stopType` | `string` (enum) | `"PICK_UP"`, `"DROP_OFF"` |
| `passengerTrafficScenario` | `string` | `"MORNING_UP_PEAK"`, `"EVENING_DOWN_PEAK"`, `"INTERFLOOR"`, `"RANDOM"` |

---

## 3. Endpoints Reference

### 3.1. Submit Passenger Request

`POST /api/v1/central/requests`

Submits a destination dispatch request for a **single passenger** (`sourceFloor != destinationFloor`, both within `0–200`).

**Request Body (`PassengerRequest`)**
```json
{
  "sourceFloor": 0,
  "destinationFloor": 5
}
```

**Response (`200 OK` — `ElevatorResponse`)**
```json
{
  "status": 200,
  "assignedElevator": "B"
}
```

**Error (`400 Bad Request`)**
```json
{
  "error": "Source and destination floors cannot be the same."
}
```

**Status Codes:** `200 OK`, `400 Bad Request`, `405 Method Not Allowed`

**Example (`curl`)**
```bash
curl -X POST http://localhost:8080/api/v1/central/requests \
  -H "Content-Type: application/json" \
  -d '{"sourceFloor": 0, "destinationFloor": 5}'
```

---

### 3.2. Assign Elevator Stop

`POST /api/v1/elevators/{elevatorId}/stops`

Adds a `PICK_UP` or `DROP_OFF` stop to the specified elevator's queue.

**Path Parameters**
- `elevatorId` (`string`, required): Elevator identifier (e.g., `B`).

**Request Body (`StopRequest`)**
```json
{
  "targetFloor": 5,
  "stopType": "DROP_OFF"
}
```

**Response (`200 OK` — `StopResponse`)**
```json
{
  "elevatorId": "B",
  "status": "ACCEPTED"
}
```

**Status Codes:** `200 OK`, `400 Bad Request`, `404 Not Found`, `405 Method Not Allowed`

**Example (`curl`)**
```bash
curl -X POST http://localhost:8080/api/v1/elevators/B/stops \
  -H "Content-Type: application/json" \
  -d '{"targetFloor": 5, "stopType": "DROP_OFF"}'
```

---

### 3.3. Get Elevator Status (Telemetry)

`GET /api/v1/elevators/{elevatorId}/status`

Returns the current floor, movement direction, door state, load, and scheduled stops of an elevator.

**Path Parameters**
- `elevatorId` (`string`, required): Elevator identifier (e.g., `B`).

**Response (`200 OK` — `ElevatorStatus`)**
```json
{
  "elevatorId": "B",
  "operatingState": "NORMAL",
  "currentFloor": 3,
  "direction": "UP",
  "doorState": "CLOSED",
  "currentWeightKg": 320.5,
  "nextStops": [5, 8]
}
```

**Status Codes:** `200 OK`, `404 Not Found`, `405 Method Not Allowed`, `500 Internal Server Error`

**Example (`curl`)**
```bash
curl http://localhost:8080/api/v1/elevators/B/status
```

---

### 3.4. Get Building Configuration

`GET /api/v1/central/config`

Returns the active building and elevator fleet configuration from the Central Control System.

**Response (`200 OK` — `ConfigResponse`)**
```json
{
  "minFloor": 0,
  "maxFloor": 19,
  "totalFloors": 20,
  "totalElevators": 4,
  "elevatorIds": ["A", "B", "C", "D"],
  "maxWeightKg": 1000.0,
  "speedFloorsPerSecond": 1.0
}
```

**Status Codes:** `200 OK`, `405 Method Not Allowed`, `500 Internal Server Error`

**Example (`curl`)**
```bash
curl http://localhost:8080/api/v1/central/config
```

---

### 3.5. Start Simulation Scenario

`POST /api/v1/evaluation/scenarios`

Starts a new evaluation scenario with the specified building parameters, traffic profile, and duration.

**Request Body (`ScenarioRequest`)**
```json
{
  "totalElevators": 4,
  "totalFloors": 20,
  "passengerTrafficScenario": "MORNING_UP_PEAK",
  "durationMinutes": 15
}
```

**Response (`202 Accepted`)**
```json
{
  "scenarioId": "sim-2026-11-28-01",
  "status": "RUNNING",
  "message": "Simulation started successfully."
}
```

**Status Codes:** `202 Accepted`, `400 Bad Request`, `405 Method Not Allowed`, `409 Conflict`

**Example (`curl`)**
```bash
curl -X POST http://localhost:8080/api/v1/evaluation/scenarios \
  -H "Content-Type: application/json" \
  -d '{"totalElevators": 4, "totalFloors": 20, "passengerTrafficScenario": "MORNING_UP_PEAK", "durationMinutes": 15}'
```

---

### 3.6. Get Scenario Metrics

`GET /api/v1/evaluation/scenarios/{scenarioId}/metrics`

Retrieves aggregated performance KPIs for a given simulation scenario.

**Path Parameters**
- `scenarioId` (`string`, required): Identifier returned by `POST /api/v1/evaluation/scenarios`.

**Response (`200 OK` — `MetricsResponse`)**
```json
{
  "scenarioId": "sim-2026-11-28-01",
  "status": "COMPLETED",
  "metrics": {
    "totalPassengersServed": 142,
    "averageWaitTimeSeconds": 12.5,
    "averageJourneyTimeSeconds": 38.0,
    "maxWaitTimeSeconds": 45.0,
    "overloadedRejections": 2
  }
}
```

**Status Codes:** `200 OK`, `404 Not Found`, `405 Method Not Allowed`

**Example (`curl`)**
```bash
curl http://localhost:8080/api/v1/evaluation/scenarios/sim-2026-11-28-01/metrics
```

---

### 3.7. Reset System State

`POST /api/v1/evaluation/reset`

Resets elevator states, clears pending queues, and wipes evaluation memory for clean consecutive test runs.

**Request Body:** None (or `{}`).

**Response (`200 OK` — `ResetResponse`)**
```json
{
  "status": "RESET",
  "message": "System state and evaluation memory cleared successfully."
}
```

**Status Codes:** `200 OK`, `405 Method Not Allowed`, `500 Internal Server Error`

**Example (`curl`)**
```bash
curl -X POST http://localhost:8080/api/v1/evaluation/reset
```

---

## 4. Standard Error Format

All `4xx` and `5xx` responses return a JSON payload with a descriptive `error` message:

```json
{
  "error": "Descriptive error message"
}
```

| Code | Meaning |
| --- | --- |
| `200 OK` | Request succeeded |
| `202 Accepted` | Asynchronous simulation scenario started |
| `400 Bad Request` | Invalid JSON, missing fields, or out-of-range values |
| `404 Not Found` | Resource (`elevatorId` or `scenarioId`) not found |
| `405 Method Not Allowed` | Unsupported HTTP method for this endpoint |
| `409 Conflict` | Another simulation scenario is already running |
| `500 Internal Server Error` | Unexpected server-side error |
