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
ASSIGN : '=';
DOT : '.';
ARROW : '=>';

// PUNCTUATORS
LCURLY : '{';
RCURLY : '}';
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
DECIMAL_LITERAL : '0' | [1-9][0-9]*;

//hexadecimal
HEXADECIMAL_LITERAL : ('0x' | '0X') [0-9a-fA-F]+; //note: solution defines as 'DECIMAL_LITERAL'...why?

//octal
OCTAL_LITERAL : '0' [0-7]+;

// IDENTIFIERS
fragment LETTER : [a-zA-Z];
DIGIT : [0-9];
ID : (LETTER | '_') (LETTER | DIGIT | '_')* ;

// Comments and whitespace
WS : [ \t\r\n]+ -> skip ;
COMMENT : '//' ~[\r\n]* -> skip ;