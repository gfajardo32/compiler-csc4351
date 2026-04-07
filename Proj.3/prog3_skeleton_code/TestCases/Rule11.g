//A variable and a function cannot share the same name in the same scope.

//FAIL
var int x = 0;
fun void fun1() {
    fun void x() {}
}