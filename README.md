# CSC 4351 Lexer Project

This repository contains the lexer implementation for the CSC 4351 course project. The lexer is written using ANTLR and is responsible for tokenizing the input language according to the specifications provided in the assignment. It recognizes keywords, identifiers, numeric literals, operators, punctuators, comments, whitespace, and string literals with escape sequences.

A key focus of this project is correct string literal handling. The lexer matches strings permissively and then post-processes them to decode escape sequences so that the produced token output matches the expected solution report format.

## Project Structure

Parse/gLexer.g4  
ANTLR lexer grammar defining all tokens and helper logic.

Parse/LexerDriver.java  
Driver program used to run the lexer on test files and print tokens.

tests/  
Contains provided and custom test files used to validate lexer behavior.

lib/  
Contains the ANTLR runtime and required dependencies.

bin/  
Compiled Java class files.

## Features

- Recognition of all required keywords, operators, and punctuators
- Support for decimal, octal, and hexadecimal integer literals
- Identifier handling following C-style rules
- Comment and whitespace skipping
- String literal support with decoded escape sequences
- Output formatting that matches the reference solution reports

## How to Run

1. Generate the lexer using ANTLR:
   java -jar lib/antlr-4.13.2-complete.jar Parse/gLexer.g4 -o Parse/antlr_build

2. Compile the Java sources:
   javac -cp ".;lib/*" -d bin Parse/antlr_build/*.java Parse/*.java

3. Run the lexer on a test file:
   java -cp ".;bin;lib/*" Parse.LexerDriver tests/Custom_Tests/test.g

## Team Members

Dillon Summers  
Matthew Benfield  
Michael Vasquez  
Guido Fajardo  

## Notes

This project focuses on lexer-level correctness only. Parsing and semantic analysis are outside the scope of this milestone and may be addressed in future milestones.
