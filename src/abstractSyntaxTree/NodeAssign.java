package abstractSyntaxTree;

import visitor.Visitor;
import visitor.VisitorException;

/**
 * Classe che rappresenta un'istruzione di assegnamento nell'abstract syntax tree (AST).
 * Estende la classe {@link NodeStatement}, includendo informazioni sulla posizione nel codice sorgente.
 * 
 * @see NodeStatement
 * @see NodeId
 * @see LanguageOperator
 * @see NodeExpression
 * @author Gabriele Shaban Bolognini [Matricola: 20050322]
 */
public class NodeAssign extends NodeStatement {

	/** 
	 * L'identificatore della variabile a cui assegnare il valore. 
	 */
	private final NodeId id;
	
	/** 
	 * L'operatore di assegnamento, se presente (es. +=, -=). 
	 */
	private final LanguageOperator operator;
	
	/** 
	 * L'espressione da assegnare alla variabile. 
	 */
	private NodeExpression expression;
	
	/**
     * Costruttore per creare un nodo di assegnamento.
     * 
     * @param line la riga del codice sorgente (deve essere maggiore o uguale a 1)
     * @param column la colonna del codice sorgente (deve essere maggiore o uguale a 1)
     * @param id l'identificatore della variabile (non puo' essere null)
     * @param operator l'operatore di assegnamento (puo' essere null se non e' presente un operatore)
     * @param expression l'espressione da assegnare (non puo' essere null)
     * @throws ASTException se {@code line} o {@code column} sono minori di 1
     * @throws ASTException se {@code id} o {@code expression} sono null
     */
	public NodeAssign(int line, int column, NodeId id, LanguageOperator operator, NodeExpression expression) throws ASTException {
		super(line, column);
	
		if (id == null) throw new ASTException("id non puo' essere null");
		
		setExpression(expression);
		
		this.id 	  = id;
		this.operator = operator;
	}

	/**
     * {@inheritDoc}
     */
	@Override
	public String toString() {
		return String.format("[%d:%d] <NodeAssign id=%s, operator=%s, expression=%s>", line, column, id, operator, expression);
	}

	/**
     * Restituisce l'identificatore della variabile a cui viene assegnato il valore.
     * 
     * @return l'identificatore della variabile
     */
	public NodeId getId() {
		return id;
	}
	
	/**
     * Restituisce l'operatore di assegnamento.
     * 
     * @return l'operatore di assegnamento, o null se non presente
     */
	public LanguageOperator getOperator() {
		return operator;
	}

	/**
     * Restituisce l'espressione da assegnare alla variabile.
     * 
     * @return l'espressione da assegnare
     */
	public NodeExpression getExpression() {
		return expression;
	}
	
	/**
     * Imposta l'espressione da assegnare alla variabile.
     * 
     * @param expression l'espressione da assegnare (non puo' essere null)
     * @throws ASTException se {@code expression} e' null
     */
	public void setExpression(NodeExpression expression) throws ASTException {
		if (expression == null) throw new ASTException("expression non puo' essere null");
		
		this.expression = expression;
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
