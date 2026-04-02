//If an array is initialized, it must be initialized with a list.

//PASS
var int [3][2] b = {{1,2}, {1,2}, {1,2}};

//FAIL
var int [2][2] t = {{1,2}, {1,2,3}};
