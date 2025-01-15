package scanner;

import compiler.CompilerException;

/**
 * Eccezione che rappresenta un errore lessicale durante l'analisi del file sorgente.
 * 
 * Questa eccezione viene sollevata quando lo Scanner incontra un problema nel riconoscere
 * un token valido all'interno del file sorgente. Gli errori possono includere caratteri
 * non validi, stringhe mal formate o numeri non riconosciuti.
 * 
 * @see Scanner
 * @author Gabriele Shaban Bolognini [Matricola: 20050322]
 */
public class LexicalException extends CompilerException {

	private static final long serialVersionUID = 1L;

	
	
	/**
     * Costruttore di default.
     */
	public LexicalException() {
		super();
	}

	/**
     * Costruttore con messaggio di errore, causa, abilitazione soppressione
     * e scrivibilita' dello stack trace.
     * 
     * @param message il messaggio che descrive l'errore
     * @param cause l'eccezione che ha causato questo errore
     * @param enableSuppression se true, la soppressione e' abilitata
     * @param writableStackTrace se true, lo stack trace e' scrivibile
     */
	public LexicalException(String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace) {
		super(message, cause, enableSuppression, writableStackTrace);
	}

	/**
     * Costruttore con messaggio di errore e causa.
     * 
     * @param message il messaggio che descrive l'errore
     * @param cause l'eccezione che ha causato questo errore
     */
	public LexicalException(String message, Throwable cause) {
		super(message, cause);
	}

	/**
     * Costruttore con un messaggio di errore.
     * 
     * @param message il messaggio che descrive l'errore
     */
	public LexicalException(String message) {
		super(message);
	}

	/**
     * Costruttore con causa dell'errore.
     * 
     * @param cause l'eccezione che ha causato questo errore
     */
	public LexicalException(Throwable cause) {
		super(cause);
	}

}
