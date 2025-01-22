package compiler;

import java.util.ArrayList;
import java.util.List;

import abstractSyntaxTree.NodeProgram;
import parser.Parser;
import parser.SyntacticException;
import scanner.Scanner;
import symbolTable.Registers;
import symbolTable.SymbolTable;
import visitor.CodeGeneratorVisitor;
import visitor.InitializationCheckingVisitor;
import visitor.SemanticError;
import visitor.TypeCheckingVisitor;
import visitor.UnusedIdsRemoverVisitor;
import visitor.UsedIdsMarkerVisitor;

/**
 * Classe che rappresenta un compilatore che legge un file sorgente, esegue la fase di analisi lessicale,  
 * sintattica, semantica e genera il codice dc.
 * 
 * @see Scanner
 * @see Parser
 * @see TypeCheckingVisitor
 * @see InitializationCheckingVisitor
 * @see UnusedIdsRemoverVisitor
 * @see CodeGeneratorVisitor
 * @see CompilerException
 * @author Gabriele Shaban Bolognini [Matricola: 20050322]
 */
public class Compiler {
	
	/** 
	 * Opzione predefinita per determinare se gli identificatori inutilizzati devono essere rimossi 
	 */
	public static final boolean DEFAULT_REMOVE_UNUSED_IDS_OPTION = false;
	
	
	
	/** 
	 * Flag per determinare se gli identificatori inutilizzati devono essere rimossi 
	 */
	private final boolean removeUnusedIds;
	
	/** 
	 * Lista degli errori semantici
	 */
	private final List<SemanticError> semanticErrors;
	
	/**
	 * Il log delle operazioni del compilatore, utilizzato per tracciare gli errori e gli eventi.
	 */
	private final StringBuilder log;
	
	/** 
	 * Scanner per l'analisi lessicale 
	 */
	private final Scanner scanner;
	
	/** 
	 * Parser per l'analisi sintattica 
	 */
	private final Parser parser;
	
	/** 
	 * Symbol table
	 */
	private final SymbolTable symbolTable;
	
	/** 
	 * Gestore dei registri 
	 */
	private final Registers registers;
	
	/** 
	 * Visitor per il type checking 
	 */
	private final TypeCheckingVisitor typeCheck;

	/** 
	 * Visitor per l'initialization checking
	 */
	private final InitializationCheckingVisitor initCheck;

	/** 
	 * Visitor per tracciare e risolvere le dipendenze degli identificatori utilizzati
	 */
	private final UsedIdsMarkerVisitor usedIdsMarker;

	/** 
	 * Visitor per la rimozione degli identificatori inutilizzati
	 */
	private final UnusedIdsRemoverVisitor unusedIdsRemover;

	/** 
	 * Visitor per la generazione del codice 
	 */
	private final CodeGeneratorVisitor codeGenerator;
	
	/** 
	 * Nodo radice del programma analizzato 
	 */
	private NodeProgram program;

	/**
     * Costruttore del compilatore con parametri personalizzati.
     * 
     * @param inputFileName Nome del file sorgente
     * @param tabWidth Larghezza della tabulazione
     * @param removeUnusedIds Flag per determinare se gli identificatori inutilizzati devono essere rimossi 
     * @throws CompilerException Se c'e' un errore durante la creazione del compilatore
     */
	public Compiler(String inputFileName, int tabWidth, boolean removeUnusedIds) throws CompilerException {
		super();
		
		if (inputFileName == null) throw new CompilerException("inputFileName non puo' essere null");
		
		this.removeUnusedIds  = removeUnusedIds;
		this.semanticErrors   = new ArrayList<>();
		this.scanner	  	  = new Scanner(inputFileName, tabWidth);
		this.parser 	  	  = new Parser(scanner);
		this.symbolTable	  = new SymbolTable();
		this.registers	      = new Registers();
		this.typeCheck 		  = new TypeCheckingVisitor(symbolTable);
		this.initCheck 		  = new InitializationCheckingVisitor(symbolTable);
		this.usedIdsMarker	  = new UsedIdsMarkerVisitor(symbolTable);
		this.unusedIdsRemover = new UnusedIdsRemoverVisitor(symbolTable);
		this.codeGenerator	  = new CodeGeneratorVisitor(symbolTable, registers);
		this.log 			  = new StringBuilder("+-------------------------------+\n")
					  					  .append("|           Compiler            |\n")
					  					  .append("+-------------------------------+\n")
					  					  .append("file = ").append(inputFileName).append('\n')
					  					  .append("tab  = ").append(getTabSize()).append("\n\n");
	}
	
