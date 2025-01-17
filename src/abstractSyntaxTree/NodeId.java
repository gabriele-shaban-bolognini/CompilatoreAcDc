package abstractSyntaxTree;

import visitor.Visitor;
import visitor.VisitorException;

/**
 * Classe che rappresenta un identificatore all'interno dell'albero sintattico astratto (AST).
 * Estende la classe {@link NodeAST}, includendo informazioni sulla posizione nel codice sorgente.
 * 
 * @see NodeAST
 * @author Gabriele Shaban Bolognini [Matricola: 20050322]
 */
public class NodeId extends NodeAST {

	/** 
	 * Il nome dell'identificatore. 
	 */
	private final String name;
	
	/**
     * Costruttore per creare un nodo che rappresenta un identificatore.
     * 
     * @param line la riga del codice sorgente (deve essere maggiore o uguale a 1)
     * @param column la colonna del codice sorgente (deve essere maggiore o uguale a 1)
     * @param name il nome dell'identificatore (non puo' essere null)
     * @throws ASTException se {@code line} o {@code column} sono minori di 1
     * @throws ASTException se {@code name} e' null
     */
	public NodeId(int line, int column, String name) throws ASTException {
		super(line, column);
		
		if (name == null) 	throw new ASTException("name non puo' essere null");
		
		this.name 	= name;
	}
	
	/**
     * {@inheritDoc}
     */
	@Override
	public String toString() {
		return String.format("[%d:%d] <NodeId name=%s>", line, column, name);
	}

	/**
     * Restituisce il nome dell'identificatore.
     * 
     * @return il nome dell'identificatore
     */
	public String getName() {
		return name;
	}
	
	/**
     * {@inheritDoc}
     */
	@Override
	public int getLine() {
		return line;
	}

	/**
     * {@inheritDoc}
     */
	@Override
	public int getColumn() {
		return column;
	}

	/**
     * {@inheritDoc}
     */
	@Override
	public void accept(Visitor visitor) throws VisitorException {
		if (visitor == null) throw new VisitorException("visitor non puo' essere null");
		
		visitor.visit(this);
	}
	
}
