lexer grammar gLexer;

@header {
package Parse.antlr_build;
}

@members {
    StringBuilder sb = new StringBuilder();
}


// KEYWORDS
VAR : 'var';
FUN : 'fun';
WHILE : 'while';
CONST : 'const';
STRING : 'string';
VOID : 'void';
RETURN : 'return';
IF : 'if';
ELSE : 'else';
BREAK : 'break';
INT : 'int';
TYPEDEF : 'typedef';
STRUCT : 'struct';
UNION : 'union';

// OPERATORS
LT : '<';
AND : '&&';
OR : '||';
STAR : '*';
ADD : '+';
TILDE : '~';
ASSIGN : '=';
DOT : '.';
//ARROW : '=>';

// PUNCTUATORS
LCURLY : '{';
RCURLY : '}';
COMMA : ',';
LPAREN : '(';
RPAREN : ')';
BITWISEAND : '&';
BITWISEOR : '|';
NOT : '!';
SEMICOLON : ';';
COLON : ':';
LSQUARE : '[';
RSQUARE : ']';

// CONSTANTS
DECIMAL_LITERAL
    : DECIMAL
    | OCTAL_LITERAL
    | HEXADECIMAL_LITERAL
    ;

fragment DECIMAL     : '0' | [1-9][0-9]* ;
fragment OCTAL_LITERAL       : '0' [0-7]+ ;
fragment HEXADECIMAL_LITERAL : '0' [xX] [0-9a-fA-F]+ ;

// IDENTIFIERS
fragment LETTER : [a-zA-Z];
DIGIT : [0-9];
ID : (LETTER | '_') (LETTER | DIGIT | '_')* ;

// STRINGS
STRING_LITERAL
    : '"'               // Match opening double-quote
      (~["\r\n])*       // Match content inside (no quotes, no newlines)
      '"'               // Match closing double-quote
      // Remove quotes from string
      {
          setText(getText().substring(1, getText().length() - 1));
      }
    ;

// Comments and whitespace
WS : [ \t\r\n]+ -> skip ;
COMMENT : '//' ~[\r\n]* -> skip ;