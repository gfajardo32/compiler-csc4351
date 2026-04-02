//Unions can be assigned to any value that type checks with one of it's members.

union myUnion {
    int[][] x;
    int y;
}

//PASS
var myUnion u1 = 5;
var myUnion u2 = {{1,2}, {3,4}};

//FAIL
var myUnion u3 = {{{1,2}, {3,4}}, 1};