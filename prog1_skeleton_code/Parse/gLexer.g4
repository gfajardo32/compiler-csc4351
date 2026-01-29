lexer grammar gLexer;

@header {
package Parse.antlr_build;
}

// Keywords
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

// Operators
LESSTHAN : '<';
DOUBLEAND : '&&';
DOUBLEPIPE : '||';
MUL : '*';
ADD : '+';
TILDE : '~';
EQUALS : '=';
DOT : '.';
ARROW : '->';

// Punctuators
LBRACE : '{';
RBRACE : '}';
COMMA : ',';
LPAREN : '(';
RPAREN : ')';
AND : '&';
PIPE : '|';
NOT : '!';
SEMICOLON : ';';
COLON : ':';
LBRACKET : '[';
RBRACKET : ']';

//NUMBERS
NUMBER : [1-9] [0-9]* ;

// Comments and whitespace
WS : [ \t\r\n]+ -> skip ;
COMMENT : '//' ~[\r\n]* -> skip ;