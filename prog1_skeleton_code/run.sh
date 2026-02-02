export CLASSPATH=".;bin;lib/*"

rm -rf bin/*
rm -rf Parse/antlr_build/*
rm -rf Parse/.antlr

mkdir -p bin

java -jar ./lib/antlr-4.13.2-complete.jar Parse/gLexer.g4 -o ./Parse/antlr_build

find ./Parse/antlr_build ./Parse -name "*.java" > sources.txt
javac -d bin @sources.txt
rm sources.txt

if [ "$#" -eq 0 ]; then
   java Parse.LexerDriver tests/Custom_Tests/test.g
else
   java Parse.LexerDriver $1
fi 
