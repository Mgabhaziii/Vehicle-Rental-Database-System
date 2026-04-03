#!/bin/bash
# ============================================================
#  VRMS Build & Run Script
# ============================================================

MYSQL_JAR=$(ls lib/mysql-connector-j-*.jar 2>/dev/null | head -1)

if [ -z "$MYSQL_JAR" ]; then
    echo "ERROR: MySQL JDBC driver not found in lib/"
    echo "Download from: https://dev.mysql.com/downloads/connector/j/"
    echo "Place the .jar file in: phase4/lib/"
    exit 1
fi

echo "Using JDBC driver: $MYSQL_JAR"
echo "Compiling VRMS..."

mkdir -p out

# Collect all .java source files
SRC_FILES=$(find src -name "*.java" | tr '\n' ' ')

javac -cp "$MYSQL_JAR" -d out $SRC_FILES

if [ $? -ne 0 ]; then
    echo "COMPILATION FAILED."
    exit 1
fi

echo "Compilation successful. Launching VRMS..."
java -cp "out:$MYSQL_JAR" vrms.Main
