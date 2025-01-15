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
import visitor.TypeCheckingVisitor;
import visitor.Visitor;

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
	 * Opzione predefinita per stampare o meno il log 
	 */
	public static final boolean DEFAULT_PRINT_LOG_OPTION = false;
	
	
	
	/** 
	 * Nome del file sorgente 
	 */
	private final String inputFileName;
	
	/** 
	 * Flag per determinare se stampare il log 
	 */
	private final boolean printLog;
	
	/** 
	 * Larghezza della tabulazione 
	 */
	private final int tabWidth;
	
	/** 
	 * Nome del file di output 
	 */
	private final String outputFileName;
	
	/** 
	 * Lista degli errori del compilatore 
	 */
	private final List<CompilerError> errors;
	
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
	 * Visitor per la generazione del codice 
	 */
	private final CodeGeneratorVisitor codeGenerator;
	
	/** 
	 * Array di Visitor per i controlli semantici 
	 */
	private final Visitor[] checkingVisitors;
	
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
	public Compiler(String inputFileName, boolean printLog, int tabWidth, String outputFileName) throws CompilerException {
		
		if (inputFileName == null)  throw new CompilerException("inputFileName non puo' essere null");
		if (outputFileName == null) throw new CompilerException("outputFileName non puo' essere null");
		
		this.inputFileName 	  = inputFileName;
		this.printLog 		  = printLog;
		this.tabWidth 	      = tabWidth;
		this.outputFileName   = outputFileName;
		this.errors 		  = new ArrayList<>();
		this.scanner	  	  = new Scanner(inputFileName, tabWidth);
		this.parser 	  	  = new Parser(scanner);
		this.symbolTable	  = new SymbolTable();
		this.registers	      = new Registers();
		this.codeGenerator	  = new CodeGeneratorVisitor(symbolTable);
		this.checkingVisitors = new Visitor[] { new TypeCheckingVisitor(symbolTable, registers), new InitializationCheckingVisitor(symbolTable) };
	}
	
	/**
     * Costruttore del compilatore con parametri personalizzati e tabulazione predefinita.
     * 
     * @param inputFileName Nome del file sorgente
     * @param printLog Flag per determinare se stampare il log
     * @param outputFileName Nome del file di output
     * @throws CompilerException Se c'e' un errore durante la creazione del compilatore
     */
	public Compiler(String inputFileName, boolean printLog, String outputFileName) throws CompilerException {
		this(inputFileName, printLog, Scanner.DEFAULT_TAB_WIDTH, outputFileName);
	}
	
	/**
     * Costruttore del compilatore con parametri personalizzati e nome del file di output predefinito.
     * 
     * @param inputFileName Nome del file sorgente
     * @param printLog Flag per determinare se stampare il log
     * @param tabWidth Larghezza della tabulazione
     * @throws CompilerException Se c'e' un errore durante la creazione del compilatore
     */
	public Compiler(String inputFileName, boolean printLog, int tabWidth) throws CompilerException {
		this(inputFileName, printLog, tabWidth, DEFAULT_OUTPUT_FILE_NAME);
	}
	
	/**
     * Costruttore del compilatore con parametri personalizzati. Tabulazione e nome del file di output predefiniti.
     * 
     * @param inputFileName Nome del file sorgente
     * @param printLog Flag per determinare se stampare il log
     * @throws CompilerException Se c'e' un errore durante la creazione del compilatore
     */
	public Compiler(String inputFileName, boolean printLog) throws CompilerException {
		this(inputFileName, printLog, Scanner.DEFAULT_TAB_WIDTH, DEFAULT_OUTPUT_FILE_NAME);
	}
	
	/**
     * Costruttore del compilatore con parametri personalizzati e flag per determinare se stampare il log predefinito.
     * 
     * @param inputFileName Nome del file sorgente
     * @param tabWidth Larghezza della tabulazione
     * @param outputFileName Nome del file di output
     * @throws CompilerException Se c'e' un errore durante la creazione del compilatore
     */
	public Compiler(String inputFileName, int tabWidth, String outputFileName) throws CompilerException {
		this(inputFileName, DEFAULT_PRINT_LOG_OPTION, tabWidth, outputFileName);
	}
	
	/**
     * Costruttore del compilatore con parametri personalizzati. 
     * Flag per determinare se stampare il log e nome del file di output predefiniti.
     * 
     * @param inputFileName Nome del file sorgente
     * @param tabWidth Larghezza della tabulazione
     * @throws CompilerException Se c'e' un errore durante la creazione del compilatore
     */
	public Compiler(String inputFileName, int tabWidth) throws CompilerException {
		this(inputFileName, DEFAULT_PRINT_LOG_OPTION, tabWidth, DEFAULT_OUTPUT_FILE_NAME);
	}
	
	/**
     * Costruttore del compilatore con parametri personalizzati. 
     * Flag per determinare se stampare il log, tabulazione  e nome del file di output predefiniti.
     * 
     * @param inputFileName Nome del file sorgente
     * @param outputFileName Nome del file di output
     * @throws CompilerException Se c'e' un errore durante la creazione del compilatore
     */
	public Compiler(String inputFileName, String outputFileName) throws CompilerException {
		this(inputFileName, DEFAULT_PRINT_LOG_OPTION, Scanner.DEFAULT_TAB_WIDTH, DEFAULT_OUTPUT_FILE_NAME);
	}
	
	/**
     * Costruttore del compilatore con parametri predefiniti.
     * 
     * @param inputFileName Nome del file sorgente
     * @throws CompilerException Se c'e' un errore durante la creazione del compilatore
     */
	public Compiler(String inputFileName) throws CompilerException {
		this(inputFileName, DEFAULT_PRINT_LOG_OPTION, Scanner.DEFAULT_TAB_WIDTH, DEFAULT_OUTPUT_FILE_NAME);
	}
	
	/**
     * Restituisce il nome del file sorgente.
     * 
     * @return Nome del file sorgente
     */
	public String getInputFileName() {
		return inputFileName;
	}

	/**
     * Restituisce se il log deve essere stampato o meno.
     * 
     * @return {@code true} se il log deve essere stampato, {@code false} altrimenti
     */
	public boolean isLogPrinted() {
		return printLog;
	}

	/**
     * Restituisce la larghezza della tabulazione.
     * 
     * @return Larghezza della tabulazione
     */
	public int getTabSize() {
		return tabWidth;
	}

	/**
     * Restituisce il nome del file di output.
     * 
     * @return Nome del file di output
     */
	public String getOutputFileName() {
		return outputFileName;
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
		
		} catch (SyntacticException e) {
			printLog(scanner.toString());
			printLog(parser.toString());			

			errors.addAll(scanner.getErrors());
			errors.addAll(parser.getErrors());
			displayErrors();
			
			return;
		}
		
		printLog(scanner.toString());
		printLog(parser.toString());	

		for (Visitor visitor : checkingVisitors) {
			program.accept(visitor);
			errors.addAll(visitor.getErrors());
			printLog(visitor.toString());
		}
		
		printLog(symbolTable.toString());
			
		if (!errors.isEmpty()) {
			errors.sort((err1, err2) -> err1.compareTo(err2));
			displayErrors();
			
			return;
		}
		
		program.accept(codeGenerator);
		printLog(codeGenerator.toString());
		writeFile(codeGenerator.getCode());
		
		System.out.println("Compilazione terminata\n\nfile generato = " + outputFileName);
	}

	/**
     * Legge il contenuto del file sorgente.
     * 
     * @return Lista di righe lette dal file sorgente
     * @throws CompilerException Se c'e' un errore nella lettura del file
     */
	private List<String> readFile() throws CompilerException {
		List<String> lines = new ArrayList<>();

		try (BufferedReader reader = new BufferedReader(new FileReader(inputFileName))) {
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
     * @throws CompilerException Se c'e' un errore nel leggere o visualizzare gli errori
     */
	private void displayErrors() throws CompilerException {
		List<String> lines = readFile();
		
		System.err.println("Compilazione fallita\n");

		for (CompilerError error : errors) {
			int errorLine = error.getLine();
			int errorColumn = error.getColumn();
			String errorMessage = error.toString();
			String originalLine = lines.get(errorLine - 1);
			int currentColumn = 1;

			StringBuilder expandedTabsLine = new StringBuilder();
			for (char c : originalLine.toCharArray()) {
				if (c == '\t') {
					int spacesToAdd = tabWidth - ((currentColumn - 1) % tabWidth);
					expandedTabsLine.append(" ".repeat(spacesToAdd));
					currentColumn += spacesToAdd;
				} else {
					expandedTabsLine.append(c);
					currentColumn++;
				}
			}
			System.err.println(expandedTabsLine.toString());

			StringBuilder pointerLine = new StringBuilder();
			for (int i = 0; i < errorColumn - 1; ++i) pointerLine.append(" ");
			pointerLine.append("^");
			
			System.err.println(pointerLine.toString());

			System.err.println(errorMessage + "\n\n");
		}
	}

	/**
     * Stampa il log se l'opzione e' attivata.
     * 
     * @param log Il messaggio da stampare
     */
	private void printLog(String log) {
		if (printLog) System.out.println(log);
	}

}
