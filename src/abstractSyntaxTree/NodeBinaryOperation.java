package abstractSyntaxTree;

import visitor.Visitor;
import visitor.VisitorException;

/**
 * Classe che rappresenta un'operazione binaria nell'abstract syntax tree (AST).
 * Estende la classe {@link NodeExpression}, includendo informazioni sulla posizione nel codice sorgente.
 * 
 * @see NodeExpression
 * @see LanguageOperator
 * @author Gabriele Shaban Bolognini [Matricola: 20050322]
 */
public class NodeBinaryOperation extends NodeExpression {

	/** 
	 * L'operatore dell'operazione. 
	 */
	private final LanguageOperator operator;
	
	/** 
	 * L'operando sinistro dell'operazione. 
	 */
	private NodeExpression left;
	
	/** 
	 * L'operando destro dell'operazione. 
	 */
	private NodeExpression right;
	
	/**
     * Costruttore per creare un nodo che rappresenta un'operazione binaria.
     * 
     * @param line la riga del codice sorgente (deve essere maggiore o uguale a 1)
     * @param column la colonna del codice sorgente (deve essere maggiore o uguale a 1)
     * @param left l'operando sinistro (non puo' essere null)
     * @param operator l'operatore dell'operazione (non puo' essere null)
     * @param right l'operando destro (non puo' essere null)
     * @throws ASTException se {@code line} o {@code column} sono minori di 1
     * @throws ASTException se {@code left}, {@code operator} o {@code right} sono null
     */
	public NodeBinaryOperation(int line, int column, NodeExpression left, LanguageOperator operator, NodeExpression right) throws ASTException {
		super(line, column);
		
		if (operator == null) throw new ASTException("operator non puo' essere null");

		setLeft(left);
		setRight(right);
		
		this.operator = operator;
	}

	/**
     * {@inheritDoc}
     */
	@Override
	public String toString() {
		return String.format("[%d:%d] <NodeBinaryOperation left=%s, operator=%s, right=%s>", line, column, left, operator, right);
	}

	/**
     * Restituisce l'operando sinistro dell'operazione binaria.
     * 
     * @return l'operando sinistro
     */
	public NodeExpression getLeft() {
		return left;
	}

	/**
     * Restituisce l'operatore dell'operazione binaria.
     * 
     * @return l'operatore
     */
	public LanguageOperator getOperator() {
		return operator;
	}

	/**
     * Restituisce l'operando destro dell'operazione binaria.
     * 
     * @return l'operando destro
     */
	public NodeExpression getRight() {
		return right;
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
     * Imposta l'operando sinistro dell'operazione binaria.
     * 
     * @param left l'operando sinistro (non puo' essere null)
     * @throws ASTException se {@code left} e' null
     */
	public void setLeft(NodeExpression left) throws ASTException {
		if (left == null) throw new ASTException("left non puo' essere null");
		
		this.left = left;
	}

	/**
     * Imposta l'operando destro dell'operazione binaria.
     * 
     * @param right l'operando destro (non puo' essere null)
     * @throws ASTException se {@code right} e' null
     */
	public void setRight(NodeExpression right) throws ASTException {
		if (right == null) throw new ASTException("right non puo' essere null");
		
		this.right = right;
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
