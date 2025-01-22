package compiler;

import java.util.List;

import visitor.SemanticError;

/**
 * Eccezione che rappresenta la presenza di errori semantici.
 * 
 * @see Compiler
 * @author Gabriele Shaban Bolognini [Matricola: 20050322]
 */
public class SemanticException extends CompilerException {

	private static final long serialVersionUID = 1L;

	
	
	/**
	 * Lista di errori semantici del programma.
	 */
	private final List<SemanticError> errors;
	
	/**
     * Costruttore di default.
     */
	public SemanticException(List<SemanticError> errors) {
		super();
		
		this.errors = errors;
	}

	/**
     * Costruttore con un messaggio di errore.
     * 
     * @param errors lista di errori semantici
     * @param message il messaggio che descrive l'errore
     */
	public SemanticException(List<SemanticError> errors, String message) {
		super(message);
		
		this.errors = errors;
	}

	/**
     * Costruttore con causa dell'errore.
     * 
     * @param errors lista di errori semantici
     * @param cause l'eccezione che ha causato questo errore
     */
	public SemanticException(List<SemanticError> errors, Throwable cause) {
		super(cause);
		
		this.errors = errors;
	}

	/**
     * Costruttore con messaggio di errore e causa.
     * 
     * @param errors lista di errori semantici
     * @param message il messaggio che descrive l'errore
     * @param cause l'eccezione che ha causato questo errore
     */
	public SemanticException(List<SemanticError> errors, String message, Throwable cause) {
		super(message, cause);
		
		this.errors = errors;
	}

	/**
     * Costruttore con messaggio di errore, causa, abilitazione soppressione
     * e scrivibilita' dello stack trace.
     * 
     * @param errors lista di errori semantici
     * @param message il messaggio che descrive l'errore
     * @param cause l'eccezione che ha causato questo errore
     * @param enableSuppression se true, la soppressione e' abilitata
     * @param writableStackTrace se true, lo stack trace e' scrivibile
     */
	public SemanticException(List<SemanticError> errors, String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace) {
		super(message, cause, enableSuppression, writableStackTrace);
		
		this.errors = errors;
	}

	/**
	 * Restituisce la lista di errori semantici
	 * 
	 * @return lista di errori semantici
	 */
	public List<SemanticError> getErrors() {
		return errors;
	}

}
