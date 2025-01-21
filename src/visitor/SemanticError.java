package visitor;

import compiler.Compiler;
import compiler.CompilerException;

/**
 * Classe che rappresenta un errore semantico con informazioni sulla posizione e sul messaggio di errore.
 * 
 * @see Comparable
 * @see Compiler
 * @see TypeCheckingVisitor
 * @see InitializationCheckingVisitor
 * @see CodeGeneratorVisitor
 * @see CompilerException
 * @author Gabriele Shaban Bolognini [Matricola: 20050322]
 */
public class SemanticError implements Comparable<SemanticError> {

	/** 
	 * La riga in cui si e' verificato l'errore. 
	 */
	private final int line;
	
	/** 
	 * La colonna in cui si e' verificato l'errore. 
	 */
	private final int column;
	
	/** 
	 * Il messaggio che descrive l'errore. 
	 */
	private final String errorMessage;
	
	/**
     * Costruttore per creare un {@code SemanticError}.
     * 
     * @param line la riga in cui si e' verificato l'errore (deve essere maggiore o uguale a 1)
     * @param column la colonna in cui si e' verificato l'errore (deve essere maggiore o uguale a 1)
     * @param errorMessage il messaggio che descrive l'errore (non puo' essere {@code null})
     * @throws VisitorException se {@code line} o {@code column} sono minori di 1
     * @throws VisitorException se {@code errorMessage} e' {@code null}
     */
	public SemanticError(int line, int column, String errorMessage) throws VisitorException {
		super();
		
		if (line < 1) 			  throw new VisitorException("line non puo' essere minore di 1");
		if (column < 1) 		  throw new VisitorException("column non puo' essere minore di 1");
		if (errorMessage == null) throw new VisitorException("errorMessage non puo' essere null");
		
		this.line 		  = line;
		this.column 	  = column;
		this.errorMessage = errorMessage;
	}

	/**
     * Restituisce la riga in cui si e' verificato l'errore.
     * 
     * @return la riga dell'errore
     */
	public int getLine() {
		return line;
	}

	/**
     * Restituisce la colonna in cui si e' verificato l'errore.
     * 
     * @return la colonna dell'errore
     */
	public int getColumn() {
		return column;
	}

	/**
     * Restituisce il messaggio che descrive l'errore.
     * 
     * @return il messaggio di errore
     */
	@Override
	public String toString() {
		return errorMessage;
	}

	/**
     * Confronta questo errore con un altro errore per determinare il loro ordine.
     * Il confronto avviene prima sulla riga e, se le righe sono uguali, sulla colonna.
     * 
     * @param o l'oggetto da confrontare
     * @return un valore negativo se questo errore e' prima dell'altro, positivo se e' dopo, o 0 se sono uguali
     */
	@Override
	public int compareTo(SemanticError o) {
		int lineComparison = Integer.compare(this.line, o.line);
		int columnComparison = Integer.compare(this.column, o.column);
		
		return lineComparison != 0 ? lineComparison : columnComparison;
	}
	
}
