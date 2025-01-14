package token;

/**
 * Enumera i diversi tipi di token.
 * 
 * Ogni tipo di token specifica se può avere un valore associato e rappresenta
 * una classe distinta come identificatori, parole chiave, operatori, delimitatori e altro.
 * 
 * @author Gabriele Shaban Bolognini [Matricola: 20050322]
 */
public enum TokenType {
	
	/**
	 * Rappresenta un intero. (0 | [1-9][0-9]*)
	 */
	INT(true),
	
	/**
	 * Rappresenta un numero in virgola mobile. ([0-9]+.([0-9]{0,5})
	 */
	FLOAT(true),
	
	/**
	 * Rappresenta una stringa. ("[a-zA-Z0-9 !"#$%&'()*+,-./:;<=>?@\^_`{|}~]*")
	 */
	STRING(true),
	
	/**
	 * Rappresenta un identificatore. ([a-zA-Z_][a-zA-Z0-9_]*)
	 */
	ID(true),
	
	/**
	 * Rappresenta la parola chiave "int". (int)
	 */
	TYINT(false), 		
	
	/**
	 * Rappresenta la parola chiave "float". (float)
	 */
	TYFLOAT(false),
	
	/**
	 * Rappresenta la parola chiave "string". (string)
	 */
	TYSTRING(false),
	
	/**
	 * Rappresenta la parola chiave "print". (print)
	 */
	PRINT(false),
	
	/**
     * Rappresenta un operatore di assegnamento combinato. (+= | -= | *= | /=)
     */
	OP_ASSIGN(true),

	/**
     * Rappresenta l'operatore di assegnamento. (=)
     */
	ASSIGN(false),
	
	/**
     * Rappresenta l'operatore di addizione. (+)
     */
	PLUS(false),

	/**
     * Rappresenta l'operatore di sottrazione. (-)
     */
	MINUS(false),

	/**
     * Rappresenta l'operatore di moltiplicazione. (*)
     */
	TIMES(false),
	
	/**
     * Rappresenta l'operatore di divisione. (/)
     */
	DIVIDE(false),
	
	/**
     * Rappresenta un delimitatore. (;)
     */
	SEMI(false), 
	
	/**
     * Rappresenta la fine dell'input. ((char) -1)
     */
	EOF(false);	
	
	/**
     * Specifica se il tipo di token può avere un valore associato.
     */
	private boolean hasValue;
	
    /**
     * Costruttore per un tipo di token.
     * 
     * @param hasValue {@code true} se il token può avere un valore associato.
     */
	private TokenType(boolean hasValue) {
		this.hasValue = hasValue;
	}
	
	/**
     * Restituisce {@code true} se il token può avere un valore associato.
     * 
     * @return {@code true} se il token può avere un valore, {@code false} altrimenti.
     */
	public boolean hasValue() {
		return hasValue;
	}
	
}