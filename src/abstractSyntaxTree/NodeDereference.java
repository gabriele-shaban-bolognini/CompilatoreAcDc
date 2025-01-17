package abstractSyntaxTree;

import visitor.Visitor;
import visitor.VisitorException;

/**
 * Classe che rappresenta un'operazione di dereferenziamento di un identificatore all'interno dell'abstract syntax tree (AST).
 * Estende la classe {@link NodeExpression}, includendo informazioni sulla posizione nel codice sorgente.
 * 
 * @see NodeExpression
 * @see NodeId
 * @author Gabriele Shaban Bolognini [Matricola: 20050322]
 */
public class NodeDereference extends NodeExpression {
	
	/** 
	 * L'identificatore da dereferenziare. 
	 */
	private final NodeId id;
	
	/**
     * Costruttore per creare un nodo che rappresenta un dereferenziamento di un identificatore.
     * 
     * @param line la riga del codice sorgente (deve essere maggiore o uguale a 1)
     * @param column la colonna del codice sorgente (deve essere maggiore o uguale a 1)
     * @param id l'identificatore da dereferenziare (non puo' essere null)
     * @throws IllegalArgumentException se {@code line} o {@code column} sono minori di 1
     * @throws ASTException se {@code id} e' null
     */
	public NodeDereference(int line, int column, NodeId id) throws ASTException {
		super(line, column);
		
		if (id == null) throw new ASTException("id non puo' essere null");
		
		this.id = id;
	}
	
	/**
     * {@inheritDoc}
     */
	@Override
	public String toString() {
		return String.format("[%d:%d] <NodeDereference id=%s>", line, column, id);
	}

	/**
     * Restituisce l'identificatore da dereferenziare.
     * 
     * @return l'identificatore da dereferenziare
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
