fun int f1() {
    return 42;
}

fun string f2() {
    return "hello";
}

fun int f3() {
    fun int nestedHelper() {
        return 10;
    }
    return 5;
}
