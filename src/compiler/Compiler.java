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

/**
 * Classe che rappresenta un compilatore che legge un file sorgente, esegue la fase di analisi lessicale,  
 * sintattica, semantica e genera il codice dc.
 * 
 * @see Scanner
 * @see Parser
 * @see TypeCheckingVisitor
 * @see InitializationCheckingVisitor
 * @see CodeGeneratorVisitor
 * @see CompilerException
 * @author Gabriele Shaban Bolognini [Matricola: 20050322]
 */
public class Compiler {
	
	/** 
	 * Opzione predefinita per rimuovere o meno le variabili inutilizzate 
	 */
	public static final boolean DEFAULT_REMOVE_UNUSED_IDS_OPTION = false;
	
	
	
	/** 
	 * Flag per determinare se rimouvere o meno le variabili inutilizzate 
	 */
	private final boolean removeUnusedIds;
	
	/** 
	 * Lista degli errori del compilatore 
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
	
	private final TypeCheckingVisitor typeCheck;

	private final InitializationCheckingVisitor initCheck;
	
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
     * @param printLog Flag per determinare se stampare il log
     * @param tabWidth Larghezza della tabulazione
     * @param outputFileName Nome del file di output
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
		this.unusedIdsRemover = new UnusedIdsRemoverVisitor(symbolTable);
		this.codeGenerator	  = new CodeGeneratorVisitor(symbolTable, registers);
		this.log 			  = new StringBuilder("+-------------------------------+\n")
					  					  .append("|           Compiler            |\n")
					  					  .append("+-------------------------------+\n")
					  					  .append("file = ").append(inputFileName).append('\n')
					  					  .append("tab  = ").append(getTabSize()).append("\n\n");
	}
	
	public Compiler(String inputFileName, int tabWidth) throws CompilerException {
		this(inputFileName, tabWidth, DEFAULT_REMOVE_UNUSED_IDS_OPTION);
	}
	
	public Compiler(String inputFileName, boolean removeUnusedIds) throws CompilerException {
		this(inputFileName, Scanner.DEFAULT_TAB_WIDTH, removeUnusedIds);
	}
	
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

	public List<SemanticError> getSemanticErrors() {
		return semanticErrors;
	}

	@Override
	public String toString() {
		return log.toString();
	}

	/**
     * Esegue la compilazione del programma.
     * Questo metodo esegue tutte le fasi del compilatore: analisi lessicale, sintattica, 
     * semantica, generazione del codice dc e del file di output.
     * 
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
			program.accept(unusedIdsRemover);
			appendToLog(unusedIdsRemover.toString());
		}
			
		program.accept(codeGenerator);
		semanticErrors.addAll(codeGenerator.getErrors());
		appendToLog(codeGenerator.toString());
			
		appendToLog(symbolTable.toString());
			
		if (!semanticErrors.isEmpty()) throw new CompilerException("errori semantici"); 
		
		return codeGenerator.getCode();
	}
	
	/**
     * Stampa il log se l'opzione e' attivata.
     * 
     * @param log Il messaggio da stampare
     */
	private void appendToLog(String message) {
		log.append(message).append('\n');
	}

}
