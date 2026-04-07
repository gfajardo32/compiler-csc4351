# CSC 4351 Type Checker Implementation Project

This repository contains the type checker and semantic analyzer implementation for the CSC 4351 course project. Building upon the lexer and AST builder from previous milestones, this project focuses on implementing a complete type checking system for the Geaux programming language. The type checker validates that all operations in a program are semantically correct according to the language's type system and enforces all type safety rules.

The type checker utilizes a Symbol Table to track variable and function declarations across multiple scopes, with support for nested functions. A visitor-based approach traverses the Abstract Syntax Tree and applies type checking rules, annotating the AST with type information and detecting type violations before runtime.

A key focus of this project is correct scope management and conflict detection. The type checker must enforce that variables and functions do not share names within the same scope, validate all type assignments and operations, and ensure function calls match their declared signatures.

## Project Structure

Typecheck/Pass/  
Contains all pass implementations for type checking.

Typecheck/Pass/JudgementsPass.java  
Main type checking pass that implements all type checking rules and judgements.

Typecheck/Pass/FunAndVarScopePass.java  
Handles symbol table construction and scope management for variables and functions.

Typecheck/Pass/SymbolTable.java  
Data structure for managing variable and function declarations across nested scopes.

Typecheck/Types/  
Contains all Type classes used to represent language types (INT, STRING, POINTER, ARRAY, LIST, OR, ALIAS, VOID).

Absyn/  
Contains all Abstract Syntax Tree node classes used to represent language constructs.

Parse/  
Contains lexer, parser, and AST builder classes from previous milestones.

tests/  
Contains provided and custom test files used to validate type checker behavior.

bin/  
Compiled Java class files.

## Type System

The Geaux language supports 8 distinct types:

1. **INT** - Integer type for numeric values
2. **STRING** - String type for text values
3. **POINTER** - Pointer type for references to other types
4. **ARRAY** - Array type for fixed-size collections with specified bounds
5. **LIST** - List type representing collections of elements (used for arrays and structs)
6. **OR** - Union type allowing multiple possible types for a value
7. **ALIAS** - Type alias for user-defined types (structs, unions, typedefs)
8. **VOID** - Void return type for functions that do not return values

Each Type implements a `canAccept()` function to determine type compatibility for assignments and operations.

## Type Checking Rules

The type checker enforces the following 14 rules:

1. **Numbers and strings are distinct types** - Cannot assign numbers to strings or vice versa
2. **Pointers accept numeric values** - Any number can be assigned to a pointer; pointers count as numbers except in special cases
3. **Array initialization must be complete** - Initialized arrays must use lists matching the declared dimensions
4. **Struct initialization requires matching list** - Struct initialization lists must match struct member types and counts
5. **Unions initialize with single values** - Unions cannot use list initialization
6. **Union assignment type checking** - Values assigned to unions must match at least one member type
7. **Unbounded arrays require inferrable initializer** - Arrays declared without bounds must have initializers from which dimensions can be inferred
8. **Math operations require numeric operands** - Binary arithmetic operations only accept numbers
9. **Function application type checking** - Function calls must match parameter types and return types
10. **Function return type consistency** - All return statements in a function must match the declared return type
11. **Variable and function name conflict detection** - Variables and functions cannot share names in the same accessible scope
12. **Type validity checking** - All types used must be defined in scope
13. **Conditional expressions require numeric types** - If and while conditions must evaluate to numeric types
14. **Special unary operations** - Dereference (*) requires a pointer matching the result type; address-of (&) accepts any type and returns a pointer

## Features

### Symbol Table Management
- Nested scope support for functions and blocks
- Tracking of variable and function declarations
- Scope chain for accessing parent scopes
- Conflict detection within accessible scopes

### Type Checking Implementation
- Visitor-based type checking pass over the AST
- Automatic type annotation of AST nodes
- Comprehensive error reporting with line numbers and descriptive messages
- Support for complex types including arrays, structs, unions, and pointers

### Error Detection
- Type mismatch in assignments
- Invalid operations on incompatible types
- Scope conflicts and undefined type references
- Function signature mismatches
- Return type consistency violations

## How to Run

1. Compile the Java sources:

```
javac -cp ".:lib/*" -d bin Parse/antlr_build/*.java Parse/*.java Absyn/*.java Typecheck/Pass/*.java Typecheck/Types/*.java
```

2. Run the type checker on a test file:

```
java -cp ".:bin:lib/*" Parse.LexerDriver tests/test_pass.g
```

The program will output "Type checking passed" for valid programs or throw a TypeCheckException with details for invalid programs.

## Team Members

Dillon Summers  
Matthew Benfield  
Michael Vasquez  
Guido Fajardo  

## Notes

This milestone focuses on semantic analysis and type checking. The implementation builds upon the lexer and AST builder from previous milestones to add a complete type checking system. The type checker identifies semantic errors before program execution, ensuring type safety for the Geaux language. Future extensions may include optimization passes and code generation.
