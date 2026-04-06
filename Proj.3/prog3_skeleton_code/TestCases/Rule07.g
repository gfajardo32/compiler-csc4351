//For arrays without expressions, there must exist some dimensions such that the initilizer matches.

//PASS
var int[][] x = {{1,2},{1,2}};

//FAIL
var int[][] y = {{1,2,3},{1,2}};