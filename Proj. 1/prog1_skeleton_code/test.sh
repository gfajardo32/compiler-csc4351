#!/bin/bash

export CLASSPATH=".;bin;lib/*"

all_testfiles=($(find ./tests/ -type f))

testfiles=($(shuf -e "${all_testfiles[@]}" -n 10))

echo "################################################################################" > report.txt
for testfile in "${testfiles[@]}"; do
    echo "################################################################################" >> report.txt
    cat "$testfile" >> report.txt
    echo -e "\n\n" >> report.txt
    echo "$testfile" >> report.txt
    ./run.sh "$testfile" >> report.txt 2>&1
done

echo "################################################################################" > solution_report.txt
for testfile in "${testfiles[@]}"; do
    echo "################################################################################" >> solution_report.txt
    cat "$testfile" >> solution_report.txt
    echo -e "\n\n" >> solution_report.txt
    echo "$testfile" >> solution_report.txt
    ./run_solution.sh "$testfile" >> solution_report.txt 2>&1
done

diff -u report.txt solution_report.txt >> final_report.txt
