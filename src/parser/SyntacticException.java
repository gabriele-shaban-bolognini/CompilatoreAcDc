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
     * Costruttore di default.
     */
	public SyntacticException() {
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
	public SyntacticException(String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace) {
		super(message, cause, enableSuppression, writableStackTrace);
	}

	/**
     * Costruttore con messaggio di errore e causa.
     * 
     * @param message il messaggio che descrive l'errore
     * @param cause l'eccezione che ha causato questo errore
     */
	public SyntacticException(String message, Throwable cause) {
		super(message, cause);
	}

	/**
     * Costruttore con un messaggio di errore.
     * 
     * @param message il messaggio che descrive l'errore
     */
	public SyntacticException(String message) {
		super(message);
	}

	/**
     * Costruttore con causa dell'errore.
     * 
     * @param cause l'eccezione che ha causato questo errore
     */
	public SyntacticException(Throwable cause) {
		super(cause);
	}

}
