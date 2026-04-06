//* requires a pointer; & produces a pointer

var string* p = 100;

//PASS
var string s1 = p*;
var string* p2 = &s1;

//FAIL
var string s2 = s1*;
var int bad = &s1;