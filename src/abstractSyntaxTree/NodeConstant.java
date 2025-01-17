package abstractSyntaxTree;

import visitor.Visitor;
import visitor.VisitorException;

/**
 * Classe che rappresenta una costante all'interno dell'abstract syntax tree (AST).
 * Estende la classe {@link NodeExpression}, includendo informazioni sulla posizione nel codice sorgente.
 * 
 * @see NodeExpression
 * @see LanguageType
 * @author Gabriele Shaban Bolognini [Matricola: 20050322]
 */
public class NodeConstant extends NodeExpression {

	/** 
	 * Il tipo della costante. 
	 */
	private final LanguageType type;
	
	/** 
	 * Il valore della costante. 
	 */
	private final String value;
	
	/**
     * Costruttore per creare un nodo che rappresenta una costante.
     * 
     * @param line la riga del codice sorgente (deve essere maggiore o uguale a 1)
     * @param column la colonna del codice sorgente (deve essere maggiore o uguale a 1)
     * @param type il tipo della costante (non puo' essere null)
     * @param value il valore della costante (non puo' essere null)
     * @throws ASTException se {@code line} o {@code column} sono minori di 1
     * @throws ASTException se {@code type} o {@code value} sono null
     */
	public NodeConstant(int line, int column, LanguageType type, String value) throws ASTException {
		super(line, column);
		
		if (type == null) 	throw new ASTException("type non puo' essere null");
		if (value == null) 	throw new ASTException("value non puo' essere null");

		this.type 	= type;
		this.value 	= value;
	}

	/**
     * {@inheritDoc}
     */
	@Override
	public String toString() {
		return String.format("[%d:%d] <NodeConstant type=%s, value=%s>", 
				line, 
				column, 
				type,
				type == LanguageType.STRING ? "\"".concat(value).concat("\"").replace("\n", "\\n").replace("\t", "\\t").replace("\r", "\\r") : value);
	}
	
	/**
     * Restituisce il tipo della costante.
     * 
     * @return il tipo della costante
     */
	public LanguageType getType() {
		return type;
	}

	/**
     * Restituisce il valore della costante.
     * 
     * @return il valore della costante
     */
	public String getValue() {
		return value;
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