	/**
     * Costruttore del compilatore con larghezza della tabulazione personalizzata.
     * 
     * @param inputFileName Nome del file sorgente
     * @param tabWidth Larghezza della tabulazione
     * @throws CompilerException Se c'e' un errore durante la creazione del compilatore
     */
	public Compiler(String inputFileName, int tabWidth) throws CompilerException {
		this(inputFileName, tabWidth, DEFAULT_REMOVE_UNUSED_IDS_OPTION);
	}
	
	/**
     * Costruttore del compilatore con flag personalizzato per determinare se la variabili inutilizzate devono essere rimosse.
     * 
     * @param inputFileName Nome del file sorgente
     * @param removeUnusedIds Flag per determinare se gli identificatori inutilizzati devono essere rimossi 
     * @throws CompilerException Se c'e' un errore durante la creazione del compilatore
     */
	public Compiler(String inputFileName, boolean removeUnusedIds) throws CompilerException {
		this(inputFileName, Scanner.DEFAULT_TAB_WIDTH, removeUnusedIds);
	}
	
	/**
     * Costruttore del compilatore con parametri predefiniti.
     * 
     * @param inputFileName Nome del file sorgente
     * @throws CompilerException Se c'e' un errore durante la creazione del compilatore
     */
	public Compiler(String inputFileName) throws CompilerException {
		this(inputFileName, Scanner.DEFAULT_TAB_WIDTH, DEFAULT_REMOVE_UNUSED_IDS_OPTION);
	}
	
	/**
     * Restituisce il nome del file sorgente.
     * 
     * @return Nome del file sorgente
     */
	public String getInputFileName() {
		return scanner.getFileName();
	}

	/**
     * Restituisce se gli identificatori inutilizzati devono essere rimossi.
     * 
     * @return {@code true} se gli identificatori inutilizzati devono essere rimossi, {@code false} altrimenti
     */
	public boolean isEachUnusedIdRemoved() {
		return removeUnusedIds;
	}

	/**
     * Restituisce la larghezza della tabulazione.
     * 
     * @return Larghezza della tabulazione
     */
	public int getTabSize() {
		return scanner.getTabWidth();
	}

	/**
     * Restituisce la lista degli errori semantici.
     * 
     * @return lista degli errori semantici
     */
	public List<SemanticError> getSemanticErrors() {
		return semanticErrors;
	}

	/**
     * Restituisce il log del compilatore.
     * 
     * @return log del compilatore
     */
	@Override
	public String toString() {
		return log.toString();
	}

	/**
     * Esegue la compilazione del programma.
     * Questo metodo esegue tutte le fasi del compilatore: analisi lessicale, sintattica, 
     * semantica e generazione del codice dc.
     * 
     * @return codice dc
     * @throws SyntacticException Se si verifica un errore lessicale o sintattico
     * @throws SemanticException Se si verifica un errore semantico
     * @throws CompilerException Se si verifica un errore durante la compilazione
     */
	public String compile() throws CompilerException {
		try {
			program = parser.parse();
			appendToLog(scanner.toString());
			appendToLog(parser.toString());	
			
		} catch (SyntacticException e) {
			appendToLog(scanner.toString());
			appendToLog(parser.toString());			

			throw e;
		}

		program.accept(typeCheck);
		semanticErrors.addAll(typeCheck.getErrors());
		appendToLog(typeCheck.toString());
			
		program.accept(initCheck);
		semanticErrors.addAll(initCheck.getErrors());
		appendToLog(initCheck.toString());
			
		if (removeUnusedIds) {
			program.accept(usedIdsMarker);
			appendToLog(usedIdsMarker.toString());
			
			program.accept(unusedIdsRemover);
			appendToLog(unusedIdsRemover.toString());
		}
			
		program.accept(codeGenerator);
		semanticErrors.addAll(codeGenerator.getErrors());
		appendToLog(codeGenerator.toString());
			
		appendToLog(symbolTable.toString());
			
		if (!semanticErrors.isEmpty()) throw new SemanticException(semanticErrors, "errori semantici"); 
		
		return codeGenerator.getCode();
	}
	
	/**
     * Aggiunge il messaggio al log.
     * 
     * @param log Il messaggio da aggiungere
     */
	private void appendToLog(String message) {
		log.append(message).append('\n');
	}

}
