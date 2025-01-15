package compiler;

import parser.Parser;
import scanner.Scanner;
import visitor.CodeGeneratorVisitor;
import visitor.InitializationCheckingVisitor;
import visitor.TypeCheckingVisitor;

/**
 * Classe che rappresenta un errore del compilatore con informazioni sulla posizione e sul messaggio di errore.
 * Un {@code CompilerError} contiene informazioni relative alla posizione dell'errore nel codice sorgente (riga e colonna)
 * e un messaggio descrittivo che fornisce dettagli sull'errore. Questa classe implementa anche l'interfaccia {@link Comparable},
 * che consente di confrontare e ordinare gli errori in base alla loro posizione nel codice (prima per riga e poi per colonna).
 * Viene utilizzata da {@link Compiler} per visualizzare gli errori;
 * 
 * @see Comparable
 * @see Compiler
 * @see Scanner
 * @see Parser
 * @see TypeCheckingVisitor
 * @see InitializationCheckingVisitor
 * @see CodeGeneratorVisitor
 * @see CompilerException
 * @author Gabriele Shaban Bolognini [Matricola: 20050322]
 */
public class CompilerError implements Comparable<CompilerError> {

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
     * Costruttore per creare un {@code CompilerError}.
     * 
     * @param line la riga in cui si e' verificato l'errore (deve essere maggiore o uguale a 1)
     * @param column la colonna in cui si e' verificato l'errore (deve essere maggiore o uguale a 1)
     * @param errorMessage il messaggio che descrive l'errore (non puo' essere {@code null})
     * @throws CompilerException se {@code line} o {@code column} sono minori di 1
     * @throws CompilerException se {@code errorMessage} e' {@code null}
     */
	public CompilerError(int line, int column, String errorMessage) throws CompilerException {
		super();
		
		if (line < 1) 				throw new CompilerException("line non puo' essere minore di 1");
		if (column < 1) 			throw new CompilerException("column non puo' essere minore di 1");
		if (errorMessage == null) 	throw new CompilerException("errorMessage non puo' essere null");
		
		this.line = line;
		this.column = column;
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
	public int compareTo(CompilerError o) {
		int lineComparison = Integer.compare(this.line, o.line);
		int columnComparison = Integer.compare(this.column, o.column);
		
		return lineComparison != 0 ? lineComparison : columnComparison;
	}
	
}
