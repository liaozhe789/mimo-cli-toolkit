#!/bin/bash
# MiMo CLI Shell Script for Linux/macOS
# Usage: ./run.sh "Your prompt text here"

echo "MiMo CLI Toolkit - Unix Launcher"
echo "================================="

# Check if Maven is installed
if ! command -v mvn &> /dev/null; then
    echo "Error: Maven is not installed or not in PATH."
    echo "Please install Maven from https://maven.apache.org/"
    exit 1
fi

# Check if Java is installed
if ! command -v java &> /dev/null; then
    echo "Error: Java is not installed or not in PATH."
    echo "Please install Java 11 or higher."
    exit 1
fi

# Check Java version
JAVA_VERSION=$(java -version 2>&1 | head -1 | cut -d'"' -f2 | cut -d'.' -f1)
if [ "$JAVA_VERSION" -lt 11 ]; then
    echo "Error: Java 11 or higher is required. Found version: $JAVA_VERSION"
    exit 1
fi

# Build the project if target doesn't exist
if [ ! -f "target/mimo-cli-1.0.0.jar" ]; then
    echo "Building project..."
    mvn clean package -q
    if [ $? -ne 0 ]; then
        echo "Error: Build failed."
        exit 1
    fi
    echo "Build completed successfully."
fi

# Check if API key is set
if [ -z "$MIMO_API_KEY" ]; then
    echo "WARNING: MIMO_API_KEY environment variable is not set."
    echo "The CLI will run in mock mode (no real API calls)."
    echo ""
    echo "To set the API key:"
    echo "  export MIMO_API_KEY=your_api_key_here"
    echo ""
fi

# Run the application with provided arguments
echo ""
echo "Running MiMo CLI..."
echo "================================="
java -jar target/mimo-cli-1.0.0.jar "$@"

# Check exit code
EXIT_CODE=$?
if [ $EXIT_CODE -ne 0 ]; then
    echo ""
    echo "Application exited with error code: $EXIT_CODE"
    exit $EXIT_CODE
fi