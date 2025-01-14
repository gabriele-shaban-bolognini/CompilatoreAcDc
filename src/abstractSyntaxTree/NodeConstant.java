package abstractSyntaxTree;

import visitor.Visitor;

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
     * @throws IllegalArgumentException se {@code line} o {@code column} sono minori di 1
     * @throws NullPointerException se {@code type} o {@code value} sono null
     */
	public NodeConstant(int line, int column, LanguageType type, String value) {
		super(line, column);
		
		if (type == null) 	throw new NullPointerException("type non puo' essere null");
		if (value == null) 	throw new NullPointerException("value non puo' essere null");

		this.type 	= type;
		this.value 	= value;
	}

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
	
	@Override
	public int getLine() {
		return line;
	}

	@Override
	public int getColumn() {
		return column;
	}

	@Override
	public void accept(Visitor visitor) {
		visitor.visit(this);
	}
	
}
