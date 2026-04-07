//Structs can also be initialized with a list. The list given must match the elements of myStruct.

//PASS
struct myStruct {
    int[][] x;
    int y;
}

var myStruct s = {{{1,2},{1,2}}, 1};

//FAILS
var myStruct s1 = {1,2};