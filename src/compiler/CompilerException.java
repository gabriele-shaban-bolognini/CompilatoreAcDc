package compiler;

import abstractSyntaxTree.ASTException;
import parser.SyntacticException;
import scanner.LexicalException;
import symbolTable.SymbolTableException;
import token.TokenException;
import visitor.VisitorException;

/**
 * Eccezione che rappresenta un errore di compilazione.
 * 
 * @see Compiler
 * @see TokenException
 * @see LexicalException
 * @see SyntacticException
 * @see SemanticException
 * @see ASTException
 * @see SymbolTableException
 * @see VisitorException
 * @author Gabriele Shaban Bolognini [Matricola: 20050322]
 */
public class CompilerException extends Exception {

	private static final long serialVersionUID = 1L;

	
	
	/**
     * Costruttore di default.
     */
	public CompilerException() {
		super();
	}

	/**
     * Costruttore con un messaggio di errore.
     * 
     * @param message il messaggio che descrive l'errore
     */
	public CompilerException(String message) {
		super(message);
	}

	/**
     * Costruttore con causa dell'errore.
     * 
     * @param cause l'eccezione che ha causato questo errore
     */
	public CompilerException(Throwable cause) {
		super(cause);
	}

	/**
     * Costruttore con messaggio di errore e causa.
     * 
     * @param message il messaggio che descrive l'errore
     * @param cause l'eccezione che ha causato questo errore
     */
	public CompilerException(String message, Throwable cause) {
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
	public CompilerException(String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace) {
		super(message, cause, enableSuppression, writableStackTrace);
	}

}
