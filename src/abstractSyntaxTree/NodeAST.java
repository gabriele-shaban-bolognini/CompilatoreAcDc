package abstractSyntaxTree;

import visitor.Visitor;
import visitor.VisitorException;

/**
 * Classe astratta che rappresenta un nodo generico dell'abstract syntax tree (AST).
 * Ogni nodo dell'AST contiene informazioni sulla posizione (riga e colonna)
 * nel codice sorgente e implementa il metodo {@code accept} per supportare il pattern Visitor.
 * 
 * @see Visitor
 * @author Gabriele Shaban Bolognini [Matricola: 20050322]
 */
public abstract class NodeAST {
	
	/** 
	 * La riga del codice sorgente in cui e' definito il nodo. 
	 */
	protected int line;
	
	/** 
	 * La colonna del codice sorgente in cui e' definito il nodo. 
	 */
	protected int column;
	
	/**
     * Costruttore protetto per creare un nodo AST.
     * 
     * @param line la riga del codice sorgente (deve essere maggiore o uguale a 1)
     * @param column la colonna del codice sorgente (deve essere maggiore o uguale a 1)
     * @throws ASTException se {@code line} o {@code column} sono minori di 1
     */
	protected NodeAST(int line, int column) throws ASTException {
		super();
		
		if (line < 1) 	throw new ASTException("line non puo' essere minore di 1");
		if (column < 1) throw new ASTException("column non puo' essere minore di 1");
		
		this.line 	= line;
		this.column = column;
	}
	
	/**
     * Accetta un {@link Visitor} e permette di applicare un'operazione su questo nodo.
     * 
     * @param visitor {@link Visitor} che implementa un'operazione specifica
     */
	public abstract void accept(Visitor visitor) throws VisitorException;
	
	/**
     * Restituisce una rappresentazione testuale del nodo.
     * 
     * @return la rappresentazione testuale del nodo
     */
	public abstract String toString();
	
	/**
     * Restituisce la riga del codice sorgente associata a questo nodo.
     * 
     * @return la riga del codice sorgente
     */
	public abstract int getLine();

	/**
     * Restituisce la colonna del codice sorgente associata a questo nodo.
     * 
     * @return la colonna del codice sorgente
     */
	public abstract int getColumn();
	
}
