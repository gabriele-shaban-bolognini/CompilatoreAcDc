package abstractSyntaxTree;

/**
 * Classe astratta che rappresenta un'istruzione all'interno dell'abstract syntax tree (AST).
 * Estende la classe {@link NodeDeclarationStatement}, includendo informazioni sulla posizione nel codice sorgente.
 * 
 * @see NodeDeclarationStatement
 * @author Gabriele Shaban Bolognini [Matricola: 20050322]
 */
public abstract class NodeStatement extends NodeDeclarationStatement {

	/**
     * Costruttore protetto per creare un nodo di istruzione.
     * 
     * @param line la riga del codice sorgente (deve essere maggiore o uguale a 1)
     * @param column la colonna del codice sorgente (deve essere maggiore o uguale a 1)
     * @throws ASTException se {@code line} o {@code column} sono minori di 1
     */
	protected NodeStatement(int line, int column) throws ASTException {
		super(line, column);
	}

}
