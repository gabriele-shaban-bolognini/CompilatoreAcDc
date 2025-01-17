package abstractSyntaxTree;

import visitor.Visitor;
import visitor.VisitorException;

/**
 * Classe che rappresenta un'istruzione di stampa nell'albero sintattico astratto (AST).
 * Estende la classe {@link NodeStatement}, includendo informazioni sulla posizione nel codice sorgente.
 * 
 * @see NodeStatement
 * @see NodeId
 * @author Gabriele Shaban Bolognini [Matricola: 20050322]
 */
public class NodePrint extends NodeStatement {
	
	/** 
	 * L'identificatore il cui valore deve essere stampato. 
	 */
	private final NodeId id;
	
	/**
     * Costruttore per creare un nodo che rappresenta un'istruzione di stampa.
     * 
     * @param line la riga del codice sorgente (deve essere maggiore o uguale a 1)
     * @param column la colonna del codice sorgente (deve essere maggiore o uguale a 1)
     * @param id l'identificatore il cui valore deve essere stampato (non puo' essere null)
     * @throws ASTException se {@code line} o {@code column} sono minori di 1
     * @throws ASTException se {@code id} e' null
     */
	public NodePrint(int line, int column, NodeId id) throws ASTException {
		super(line, column);
		
		if (id == null) throw new ASTException("id non puo' essere null");
		
		this.id = id;
	}
	
	/**
     * {@inheritDoc}
     */
	@Override
	public String toString() {
		return String.format("[%d:%d] <NodePrint id=%s>", line, column, id);
	}

	/**
     * Restituisce l'identificatore il cui valore deve essere stampato.
     * 
     * @return l'identificatore
     */
	public NodeId getId() {
		return id;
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
