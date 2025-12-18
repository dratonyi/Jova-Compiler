grammar Jova;

// keywords
KEY_IF : 'if' ;
KEY_ELSE   : 'else' ;
KEY_WHILE  : 'while' ;
KEY_RETURN : 'return' ;
KEY_INT    : 'int' ;
KEY_BOOL   : 'bool' ;
KEY_STRING : 'string' ;
KEY_NIX    : 'nix' ;
KEY_THIS   : 'this' ;
KEY_NEW    : 'new' ;

//operators
ADDOP  : '+' | '-' ;
ASSIGN : '=' ;
RELOP  : '<' | '>' | '==' | '!='  ;
MULOP  : '*' | '/' | '%' ;
OR     : '||' ;
AND    : '&&' ;
NOT    : '!' ;
DOT    : '.' ;

//num literals
INT : DIGIT DIGIT0* | '0';
fragment DIGIT0 : [0-9];
fragment DIGIT  : [1-9];

//bool literals
BOOL : 'true' | 'false';

//identifiers
CLASS_ID           : UPPERCASE (LETTER | DIGIT0 | '_')* ;
ID                 : LOWERCASE (LETTER | DIGIT0 | '_')* ;
fragment LETTER    : (LOWERCASE | UPPERCASE) ;
fragment LOWERCASE : [a-z] ;
fragment UPPERCASE : [A-Z] ;

//white spaces
WS : [ \n\t\r] -> skip;

//comment
COMMENT : '//' ~[\n\r]* -> skip;

//string literals
STRING : '"' (~[\n\r\\"] | ESC_SEQ)* '"';
fragment ESC_SEQ : '\\' [nrtbf"'\\];

//syntax
program     : class_decl+;
class_decl  : CLASS_ID (':' CLASS_ID)? '{' class_body '}' ;
class_body  : (decl | method)* ;
method      : type ID '(' param_list? ')' block ;
type        : KEY_INT | KEY_BOOL | KEY_STRING | CLASS_ID ;
param_list  : (type ID (',' type ID)*);

block       : '{' (decl | if_stmt | while_stmt | return_stmt | expr ';')* '}' ;
decl        : (type ID (',' ID)*) ';';

if_stmt     : KEY_IF '(' expr ')' block (KEY_ELSE block)? ;
while_stmt  : KEY_WHILE '(' expr ')' block ;
return_stmt : KEY_RETURN expr ';' ;

expr        : literal               #literal_
            | id_expr               #id_exp_
            | KEY_NEW CLASS_ID      #new_
            | '(' expr ')'          #brackets_
            | expr DOT expr         #dot_
            | (ADDOP | NOT) expr    #prefix_
            | expr RELOP expr       #relop_
            | expr MULOP expr       #mulop_
            | expr ADDOP expr       #addop_
            | expr RELOP expr       #relop_
            | expr AND expr         #and_
            | expr OR expr          #or_
            | expr ASSIGN expr      #assign_
            ;

id_expr     : ID ( '(' (expr (',' expr)* )? ')')?
            ;

literal     : INT           #int_
            | BOOL          #bool_
            | STRING        #string_
            | KEY_NIX       #nix_
            | KEY_THIS      #this_
            ;