//Unions are not initialized with a list. They must be initialized
//with a value that type checks with one of its members.

union myUnion {
    int[][] x;
    int y;
}

//PASS
var myUnion u1 = 10;
var myUnion u2 = {{1,2}, {3,4}};

//FAIL
var myUnion u3 = {{{1,2}, {3,4}}, 1};
var myUnion u4 = {1,2};
var myUnion u5 = {{{1,2}}, {{3,4}}};