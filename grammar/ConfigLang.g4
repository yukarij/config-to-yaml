grammar ConfigLang;

@header {package configlang.syntax;}

program: declaration* value? EOF;
declaration: 'set' name '=' value ';';
name: NAME | 'set';
value: NUMBER      # numericValue
     | dictionary  # dictionaryValue
     | expression  # expressionValue
     ;
dictionary: '$[' (pair (',' pair)* ','?)? ']';
pair: name ':' value;
expression: '?{' calculation '}';
calculation: operation operand operand             # binary
           | name '(' operand ',' operand ')'      # call
           | name                                  # reference
           | NUMBER                                # literal
           ;
operation: '+' | '-' | '*' | name;
operand: NUMBER      # decimalOperand
       | INTEGER     # integerOperand
       | name        # nameOperand
       | expression  # expressionOperand
       ;
NUMBER: [0-9]+ '.' [0-9]*;
INTEGER: [0-9]+;
NAME: [a-zA-Z]+;
WS: [ \t\r\n]+ -> skip;
