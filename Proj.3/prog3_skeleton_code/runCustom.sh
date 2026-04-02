export CLASSPATH=$CLASSPATH:$(pwd)
export CLASSPATH=$CLASSPATH:$(pwd)/bin/
export CLASSPATH=$CLASSPATH:$(pwd)/lib/*

make clean

find . -name "*.java" > sources.txt 
javac -d bin @sources.txt
rm sources.txt

if [ "$#" -eq 0 ]; then
    for file in TestCases/*; do
        [ -f "$file" ] || continue
        echo "Processing $file..."
        java Typecheck.Main "$file"
        echo
    done
else
    file="TestCases/Rule$1.g"
    
    if [ -f "$file" ]; then
        echo "Processing $file..."
        java Typecheck.Main "$file"
    else
        echo "Test file $file not found."
    fi
fi