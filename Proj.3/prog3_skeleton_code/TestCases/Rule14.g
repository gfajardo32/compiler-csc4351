//* requires a pointer; & produces a pointer

var string* p = 100;

//PASS - dereference pointer
var string s1 = *p;

//PASS - take address
var string* p2 = &s1;

//FAIL - cannot dereference non-pointer
//var string s2 = *s1;