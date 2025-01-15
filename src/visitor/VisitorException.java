package visitor;

import compiler.CompilerException;

/**
 * Eccezione che rappresenta un errore in una classe che implementa {@link Visitor}.
 * 
 * @see Visitor
 * @author Gabriele Shaban Bolognini [Matricola: 20050322]
 */
public class VisitorException extends CompilerException {

	private static final long serialVersionUID = 1L;

	
	
	/**
     * Costruttore di default.
     */
	public VisitorException() {
		super();
	}

	/**
     * Costruttore con un messaggio di errore.
     * 
     * @param message il messaggio che descrive l'errore
     */
	public VisitorException(String message) {
		super(message);
	}

	/**
     * Costruttore con causa dell'errore.
     * 
     * @param cause l'eccezione che ha causato questo errore
     */
	public VisitorException(Throwable cause) {
		super(cause);
	}

	/**
     * Costruttore con messaggio di errore e causa.
     * 
     * @param message il messaggio che descrive l'errore
     * @param cause l'eccezione che ha causato questo errore
     */
	public VisitorException(String message, Throwable cause) {
		super(message, cause);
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
	public VisitorException(String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace) {
		super(message, cause, enableSuppression, writableStackTrace);
	}

}
