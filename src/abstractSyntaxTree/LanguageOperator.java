package abstractSyntaxTree;

import java.util.List;

/**
 * Enumera gli operatori del linguaggio supportati.
 * Ogni operatore e' associato alla sua rappresentazione in stringa.
 * 
 * @author Gabriele Shaban Bolognini [Matricola: 20050322]
 */
public enum LanguageOperator {
	
	/** 
	 * Operatore di somma ("+"). 
	 */
	PLUS("+"),
	
	/** 
	 * Operatore di sottrazione ("-"). 
	 */
	MINUS("-"),
	
	/** 
	 * Operatore di moltiplicazione ("*"). 
	 */
	TIMES("*"),
	
	/** 
	 * Operatore di divisione ("/"). 
	 */
	DIVIDE("/");
	
	/** 
	 * Rappresentazione testuale dell'operatore. 
	 */
	private String languageOperatorToString;
	
	/**
     * Costruttore per definire un operatore del linguaggio.
     * 
     * @param languageOperatorToString la rappresentazione in stringa dell'operatore
     */
	private LanguageOperator(String languageOperatorToString) {
		this.languageOperatorToString = languageOperatorToString;
	}
	
	/**
     * Restituisce la rappresentazione testuale dell'operatore.
     * 
     * @return la rappresentazione testuale dell'operatore
     */
	@Override
	public String toString() {
		return languageOperatorToString;
	}
	
	/**
     * Restituisce l'oggetto {@code LanguageOperator} corrispondente alla rappresentazione testuale.
     * 
     * @param value la rappresentazione testuale dell'operatore
     * @return l'oggetto {@code LanguageOperator} corrispondente o {@code null} se non trovato
     */
	public static LanguageOperator getLanguageOperator(String value) {
		return List.of(LanguageOperator.values()).stream()
				.filter(op -> op.languageOperatorToString.contentEquals(value))
				.findFirst()
				.orElse(null);
	}
}
