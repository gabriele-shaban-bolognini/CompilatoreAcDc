package parser;

import compiler.CompilerException;

/**
 * Eccezione che rappresenta un errore sintattico durante l'analisi del file sorgente.
 * 
 * Questa eccezione viene sollevata quando il parser incontra un problema nella struttura
 * sintattica del programma sorgente. Gli errori possono includere l'uso di token in posizioni
 * non valide o la mancanza di elementi obbligatori secondo la grammatica del linguaggio.
 * 
 * @see Parser
 * @author Gabriele Shaban Bolognini [Matricola: 20050322]
 */
public class SyntacticException extends CompilerException {

	private static final long serialVersionUID = 1L;

	/** 
	 * La riga in cui si e' verificato l'errore. 
	 */
	private final int line;
	
	/** 
	 * La colonna in cui si e' verificato l'errore. 
	 */
	private final int column;
	
	/**
     * Costruttore di default.
     * 
     * @param line la riga in cui si e' verificato l'errore 
     * @param column la colonna in cui si e' verificato l'errore 
     */
	public SyntacticException(int line, int column) {
		super();

		this.line   = line;
		this.column = column;
	}

	/**
     * Costruttore con messaggio di errore, causa, abilitazione soppressione
     * e scrivibilita' dello stack trace.
     * 
     * @param line la riga in cui si e' verificato l'errore 
     * @param column la colonna in cui si e' verificato l'errore 
     * @param message il messaggio che descrive l'errore
     * @param cause l'eccezione che ha causato questo errore
     * @param enableSuppression se true, la soppressione e' abilitata
     * @param writableStackTrace se true, lo stack trace e' scrivibile
     */
	public SyntacticException(int line, int column, String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace) {
		super(message, cause, enableSuppression, writableStackTrace);

		this.line   = line;
		this.column = column;
	}

	/**
     * Costruttore con messaggio di errore e causa.
     * 
     * @param line la riga in cui si e' verificato l'errore 
     * @param column la colonna in cui si e' verificato l'errore 
     * @param message il messaggio che descrive l'errore
     * @param cause l'eccezione che ha causato questo errore
     */
	public SyntacticException(int line, int column, String message, Throwable cause) {
		super(message, cause);

		this.line   = line;
		this.column = column;
	}

	/**
     * Costruttore con un messaggio di errore.
     * 
     * @param line la riga in cui si e' verificato l'errore 
     * @param column la colonna in cui si e' verificato l'errore 
     * @param message il messaggio che descrive l'errore
     */
	public SyntacticException(int line, int column, String message) {
		super(message);

		this.line   = line;
		this.column = column;
	}

	/**
     * Costruttore con causa dell'errore.
     * 
     * @param line la riga in cui si e' verificato l'errore 
     * @param column la colonna in cui si e' verificato l'errore 
     * @param cause l'eccezione che ha causato questo errore
     */
	public SyntacticException(int line, int column, Throwable cause) {
		super(cause);

		this.line   = line;
		this.column = column;
	}

	/**
     * Restituisce la riga in cui si e' verificato l'errore.
     * 
     * @return la riga dell'errore
     */
	public int getLine() {
		return line;
	}

	/**
     * Restituisce la colonna in cui si e' verificato l'errore.
     * 
     * @return la colonna dell'errore
     */
	public int getColumn() {
		return column;
	}

}
