package abstractSyntaxTree;

import visitor.Visitor;
import visitor.VisitorException;

/**
 * Classe che rappresenta un'operazione di conversione di tipo all'interno dell'abstract syntax tree (AST).
 * Estende la classe {@link NodeExpression}, includendo informazioni sulla posizione nel codice sorgente.
 * 
 * @see NodeExpression
 * @author Gabriele Shaban Bolognini [Matricola: 20050322]
 */
public class NodeConvert extends NodeExpression {

	/** 
	 * L'espressione da convertire. 
	 */
	private final NodeExpression expression;

	/**
     * Costruttore per creare un nodo che rappresenta una conversione di tipo.
     * 
     * @param line la riga del codice sorgente (deve essere maggiore o uguale a 1)
     * @param column la colonna del codice sorgente (deve essere maggiore o uguale a 1)
     * @param expression l'espressione da convertire (non puo' essere null)
     * @throws ASTException se {@code line} o {@code column} sono minori di 1
     * @throws ASTException se {@code expression} e' null
     */
	public NodeConvert(int line, int column, NodeExpression expression) throws ASTException {
		super(line, column);
		
		if (expression == null) throw new ASTException("expression non puo' essere null");
		
		this.expression = expression;
	}

	/**
     * {@inheritDoc}
     */
	@Override
	public String toString() {
		return String.format("[%d:%d] <NodeConstant expression=%s>", line, column, expression);
	}

	/**
     * Restituisce l'espressione da convertire.
     * 
     * @return l'espressione da convertire
     */
	public NodeExpression getExpression() {
		return expression;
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
