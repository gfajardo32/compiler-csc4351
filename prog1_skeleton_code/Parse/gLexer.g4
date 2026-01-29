lexer grammar gLexer;

@header {
package Parse.antlr_build;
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
LESSTHAN : '<';
DOUBLEAND : '&&';
DOUBLEPIPE : '||';
MUL : '*';
ADD : '+';
TILDE : '~';
EQUALS : '=';
DOT : '.';
ARROW : '=>';

// PUNCTUATORS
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

// CONSTANTS
//decimal
//octal
//hexadecimal

// LITERALS

// IDENTIFIERS


// Comments and whitespace
WS : [ \t\r\n]+ -> skip ;
COMMENT : '//' ~[\r\n]* -> skip ;