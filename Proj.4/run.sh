#!/bin/bash

SRC="src"
BIN="bin"
PROJ3="../Proj.3/prog3_skeleton_code"

LIB=$(echo src/lib/*.jar | tr ' ' ':')

rm -rf "$BIN"
mkdir -p "$BIN"

find "$SRC" -name "*.java" > sources.txt

javac -cp "$LIB:$SRC:$PROJ3" -d "$BIN" @sources.txt
compile_status=$?

rm sources.txt

if [ $compile_status -ne 0 ]; then
    echo "Compilation failed. Fix errors above."
    exit 1
fi

if [ "$#" -eq 0 ]; then
    java -cp "$LIB:$BIN:$PROJ3" Typecheck.Main Examples/test.g
else
    java -cp "$LIB:$BIN:$PROJ3" Typecheck.Main "$1"
fi