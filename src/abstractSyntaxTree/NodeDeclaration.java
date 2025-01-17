package abstractSyntaxTree;

import visitor.Visitor;
import visitor.VisitorException;

/**
 * Classe che rappresenta una dichiarazione di variabile all'interno dell'abstract syntax tree (AST).
 * Estende la classe {@link NodeDeclarationStatement}, includendo informazioni sulla posizione nel codice sorgente.
 * 
 * @see NodeDeclarationStatement
 * @see LanguageType
 * @see NodeId
 * @see NodeExpression
 * @author Gabriele Shaban Bolognini [Matricola: 20050322]
 */
public class NodeDeclaration extends NodeDeclarationStatement {

	/** 
	 * L'identificatore della variabile dichiarata. 
	 */
	private final NodeId id;
	
	/** 
	 * Il tipo della variabile dichiarata. 
	 */
	private final LanguageType type;
	
	/** 
	 * L'espressione di inizializzazione della variabile, se presente. 
	 */
	private NodeExpression initialization;
	
	/**
     * Costruttore per creare un nodo di dichiarazione.
     * 
     * @param line la riga del codice sorgente (deve essere maggiore o uguale a 1)
     * @param column la colonna del codice sorgente (deve essere maggiore o uguale a 1)
     * @param type il tipo della variabile (non può essere null)
     * @param id l'identificatore della variabile (non può essere null)
     * @param initialization l'espressione di inizializzazione (può essere null)
     * @throws ASTException se {@code line} o {@code column} sono minori di 1
     * @throws ASTException se {@code type} o {@code id} sono null
     */
	public NodeDeclaration(int line, int column, LanguageType type, NodeId id, NodeExpression initialization) throws ASTException {
		super(line, column);
		
		if (type == null) throw new ASTException("type non puo' essere null");
		if (id == null)   throw new ASTException("id non puo' essere null");

		setInitialization(initialization);
		
		this.type = type;
		this.id   = id;
	}

	/**
     * {@inheritDoc}
     */
	@Override
	public String toString() {
		return String.format("[%d:%d] <NodeDeclaration type=%s, id=%s, initialization=%s>", line, column, type, id, initialization);
	}

	/**
     * Restituisce il tipo della variabile dichiarata.
     * 
     * @return il tipo della variabile
     */
	public LanguageType getType() {
		return type;
	}
	
	/**
     * Restituisce l'identificatore della variabile dichiarata.
     * 
     * @return l'identificatore della variabile
     */
	public NodeId getId() {
		return id;
	}

	/**
     * Restituisce l'espressione di inizializzazione della variabile, se presente.
     * 
     * @return l'espressione di inizializzazione o null se non presente
     */
	public NodeExpression getInitialization() {
		return initialization;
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
     * Imposta l'espressione di inizializzazione della variabile.
     * 
     * @param initialization l'espressione di inizializzazione (può essere null)
     */
	public void setInitialization(NodeExpression initialization) {
		this.initialization = initialization;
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
