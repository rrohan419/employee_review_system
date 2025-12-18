#!/bin/bash

# Build and run script for Employee Performance Management System
# This script ensures the correct Java version is used

echo "Setting Java 21..."
export JAVA_HOME=$(/usr/libexec/java_home -v 21)

echo "Java version:"
java -version

echo ""
echo "Building project..."
mvn clean install -DskipTests

if [ $? -eq 0 ]; then
    echo ""
    echo "Build successful!"
    echo "To run the application:"
    echo "  mvn spring-boot:run"
    echo ""
    echo "Or manually with Java:"
    echo "  java -jar target/employee-review-1.0.0.jar"
else
    echo ""
    echo "Build failed. Check errors above."
    exit 1
fi
