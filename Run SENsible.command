#!/bin/bash
# Double-click this file (macOS) to compile and open SENsible.
cd "$(dirname "$0")" || exit 1
echo "Compiling SENsible..."
if javac -d build src/*.java; then
    echo "Starting SENsible. Log in with demo / demo123 (student) or admin / admin123."
    java -cp build Main --gui
else
    echo "Compile failed. Make sure Java (JDK 17 or newer) is installed."
    read -r -p "Press Enter to close."
fi
