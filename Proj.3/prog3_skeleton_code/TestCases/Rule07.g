//For arrays without expressions, there must exist some dimensions such that the initilizer matches.

//PASS
var int[][] array = {{1,2},{1,2}};

//FAIL
var int[][] array1 = {{1,2,3},{1,2}};
var int[][] z = {{1},{1,2},{1,2,3}};