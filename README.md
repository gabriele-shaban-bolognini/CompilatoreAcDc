# Definizione informale di ac

Hello World in ac
```
    string hello = "Hello World!\n";

    print hello;
```

---

## Tipi di dato
3 tipi di dato: **interi**, **floating point** e **stringhe**. 

- Un **letterale intero** è una sequenza di cifre che se inizia per `0` non deve essere seguito da altre cifre.

- Un **letterale floating point** è una sequenza di cifre (non vuota) seguita da `.` seguita da al più 5 cifre 
(se inizia per `0` non deve essere seguito da altre cifre prima di `.`).

- Un **letterale stringa** è una sequenza di caratteri che inizia e termina con `"`. Può contenere i 26 caratteri 
dell’alfabeto inglese minuscoli e maiuscoli, le cifre da 0 a 9 e i caratteri `!`, `#`, `$`, `%`, `&`, `(`, `)`, `*`,
 `+`, `,`, `-`, `.`, `/`, `:`, `;`, `<`, `=`, `>`, `?`, `@`, `\`, `^`, `` ` ``, `'`, `"`, `{`, `|`, `}`, `~`, ` `, `\n`, `\r`, `\t`. 
I caratteri `\` e `"` devono essere preceduti da `\` (`\\`, `\"`).

## Variabili
Stringhe contenenti i 26 caratteri dell’alfabeto inglese minuscoli e maiuscoli, le cifre da `0` a `9` 
(non possono iniziare con una cifra) e il carattere `_`.
Una variabile deve essere dichiarata e inizializzata prima di poter essere usata (in una espressione).

## Dichiarazioni
`int`, `float` o `string` seguiti da una variabile e da una eventuale inizializzazione.

## Espressioni 
Possono essere letterali (interi o floating point), variabili oppure `espressione op espressione`, dove `op` (operatore binario)
 può essere `+`, `-`, `*` e `/`. 
Gli operandi di una espressione binaria devono avere lo stesso tipo.
Una espressione di tipo `int` può essere convertita automaticamente a `float` (se necessario) e nessun altra conversione è possibile.

## Istruzioni di assegnamento e stampa
Seguono la sintassi:

- assegnamento: `variabile = espressione`, oppure `variabile op= espressione`
- stampa: `print variabile`

---

## Tabella Predict
| Num.  | LHS 	| RHS 			| Predict                                       |
|-------|-------|---------------|-----------------------------------------------|
| 0. 	| Prg 	| DSs $ 		| { TYFLOAT, TYINT, TYSTRING, ID, PRINT, EOF }  |
| 1. 	| DSs 	| Dcl DSs 		| { TYFLOAT, TYINT, TYSTRING }                  |
| 2. 	| DSs 	| Stm DSs 		| { ID, PRINT }                                 |
| 3. 	| DSs 	| ε 			| { EOF }                                       |
| 4. 	| Dcl 	| Ty id DclP 	| { TYFLOAT, TYINT, TYSTRING }                  |
| 5. 	| DclP 	| ; 			| { SEMI }                                      |
| 6. 	| DclP 	| = Exp; 		| { ASSIGN }                                    |
| 7. 	| Stm 	| id Op Exp; 	| { ID }                                        |
| 8. 	| Stm 	| print id; 	| { PRINT }                                     |
| 9. 	| Exp 	| Tr ExpP 		| { ID, FLOAT, INT, STRING }                    |
| 10.   | ExpP 	| +Tr ExpP 		| { PLUS }                                      |
| 11.   | ExpP 	| -Tr ExpP 		| { MINUS }                                     |
| 12.   | ExpP 	| ε 			| { SEMI }                                      |
| 13.   | Tr 	| Val TrP 	    | { ID, FLOAT, INT, STRING }                    |   
| 14.   | TrP 	| *Val TrP 		| { TIMES }                                     |
| 15.   | TrP 	| /Val TrP 		| { DIVIDE }                                    |
| 16.   | TrP 	| ε 			| { MINUS, PLUS, SEMI }                         |
| 17.   | Ty 	| float 		| { TYFLOAT }                                   |
| 18.   | Ty 	| int 	        | { TYINT }                                     |
| 19.   | Ty 	| string 		| { TYSTRING }                                  |
| 20.   | Val 	| intVal 		| { INT }                                       |
| 21.   | Val 	| floatVal 		| { FLOAT }                                     |
| 22.   | Val 	| stringVal 	| { STRING }                                    |
| 23.   | Val 	| id 			| { ID }                                        |
| 24.	| Op	| =			    | { ASSIGN }                                    |
| 25.	| Op	| opAss		    | { OP_ASSIGN }                                 |
