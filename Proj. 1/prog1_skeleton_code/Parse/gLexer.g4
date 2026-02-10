lexer grammar gLexer;

@header {
package Parse.antlr_build;
}

@members {
    private String decodeEscapes(String raw) {
        // raw includes surrounding quotes
        String s = raw.substring(1, raw.length() - 1);
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c != '\\') {
                out.append(c);
                continue;
            }
            // backslash escape
            if (i + 1 >= s.length()) {
                out.append('\\');
                break;
            }
            char n = s.charAt(++i);
            switch (n) {
                case 'n': out.append('\n'); break;
                case 't': out.append('\t'); break;
                case 'r': out.append('\r'); break;
                case 'b': out.append('\b'); break;
                case 'f': out.append('\f'); break;
                case 'v': out.append((char)11); break; // vertical tab
                case 'a': out.append((char)7); break;  // bell
                case '\\': 
                    out.append('\\'); 
                    break;
                case '"': 
                    out.append('\\'); 
                    out.append('"'); 
                    break;
                case '\'': out.append('\''); break;
                case '?': out.append('?'); break;
                case 'x': {
                    int val = 0;
                    int digits = 0;
                    while (i + 1 < s.length()) {
                        char h = s.charAt(i + 1);
                        int d = Character.digit(h, 16);
                        if (d < 0) break;
                        val = (val << 4) + d;
                        i++;
                        digits++;
                        if (digits == 2) break;
                    }
                    if (digits == 0) out.append('x'); // weird \x with no digits
                    else out.append((char)val);
                    break;
                }
                default:
                    // octal escape if starts with 0-7: \[0-7]{1,3}
                    if (n >= '0' && n <= '7') {
                        int val = n - '0';
                        int count = 1;
                        while (count < 3 && i + 1 < s.length()) {
                            char o = s.charAt(i + 1);
                            if (o < '0' || o > '7') break;
                            val = (val * 8) + (o - '0');
                            i++;
                            count++;
                        }
                        out.append((char)val);
                    } else {
                        out.append(n);
                    }
                    break;
            }
        }
        return out.toString();
    }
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
ARROW : '->';
ASSIGN : '=';
DOT : '.';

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
fragment DIGIT : [0-9];
ID : (LETTER | '_') (LETTER | DIGIT | '_')* ;


// STRINGS
STRING_LITERAL
    : '"'
      ( '\\' .            // allow backslash + any char (matches solution behavior)
      | ~["\\\r\n]
      )*
      '"'
      { setText(decodeEscapes(getText())); }
    ;

// Comments and whitespace
WS : [ \t\r\n]+ -> skip ;
LINE_COMMENT : '//' ~[\r\n]* -> skip ;
BLOCK_COMMENT : '/*' .*? '*/' -> skip ;