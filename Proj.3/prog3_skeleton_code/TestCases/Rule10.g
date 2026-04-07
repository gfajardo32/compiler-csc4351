//Function declarations must check that all return statements inside the body of the function return a value with type matching the return type of the function.

//PASS
fun int fun1() {
    fun string fun2() {
        return "Passes";
    }
    return 0;
}

//FAIL
fun void badFun() {
    return 0;
}