# Project 4 – Code Generation

## Overview
This project implements a code generator for the Geaux language. It takes a `.g` source file and produces valid C code by walking the AST through the following pipeline:

**Parse → Rename → Lower (GOTO IR) → Emit (C code) → gcc**

## Project Structure
```
Proj.4/
├── Examples/        # Sample .g test programs
├── src/
│   ├── CodeGen/
│   │   ├── ir.java          # GOTO IR node definitions
│   │   ├── Visitor.java     # Visitor interface for IR
│   │   ├── Emitter.java     # Converts IR to C code
│   │   ├── RenamingPass.java # Makes variable names globally unique
│   │   ├── LoweringPass.java # Lowers AST to GOTO IR
│   │   └── Main.java        # Entry point
│   ├── lib/
│   │   ├── prog1.jar        # Lexer
│   │   ├── prog3.jar        # Parser / ASTBuilder
│   │   └── antlr-4.13.2-complete.jar
│   └── Makefile
```

## How to Compile

```bash
cd Proj.4/src
make
```

> All commands below assume you are inside `Proj.4/src`.

This compiles all source files (including Absyn and Typecheck from Proj.3) into the `out/` directory.

To clean and recompile from scratch:

```bash
make clean && make
```

## How to Run a Single File

```bash
make run FILE=../Examples/helloworld.g
```

Or manually:

```bash
java -cp "out:lib/prog3.jar:lib/antlr-4.13.2-complete.jar:lib/prog1.jar" CodeGen.Main ../Examples/helloworld.g > /tmp/out.c
gcc /tmp/out.c -o /tmp/out
/tmp/out
```

## How to Test All Examples

Make sure you are inside `Proj.4/src` before running:

```bash
cd Proj.4/src
make test-all
```

This runs every `.g` file in `Examples/` through the full pipeline with a 5-second timeout per program.

Or run them all manually one by one:

```bash
cd Proj.4/src && make clean && make && \
echo "=== helloworld ===" && java -cp "out:lib/prog3.jar:lib/antlr-4.13.2-complete.jar:lib/prog1.jar" CodeGen.Main ../Examples/helloworld.g > /tmp/out.c && gcc /tmp/out.c -o /tmp/out && /tmp/out && \
echo "=== basics ===" && java -cp "out:lib/prog3.jar:lib/antlr-4.13.2-complete.jar:lib/prog1.jar" CodeGen.Main ../Examples/basics.g > /tmp/out.c && gcc /tmp/out.c -o /tmp/out && /tmp/out && \
echo "=== bubblesort_easy ===" && java -cp "out:lib/prog3.jar:lib/antlr-4.13.2-complete.jar:lib/prog1.jar" CodeGen.Main ../Examples/bubblesort_easy.g > /tmp/out.c && gcc /tmp/out.c -o /tmp/out && /tmp/out && \
echo "=== shadowing ===" && java -cp "out:lib/prog3.jar:lib/antlr-4.13.2-complete.jar:lib/prog1.jar" CodeGen.Main ../Examples/shadowing.g > /tmp/out.c && gcc /tmp/out.c -o /tmp/out && /tmp/out && \
echo "=== nested_functions ===" && java -cp "out:lib/prog3.jar:lib/antlr-4.13.2-complete.jar:lib/prog1.jar" CodeGen.Main ../Examples/nested_functions.g > /tmp/out.c && gcc /tmp/out.c -o /tmp/out && /tmp/out && \
echo "=== bubblesort_medium ===" && java -cp "out:lib/prog3.jar:lib/antlr-4.13.2-complete.jar:lib/prog1.jar" CodeGen.Main ../Examples/bubblesort_medium.g > /tmp/out.c && gcc /tmp/out.c -o /tmp/out && /tmp/out && \
echo "=== fileio ===" && java -cp "out:lib/prog3.jar:lib/antlr-4.13.2-complete.jar:lib/prog1.jar" CodeGen.Main ../Examples/fileio.g > /tmp/out.c && gcc /tmp/out.c -o /tmp/out && /tmp/out
```

## Example Programs

| File | Description |
|------|-------------|
| `helloworld.g` | Hello world |
| `basics.g` | Variables, arithmetic, if-else |
| `bubblesort_easy.g` | Bubble sort with scalar variables |
| `shadowing.g` | Variable shadowing across scopes |
| `nested_functions.g` | Nested function declarations |
| `bubblesort_medium.g` | Bubble sort with arrays |
| `fileio.g` | File read/write with strings |
| `loop.g` | Infinite loop (intentional) |
