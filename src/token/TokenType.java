package token;

/**
 * Enumera i diversi tipi di token.
 * 
 * Ogni tipo di token specifica se puo' avere un valore associato e rappresenta
 * una classe distinta come identificatori, parole chiave, operatori, delimitatori e altro.
 * 
 * @author Gabriele Shaban Bolognini [Matricola: 20050322]
 */
public enum TokenType {
	
	/**
	 * Rappresenta un intero.
	 */
	INT(true),
	
	/**
	 * Rappresenta un numero in virgola mobile.
	 */
	FLOAT(true),
	
	/**
	 * Rappresenta una stringa.
	 */
	STRING(true),
	
	/**
	 * Rappresenta un identificatore.
	 */
	ID(true),
	
	/**
	 * Rappresenta la parola chiave "int".
	 */
	TYINT(false), 		
	
	/**
	 * Rappresenta la parola chiave "float".
	 */
	TYFLOAT(false),
	
	/**
	 * Rappresenta la parola chiave "string".
	 */
	TYSTRING(false),
	
	/**
	 * Rappresenta la parola chiave "print".
	 */
	PRINT(false),
	
	/**
     * Rappresenta un operatore di assegnamento combinato.
     */
	OP_ASSIGN(true),

	/**
     * Rappresenta l'operatore di assegnamento.
     */
	ASSIGN(false),
	
	/**
     * Rappresenta l'operatore di addizione.
     */
	PLUS(false),

	/**
     * Rappresenta l'operatore di sottrazione.
     */
	MINUS(false),

	/**
     * Rappresenta l'operatore di moltiplicazione.
     */
	TIMES(false),
	
	/**
     * Rappresenta l'operatore di divisione.
     */
	DIVIDE(false),
	
	/**
     * Rappresenta un delimitatore.
     */
	SEMI(false), 
	
	/**
     * Rappresenta la fine dell'input.
     */
	EOF(false);	
	
	/**
     * Specifica se il tipo di token puo' avere un valore associato.
     */
	private boolean hasValue;
	
    /**
     * Costruttore per un tipo di token.
     * 
     * @param hasValue {@code true} se il token puo' avere un valore associato.
     */
	private TokenType(boolean hasValue) {
		this.hasValue = hasValue;
	}
	
	/**
     * Restituisce {@code true} se il token puo' avere un valore associato.
     * 
     * @return {@code true} se il token puo' avere un valore, {@code false} altrimenti.
     */
	public boolean hasValue() {
		return hasValue;
	}
	
}