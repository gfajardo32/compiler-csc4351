//Function application must match the parameter types, adn evaluates to expression of the return type.

//PASS
fun int example(int a, string b, int[2][2] c) {}
fun int main () {
    var int[][] x = {{2,2},{2,2}};
    var int y = example(1,"2",x);
    return y;
}