# Definizione informale di ac

***

### Hello World in ac
```
    string hello = "Hello World!\n";

    print hello;
```

***

## Tipi di dato
3 tipi di dato: **interi**, **floating point** e **stringhe**. 

- Un **letterale intero** è una sequenza di cifre che se inizia per `0` non deve essere seguito da altre cifre.

- Un **letterale floating point** è una sequenza di cifre (non vuota) seguita da `.` seguita da al più 5 cifre. 
Se inizia per `0` deve essere seguito da `.`.

- Un **letterale stringa** è una sequenza di caratteri che inizia e termina con `"`. Può contenere i 26 caratteri 
dell’alfabeto inglese minuscoli e maiuscoli, le cifre da 0 a 9 e i caratteri `!`, `#`, `$`, `%`, `&`, `(`, `)`, `*`, `+`, `,`,
 `-`, `.`, `/`, `:`, `;`, `<`, `=`, `>`, `?`, `@`, `\`, `^`, `` ` ``, `'`, `"`, `{`, `|`, `}`, `~`, ` `, `\n`, `\r`, `\t`. 
I caratteri `\` e `"` devono essere preceduti da `\` (`\\`, `\"`).

## Variabili
Stringhe contenenti i 26 caratteri dell’alfabeto inglese minuscoli e maiuscoli, le cifre da `0` a `9` 
(non possono iniziare con una cifra) e il carattere `_`.
Una variabile deve essere dichiarata e inizializzata prima di poter essere usata (in una espressione).

## Dichiarazioni
`int`, `float` o `string` seguiti da una variabile e da una eventuale inizializzazione.

## Espressioni 
Possono essere letterali (interi o floating point), variabili oppure
`espressione op espressione`, dove `op` (operatore binario) può essere `+`, `-`, `*` e `/`.
Gli operandi di una espressione binaria devono avere lo stesso tipo.
Una espressione di tipo `int` può essere convertita automaticamente a `float` (se
necessario) e nessun altra conversione è possibile.

## Istruzioni di assegnamento e stampa
Seguono la sintassi:

- assegnamento: `variabile = espressione`, oppure `variabile op= espressione`
- stampa: `print variabile`
