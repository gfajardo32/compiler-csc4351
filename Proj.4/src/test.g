fun int main() {
    var string filename = "data.txt";
    var string hello = "Hello, World!";
    var string readback = "";
    var int num = 0;
    var int a = 10;
    var int b = 20;
    var int sum = 0;

    printf("=== Test 1: printf int ===\n");
    printf("a = %d\n", a);
    printf("b = %d\n", b);

    printf("=== Test 2: printf string ===\n");
    printf("msg: %s\n", hello);

    printf("=== Test 3: writefile ===\n");
    writefile(filename, hello);
    printf("Wrote to file!\n");

    printf("=== Test 4: readfile ===\n");
    readfile(filename, readback);
    printf("Read: %s\n", readback);

    printf("=== Test 5: input int ===\n");
    printf("Enter a number: \n");
    input(num);
    printf("You entered: %d\n", num);

    printf("=== Test 6: input in math ===\n");
    sum = num + a;
    printf("Your number + 10 = %d\n", sum);

    return 0;
}