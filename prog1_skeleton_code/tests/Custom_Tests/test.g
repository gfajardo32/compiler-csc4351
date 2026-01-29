typedef struct {
    int id;
    string name;
} Student;

fun main() {
    // Keywords and Identifiers [cite: 7, 8, 11]
    const var x = 10;
    const var y = 012;      // Octal [cite: 24]
    const var z = 0xA;      // Hexadecimal [cite: 25]
    
    string message = "Testing Geaux Lexer"; // String literal [cite: 26, 29]

    if (x < y && y || z) { // Operators 
        x = x * + ~z;      // Complex operator sequence 
    } else {
        return;
    }

    while (x != 0) {
        break;
    }

    // Punctuators and Struct/Union [cite: 8, 10]
    Student s;
    s.id = 1; 
    
    // Testing the => operator and miscellaneous punctuators [cite: 9, 10]
    var result = (x => y);
    int list[5] = {1, 2, 3, 4, 5}; 
    
    void* ptr = &list;
}