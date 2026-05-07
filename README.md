# Geaux Compiler

A full compiler for **Geaux**, a statically-typed, C-like language built from scratch in Java across four incremental projects. The compiler takes a `.g` source file and produces an executable via a hand-built pipeline:

```
Source (.g)  →  Lexer  →  Parser / AST  →  Type Checker  →  Code Generator  →  C  →  gcc  →  Binary
```

**Course:** CSC 4351 – Compiler Construction  
**Language:** Java  
**Target output:** Valid C, compiled with gcc

---

## Language Features

Geaux supports a practical subset of imperative programming:

- Primitive types: `int`, `string`
- Dynamic integer arrays (`int[]`) with automatic bounds-based resizing
- Functions with parameters and return values
- Nested function declarations
- Variable shadowing across lexical scopes
- Control flow: `if`/`else`, `while`
- Built-in I/O: `printf`, `readfromfile`, `writetofile`, `input`

Example Geaux program:

```geaux
fun int main() {
    var int x = 10;
    var int y = 5;
    var int z = 0;

    z = x + y;
    printf("Sum: %d\n", z);

    if (z < 11) {
        printf("not greater\n");
    } else {
        printf("greater\n");
    }
    return 0;
}
```

---

## Project Breakdown

### Project 1 — Lexer
Built a lexer using **ANTLR 4** that tokenizes Geaux source files into a token stream. Handles keywords, identifiers, integer and string literals, operators, and comments. Produces output compatible with the downstream parser.

### Project 2 — Parser & AST Builder
Implemented a recursive-descent parser that consumes the token stream and produces an **Abstract Syntax Tree (AST)**. Each language construct (declarations, expressions, statements, function bodies) maps to a typed AST node class in the `Absyn` package.

### Project 3 — Type Checker
Wrote a semantic analysis pass over the AST. The type checker:
- Enforces type compatibility for assignments, binary operations, and function calls
- Resolves variable and function references using a scoped symbol table
- Rejects ill-typed programs with descriptive errors before any code is generated

### Project 4 — Code Generator
Compiled the AST down to executable C code through a three-pass backend:

**RenamingPass** — Walks the AST and assigns every variable a globally unique name (e.g., `x_0`, `x_1`) to prevent name clashes when all variables are later declared as C globals.

**LoweringPass** — Lowers the AST into a **GOTO Intermediate Representation (IR)**. Key transformations include:
- Lifting nested functions to the top level with forward declarations
- Converting `if`/`while` into conditional jumps and labels
- Detecting and emitting built-in calls (`printf`, `readfromfile`, `writetofile`)
- Emitting `ArrayAlloc` / `ArrayStore` / `ArrayLoad` IR nodes for dynamic array operations

**Emitter** — Walks the IR and outputs valid C code, including:
- Global variable declarations (all variables live at global scope)
- Function prototypes for forward references
- `realloc`-based dynamic array resizing with out-of-bounds detection
- File I/O using `fopen`/`fclose`/`fgets`/`fputs`

---

## Repository Structure

```
CSC4351/
├── Proj. 1/          # Lexer (ANTLR grammar + driver)
├── Proj. 2/          # Parser and AST node definitions
├── Proj.3/           # Type checker
└── Proj.4/           # Code generator
    ├── Examples/     # Sample .g programs
    └── src/
        ├── CodeGen/
        │   ├── ir.java           # GOTO IR node definitions
        │   ├── Visitor.java      # Visitor interface
        │   ├── RenamingPass.java # Unique variable naming
        │   ├── LoweringPass.java # AST → GOTO IR
        │   ├── Emitter.java      # IR → C code
        │   └── Main.java         # Pipeline entry point
        ├── lib/
        │   ├── prog1.jar         # Compiled lexer
        │   ├── prog3.jar         # Compiled parser
        │   └── antlr-4.13.2-complete.jar
        └── Makefile
```

---

## Build & Run (Project 4)

```bash
cd Proj.4/src
make
```

Run a single file:

```bash
make run FILE=../Examples/helloworld.g
```

Run all examples (5-second timeout per program):

```bash
make test-all
```

Or manually:

```bash
java -cp "out:lib/prog3.jar:lib/antlr-4.13.2-complete.jar:lib/prog1.jar" CodeGen.Main ../Examples/helloworld.g > /tmp/out.c
gcc /tmp/out.c -o /tmp/out
/tmp/out
```

---

## Example Programs

| File | Description |
|------|-------------|
| `helloworld.g` | Hello world — string printf |
| `basics.g` | Variables, arithmetic, if/else |
| `bubblesort_easy.g` | Bubble sort with scalar variables |
| `shadowing.g` | Variable shadowing across scopes |
| `nested_functions.g` | Nested function declarations lifted to top-level C |
| `bubblesort_medium.g` | Bubble sort with dynamic integer arrays |
| `fileio.g` | File read/write using built-in I/O |

---

## Team Contributions

This was a three-person group project.

**Guido Fajardo**
- Project 1: Fixed string literal handling and the arrow operator bug in the lexer
- Project 2: Implemented visitor functions for `WhileStmt`, `ExprStmt`, `ReturnStmt`, and `IfElseStmt` in the AST builder
- Project 3: Type checking rules for several expression and statement forms; project documentation
- Project 4: Wrote `LoweringPass.java` — the core pass that translates every AST statement and control flow construct into GOTO IR. This includes lowering `if`/`else` and `while` into label/jump pairs, handling nested function declarations by lifting them to the top level with forward declarations, emitting array load/store/alloc IR nodes, integrating built-in calls (`printf`, `readfromfile`, `writetofile`, `input`), and managing global variable initialization order. Also wrote `Main.java` to wire the full pipeline together, and the project `Makefile` and `README`.

**Matthew Benfield**
- Project 1: Core lexer implementation — constants, keywords, block comments, and the base ANTLR grammar structure
- Project 2: AST visitor functions for `VarDecl`, `FunDecl`, `CompStmt`, `IfStmt`, `BreakStmt`, `BinOp`, `DecLit`, and `Type`
- Project 4: Implemented `Emitter.java` — the backend pass that walks the GOTO IR and outputs valid C source code, including `Printf`, `WriteToFile`, `ReadFromFile`, and `Input` builtins

**Dillon Summers**
- Project 4: Implemented `RenamingPass.java` — the scoped AST walk that assigns every declared variable a globally unique name to prevent collisions in the flat C global scope. Also added the `uniqueName` field to `VarDecl` and `Parameter` AST nodes.

---

## Design Notes

**Why all variables are global in the generated C:**  
The GOTO IR models a flat machine where all state is globally addressable. This simplifies the lowering pass significantly — functions need no argument passing because every variable is already in scope. The tradeoff is that variable renaming (RenamingPass) is mandatory to avoid collisions.

**Why control flow uses goto:**  
Structured `if` and `while` statements are lowered into conditional jumps (`if (cond) goto LABEL_TRUE; goto LABEL_FALSE;`) and label pairs. This mirrors how a real backend targets assembly branching instructions and keeps the IR minimal.

**Inefficiency in the generated code:**  
Because every variable is declared globally and initialized at the top of `main`, there is no stack frame management or register allocation. Every value lives in memory for the entire program lifetime, which is correct but not efficient. A production compiler would add a register allocation pass and use local stack frames for function-scoped variables.
