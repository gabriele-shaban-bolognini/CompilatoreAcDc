package abstractSyntaxTree;

import java.util.List;

import visitor.Visitor;
import visitor.VisitorException;

/**
 * Classe che rappresenta l'intero programma sorgente. Contiene una lista
 * di dichiarazioni e istruzioni che costituiscono il corpo del programma.
 * Estende la classe {@link NodeAST}.
 * 
 * @see NodeAST
 * @see NodeDeclarationStatement
 * @author Gabriele Shaban Bolognini [Matricola: 20050322]
 */
public class NodeProgram extends NodeAST {

	/** 
	 * La lista di dichiarazioni e istruzioni che compongono il programma. 
	 */
	private final List<NodeDeclarationStatement> declarationsStatements;
	
	/**
     * Costruttore per creare un nodo che rappresenta un programma.
     * 
     * @param line la riga del codice sorgente (deve essere maggiore o uguale a 1)
     * @param column la colonna del codice sorgente (deve essere maggiore o uguale a 1)
     * @param declarationsStatements la lista di dichiarazioni e istruzioni del programma (non puo' essere null)
     * @throws ASTException se {@code line} o {@code column} sono minori di 1
     * @throws ASTException se {@code declarationsStatements} e' null
     */
	public NodeProgram(int line, int column, List<NodeDeclarationStatement> declarationsStatements) throws ASTException {
		super(line, column);
		
		if(declarationsStatements == null) throw new ASTException("declarationsStatements non puo' essere null");
		
		this.declarationsStatements = declarationsStatements;
	}

	/**
     * {@inheritDoc}
     */
	@Override
	public String toString() {
		return "<NodeProgram declarationsStatements=" + declarationsStatements + ">";
	}

	/**
     * Restituisce la lista di dichiarazioni e istruzioni del programma.
     * 
     * @return una copia immutabile della lista di dichiarazioni e istruzioni
     */
	public List<NodeDeclarationStatement> getDeclarationsStatements() {
		return declarationsStatements;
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
