#!/usr/bin/env bash

# Description:
#   Automates the compilation of the system  
# Use:
#   ./run.sh              -> Start with default sourceFloor = 1
#   ./run.sh 15           -> Start from source floor 15
#   ./run.sh 1 --test     -> Execution of mvn test before run

# Interrupt script if compilation fails
set -e


# Default sourceFloor for UserInterface
UI_ARG="1"

# Do we want to run tests before the main code?
RUN_TESTS=false

for arg in "$@"; do
    if [ "$arg" = "--test" ]; then
        RUN_TESTS=true
    else
        UI_ARG="$arg"
    fi
done

# We keep record
LOG_FILE="demo.log"
: > "$LOG_FILE"


PIDS=()

cleanup() {
    echo ""
    echo "=========================================="
    echo "End of all services..."
    echo "=========================================="
    for pid in "${PIDS[@]}"; do
        if kill -0 "$pid" 2>/dev/null; then
            kill "$pid" 2>/dev/null || true
        fi
    done
    echo "Run completed."
}

trap cleanup EXIT INT TERM


if [ "$RUN_TESTS" = true ]; then
    echo "=========================================="
    echo "0. Execution of tests (mvn test)..."
    echo "=========================================="
    mvn test
fi

echo "=========================================="
echo "1. Project Compilation (mvn compile)..."
echo "=========================================="
mvn compile -q

echo "2. Creation of Java classpath..."
case "$(uname -s)" in
    MINGW*|MSYS*|CYGWIN*)
        CP_SEP=";"
        ;;
    *)
        CP_SEP=":"
        ;;
esac

mvn dependency:build-classpath -Dmdep.outputFile=cp.tmp -q
DEPS_CP=$(cat cp.tmp)
rm -f cp.tmp
CP="target/classes${CP_SEP}${DEPS_CP}"


# 5. Start Elevators (Ports 8081-8083)

# The exit (stdout/stderr) redirects at $LOG_FILE for clean UI.
echo "=========================================="
echo "3. Start Elevators (ports 8081-8083)..."
echo "=========================================="
java -cp "$CP" gr.aueb.dmst.javengers.elevator.ElevatorApp A 8081 >> "$LOG_FILE" 2>&1 &
PIDS+=($!)

java -cp "$CP" gr.aueb.dmst.javengers.elevator.ElevatorApp B 8082 >> "$LOG_FILE" 2>&1 &
PIDS+=($!)

java -cp "$CP" gr.aueb.dmst.javengers.elevator.ElevatorApp C 8083 >> "$LOG_FILE" 2>&1 &
PIDS+=($!)

sleep 2

echo "=========================================="
echo "4. Start CentralApp (port 8080)..."
echo "=========================================="
java -cp "$CP" gr.aueb.dmst.javengers.central.CentralApp >> "$LOG_FILE" 2>&1 &
PIDS+=($!)

# Αναμονή ώστε ο HTTP server του CentralApp να είναι έτοιμος να δεχτεί αιτήματα
sleep 2

# $UI_ARG sets the sourceFloor
echo "=========================================="
echo "5. Start UserInterface (sourceFloor: $UI_ARG)..."
echo "   (Logs Record: $LOG_FILE)"
echo "=========================================="
java -cp "$CP" gr.aueb.dmst.javengers.ui.UserInterface "$UI_ARG"