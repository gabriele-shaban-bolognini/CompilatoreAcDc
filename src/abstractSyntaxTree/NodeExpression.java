package abstractSyntaxTree;

/**
 * Classe astratta che rappresenta un'espressione all'interno dell'abstract syntax tree (AST).
 * Estende la classe {@link NodeAST}, includendo informazioni sulla posizione nel codice sorgente.
 * 
 * @see NodeAST
 * @author Gabriele Shaban Bolognini [Matricola: 20050322]
 */
public abstract class NodeExpression extends NodeAST {

	/**
     * Costruttore protetto per creare un nodo di espressione.
     * 
     * @param line la riga del codice sorgente (deve essere maggiore o uguale a 1)
     * @param column la colonna del codice sorgente (deve essere maggiore o uguale a 1)
     * @throws ASTException se {@code line} o {@code column} sono minori di 1
     */
	protected NodeExpression(int line, int column) throws ASTException {
		super(line, column);
	}

}
