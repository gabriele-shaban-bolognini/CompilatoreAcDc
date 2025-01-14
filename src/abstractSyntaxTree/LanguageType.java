package abstractSyntaxTree;

/**
 * Enumera i tipi di dati supportati dal linguaggio.
 * Ogni tipo e' associato alla sua rappresentazione in stringa.
 * 
 * @author Gabriele Shaban Bolognini [Matricola: 20050322]
 */
public enum LanguageType {
	
	/** 
	 * Tipo intero ("int"). 
	 */
	INT("int"),
	
	/** 
	 * Tipo stringa ("string"). 
	 */
	STRING("string"),
	
	/** 
	 * Tipo float ("float"). 
	 */
	FLOAT("float");
	
	/** 
	 * Rappresentazione testuale del tipo di dato. 
	 */
	private String languageTypeToString;
	
	/**
     * Costruttore per definire un tipo di dato del linguaggio.
     * 
     * @param languageTypeToString la rappresentazione testuale del tipo di dato
     */
	private LanguageType(String languageTypeToString) {
		this.languageTypeToString = languageTypeToString;
	}
	
	/**
     * Restituisce la rappresentazione testuale del tipo di dato.
     * 
     * @return la rappresentazione testuale del tipo di dato
     */
	@Override
	public String toString() {
		return languageTypeToString;
	}
}
