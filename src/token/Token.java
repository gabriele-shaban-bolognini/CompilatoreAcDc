package token;

/**
 * Rappresenta un token comprendente tipo, posizione e valore opzionale.
 * 
 * Un token è composto da un {@link TokenType} che specifica la sua classificazione 
 * insieme alla sua posizione (riga e colonna) nel file sorgente. Alcuni token, come i letterali, possono includere un valore.
 * 
 * @see TokenType
 * @author Gabriele Shaban Bolognini [Matricola: 20050322]
 */
public class Token {
	
	/**
     * Tipo del token che rappresenta la sua classificazione.
     */
	private final TokenType type;
	
	/**
     * Riga nel file sorgente dove si trova il token. Deve essere maggiore o uguale a 1.
     */
	private final int line;
	
	/**
     * Colonna nel file sorgente dove si trova il token. Deve essere maggiore o uguale a 1.
     */
	private final int column;
	
	/**
     * Valore opzionale associato al token, come il contenuto di un letterale. Null se non applicabile.
     */
	private final String value;
	
	/**
     * Crea un nuovo token con tipo, posizione e valore specificati.
     * 
     * @param line   la riga nel file sorgente (deve essere >= 1)
     * @param column la colonna nel file sorgente (deve essere >= 1)
     * @param type   il tipo del token (non puo' essere null)
     * @param value  il valore associato, oppure null se non applicabile
     * @throws IllegalArgumentException se la riga o la colonna sono minori di 1
     * @throws NullPointerException se il tipo e' null
     */
	public Token(int line, int column, TokenType type, String value) {
		super();
		
		if (line < 1) 	  throw new IllegalArgumentException("line non puo' essere minore di 1");
		if (column < 1)   throw new IllegalArgumentException("column non puo' essere minore di 1");
		if (type == null) throw new NullPointerException("type non puo' essere null");
		
		this.line	= line;
		this.column = column;
		this.type	= type;
		this.value 	= type.hasValue() ? value : null;
	}
	
	/**
     * Crea un nuovo token con tipo e posizione specificati, senza valore associato.
     * 
     * @param line   la riga nel file sorgente (deve essere >= 1)
     * @param column la colonna nel file sorgente (deve essere >= 1)
     * @param type   il tipo del token (non puo' essere null)
     * @throws IllegalArgumentException se la riga o la colonna sono minori di 1
     * @throws NullPointerException se il tipo e' null
     */
	public Token(int line, int column, TokenType type) {
		this(line, column, type, null);
	}
	
	/**
     * Restituisce una rappresentazione in stringa del token, inclusi tipo, posizione e valore (se presente).
     * 
     * @return la rappresentazione in stringa del token
     */
	@Override
	public String toString() {
		return String.format("[%d:%d] <%s%s>", 
				line, 
				column, 
				type, 
				value == null ? "" : ", ".concat((type == TokenType.STRING ? "\"".concat(value).concat("\"").replace("\n", "\\n").replace("\t", "\\t").replace("\r", "\\r") : value)));
	}

	/**
     * Restituisce il tipo del token.
     * 
     * @return il tipo del token
     */
	public TokenType getType() {
		return type;
	}

	/**
     * Restituisce la riga nel file sorgente in cui si trova il token.
     * 
     * @return la riga del token
     */
	public int getLine() {
		return line;
	}

	/**
     * Restituisce la colonna nel file sorgente in cui si trova il token.
     * 
     * @return la colonna del token
     */
	public int getColumn() {
		return column;
	}
	
	/**
     * Restituisce il valore associato al token, o null se non presente.
     * 
     * @return il valore del token o null
     */
	public String getValue() {
		return value;
	}
	
}
