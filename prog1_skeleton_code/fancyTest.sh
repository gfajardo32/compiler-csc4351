#!/bin/bash

export CLASSPATH=".;bin;lib/*"

REPORT="report.txt"
SOLUTION_REPORT="solution_report.txt"
FINAL_REPORT="final_report.txt"

> "$REPORT"
> "$SOLUTION_REPORT"
> "$FINAL_REPORT"

testfiles=($(find ./tests/Custom_Tests/ -type f))

for testfile in "${testfiles[@]}"; do
    echo "################################################################################" >> "$REPORT"
    echo "Input file: $testfile" >> "$REPORT"
    cat "$testfile" >> "$REPORT"
    echo -e "\n" >> "$REPORT"
    ./run.sh "$testfile" >> "$REPORT" 2>&1
done

for testfile in "${testfiles[@]}"; do
    echo "################################################################################" >> "$SOLUTION_REPORT"
    echo "Input file: $testfile" >> "$SOLUTION_REPORT"
    cat "$testfile" >> "$SOLUTION_REPORT"
    echo -e "\n" >> "$SOLUTION_REPORT"
    ./run_solution.sh "$testfile" >> "$SOLUTION_REPORT" 2>&1
done

diff -u "$REPORT" "$SOLUTION_REPORT" >> "$FINAL_REPORT"

if [ -s "$FINAL_REPORT" ]; then
    echo "Differences found! See $FINAL_REPORT"
else
    echo "All outputs match. No differences."
fi
