package compiler;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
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
	 * Nome del file di output predefinito 
	 */
	public static final String DEFAULT_OUTPUT_FILE_NAME = "a.dc";
	
	/** 
	 * Opzione predefinita per rimuovere o meno le variabili inutilizzate 
	 */
	public static final boolean DEFAULT_REMOVE_UNUSED_IDS_OPTION = false;
	
	
	
	/** 
	 * Flag per determinare se rimouvere o meno le variabili inutilizzate 
	 */
	private final boolean removeUnusedIds;
	
	/** 
	 * Nome del file di output 
	 */
	private final String outputFileName;
	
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
	public Compiler(String inputFileName, int tabWidth, String outputFileName, boolean removeUnusedIds) throws CompilerException {
		
		if (inputFileName == null)  throw new CompilerException("inputFileName non puo' essere null");
		if (outputFileName == null) throw new CompilerException("outputFileName non puo' essere null");
		
		this.outputFileName   = outputFileName;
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
					  					  .append("file input  = ").append(inputFileName).append('\n')
					  					  .append("file output = ").append(outputFileName).append('\n')
					  					  .append("tab         = ").append(getTabSize()).append('\n');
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

	/**
     * Restituisce il nome del file di output.
     * 
     * @return Nome del file di output
     */
	public String getOutputFileName() {
		return outputFileName;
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
	public void compile() throws CompilerException {
		try {
			program = parser.parse();
			logMessage(scanner.toString());
			logMessage(parser.toString());	
			
		} catch (SyntacticException e) {
			logMessage(scanner.toString());
			logMessage(parser.toString());			

			displaySyntacticError(e);
			return;
		}

		program.accept(typeCheck);
		semanticErrors.addAll(typeCheck.getErrors());
		logMessage(typeCheck.toString());
			
		program.accept(initCheck);
		semanticErrors.addAll(initCheck.getErrors());
		logMessage(initCheck.toString());
			
		if (removeUnusedIds) {
			program.accept(unusedIdsRemover);
			logMessage(unusedIdsRemover.toString());
		}
			
		program.accept(codeGenerator);
		semanticErrors.addAll(codeGenerator.getErrors());
		logMessage(codeGenerator.toString());
			
		logMessage(symbolTable.toString());
			
		if (semanticErrors.isEmpty()) {
			writeFile(codeGenerator.getCode());
			logMessage("Compilazione terminata");
		}
		else displaySemanticErrors();
	}

	/**
     * Legge il contenuto del file sorgente.
     * 
     * @return Lista di righe lette dal file sorgente
     * @throws CompilerException Se c'e' un errore nella lettura del file
     */
	private List<String> readFile() throws CompilerException {
		List<String> lines = new ArrayList<>();

		try (BufferedReader reader = new BufferedReader(new FileReader(getInputFileName()))) {
			String line;
			while ((line = reader.readLine()) != null) lines.add(line);
			
		} catch (IOException e) {
			throw new CompilerException(e.getMessage(), e);
		}

		return lines;
	}

	/**
     * Scrive il codice generato nel file di output.
     * 
     * @param code Il codice generato da scrivere nel file
     * @throws CompilerException Se c'e' un errore durante la scrittura del file
     */
	private void writeFile(String code) throws CompilerException {
		try (BufferedWriter writer = new BufferedWriter(new FileWriter(outputFileName))) {
			writer.write(code);
		} catch (IOException e) {
			throw new CompilerException(e.getMessage(), e);
		}
	}

	/**
     * Mostra gli errori di compilazione, stampando i dettagli e il codice sorgente con i puntatori sugli errori.
     * 
     * @throws CompilerException Se c'e' un errore nella lettura del file
     */
	private void displaySemanticErrors() throws CompilerException {
		List<String> lines = readFile();
		
		System.err.println("Compilazione fallita\n");

		semanticErrors.sort(SemanticError::compareTo);
		
		for (SemanticError error : semanticErrors) {
			int errorLine = error.getLine();
			int errorColumn = error.getColumn();
			String errorMessage = error.toString();
			
			printErrorLine(lines.get(errorLine - 1), errorColumn);

			System.err.println(errorMessage + "\n\n");
		}
	}

	private void displaySyntacticError(SyntacticException e) throws CompilerException {
		List<String> lines = readFile();
		
		System.err.println("Compilazione fallita\n");

		int errorLine = e.getLine();
		int errorColumn = e.getColumn();
		String errorMessage = e.getMessage();
			
		if (errorLine >= 1 && errorColumn >= 1) printErrorLine(lines.get(errorLine - 1), errorColumn);
			
		System.err.println(errorMessage + "\n\n");
	}
	
	private void printErrorLine(String line, int errorColumn) {
		int currentColumn = 1;
		int tabWidth = getTabSize();

		StringBuilder expandedTabsLine = new StringBuilder();
		for (char c : line.toCharArray()) {
			if (c == '\t') {
				int spacesToAdd = tabWidth - ((currentColumn - 1) % tabWidth);
				expandedTabsLine.append(" ".repeat(spacesToAdd));
				currentColumn += spacesToAdd;
			} else {
				expandedTabsLine.append(c);
				++currentColumn;
			}
		}
		System.err.println(expandedTabsLine.toString());

		StringBuilder pointerLine = new StringBuilder();
		for (int i = 0; i < errorColumn - 1; ++i) pointerLine.append(" ");
		pointerLine.append("^");

		System.err.println(pointerLine.toString());
	}
	
	/**
     * Stampa il log se l'opzione e' attivata.
     * 
     * @param log Il messaggio da stampare
     */
	private void logMessage(String message) {
		log.append(message).append('\n');
	}

}
