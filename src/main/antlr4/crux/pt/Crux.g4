grammar Crux;
program
 : declList EOF
 ;

declList
 : decl*
 ;

decl
 : varDecl
 | arrayDecl
 | funcDef
 ;

varDecl
 : Identifier COLON type SEMICOLON
 ;

arrayDecl
 : Identifier OPEN_BRACKET Integer CLOSE_BRACKET COLON type SEMICOLON
 ;

funcDef
: DEF Identifier OPEN_PAREN paramList CLOSE_PAREN ( ARROW type )? stmtBlock
;

paramList
: ( param ( COMMA param)* )?
;

param
: Identifier COLON type
;

stmtBlock
: OPEN_BRACE stmtList CLOSE_BRACE
;

stmtList
: ( stmt )*
;

stmt
: varDecl
  | callStmt
  | assignStmt
  | ifStmt
  | forStmt
  | returnStmt
  | breakStmt
  | continueStmt
;

assignStmt
: designator ASSIGN expr0 SEMICOLON
;

assignStmtNoSemi
: designator ASSIGN expr0
;

callStmt
: callExpr SEMICOLON
;

returnStmt
: RETURN expr0 SEMICOLON
;

breakStmt
: BREAK SEMICOLON
;

continueStmt
: CONTINUE SEMICOLON
;

ifStmt
: IF expr0 stmtBlock ( ELSE stmtBlock)?
;

forStmt
: FOR ( assignStmt | SEMICOLON ) ( expr0 )? SEMICOLON ( assignStmtNoSemi )? stmtBlock
;

exprList
: ( expr0 ( COMMA expr0 )* )?
;

expr0
: expr1 ( op0 expr1 )?
;

expr1
: expr1 op1 expr2
  | expr2
;

expr2
: expr2 op2 expr3
  | expr3
;

expr3
: NOT expr3 | OPEN_PAREN expr0 CLOSE_PAREN | designator | callExpr | literal
;

op0
: GREATER_EQUAL
  | LESSER_EQUAL
  | NOT_EQUAL
  | EQUAL
  | GREATER_THAN
  | LESS_THAN
;

op1
: ADD
  | SUB
  | OR
;

op2
: MUL
  | DIV
  | AND
;

callExpr
: Identifier OPEN_PAREN exprList CLOSE_PAREN
;

designator
: Identifier ( OPEN_BRACKET expr0 CLOSE_BRACKET )?
;

type
 : Identifier
 ;

literal
 : Integer
 | True
 | False
 ;

Integer
 : '0'
 | [1-9] [0-9]*
 ;

True: 'true';
False: 'false';
DEF: 'def';
IF: 'if';
ELSE: 'else';
FOR: 'for';
BREAK: 'break';
CONTINUE: 'continue';
RETURN: 'return';
AND: 'and';
OR: 'or';
NOT: 'not';

OPEN_PAREN: '(';
CLOSE_PAREN: ')';
OPEN_BRACE: '{';
CLOSE_BRACE: '}';
OPEN_BRACKET: '[';
CLOSE_BRACKET: ']';
ADD: '+';
SUB: '-';
MUL: '*';
DIV: '/';
GREATER_EQUAL: '>=';
LESSER_EQUAL: '<=';
NOT_EQUAL: '!=';
EQUAL: '==';
GREATER_THAN: '>';
LESS_THAN: '<';
ASSIGN: '=';
COMMA: ',';
COLON: ':';
SEMICOLON: ';';
ARROW: '->';

Identifier
 : [a-zA-Z] [a-zA-Z0-9_]*
 ;

WhiteSpaces
 : [ \t\r\n]+ -> skip
 ;

Comment
 : '//' ~[\r\n]* -> skip
 ;
