export CLASSPATH=".;.solution;bin;lib/*"

if [ "$#" -eq 0 ]; then
   java Parse.SolutionDriver test.g
else
   java Parse.SolutionDriver $1
fi