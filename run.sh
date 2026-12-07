#!/bin/bash
# Hospital Management System - Run Script

set -e  # Exit on error

echo "Building Hospital Management System..."
mvn clean compile

echo ""
echo "Starting Hospital Management System..."
echo ""

mvn exec:java -Dexec.mainClass="com.hospital.Main"

# If we reach here with an error
echo ""
echo "Error running application."
echo "Make sure MySQL is running and src/main/resources/db.properties is configured correctly."