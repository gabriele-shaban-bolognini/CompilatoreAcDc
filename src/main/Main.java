package main;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import compiler.Compiler;
import compiler.CompilerException;
import compiler.SemanticException;
import parser.SyntacticException;
import scanner.Scanner;
import visitor.SemanticError;

/**
 * Classe che gestisce le opzioni da linea di comando, esegue la compilazione del file di input e genera il file di output.
 * 
 * @see Compiler
 * @see SyntacticException
 * @see SemanticException
 * @see CompilerException
 * @author Gabriele Shaban Bolognini [Matricola: 20050322]
 */
public class Main {
	
	/** 
	 * Nome del file di output predefinito 
	 */
	private static final String DEFAULT_OUTPUT_FILE_NAME = "a.dc";
	
	/** 
	 * Opzione predefinita per la stampa del log. 
	 */
	private static final boolean DEFAULT_PRINT_LOG_OPTION = false;
	
	/** 
	 * Messaggio di aiuto. 
	 */
	private static final String HELP_MESSAGE = 
			"\nUtilizzo: java -jar " + System.getProperty("java.class.path") + " <input_file> [opzioni]\n"
		  + "Opzioni:\n"
		  + "  -l          		Stampa log\n"
		  + "  -t <dimensione>	Imposta dimensione tab (default: " + Scanner.DEFAULT_TAB_WIDTH + ")\n"
		  + "  -o <file>   		Imposta file di output (default: " + DEFAULT_OUTPUT_FILE_NAME + ")\n"
		  + "  -r            	Rimuove variabili inutilizzate\n"
		  + "  -h          		Stampa questo messaggio\n";
	
	
	
	/** 
	 * Compilatore. 
	 */
	private static Compiler compiler;
	
	/** 
	 * Nome del file di input da compilare. 
	 */
	private static String inputFileName;
	
	/** 
	 * Flag che indica se il log deve essere stampato. 
	 */
	private static boolean printLog;
	
	/** 
	 * Dimensione della tabulazione. 
	 */
	private static int tabWidth;
	
	/** 
	 * Nome del file di output generato dal compilatore. 
	 */
	private static String outputFileName;
	
	/** 
	 * Flag che indica se gli identificatori inutilizzati devono essere rimossi. 
	 */
	private static boolean removeUnusedIds;
	
	/**
	 * Codice dc generato dal compilatore.
	 */
	private static String code;

	/**
     * Punto di ingresso del programma. Analizza gli argomenti della linea di comando,
     * configura il compilatore e avvia il processo di compilazione. Se non ci sono 
     * errori genera il file di output.
     * 
     * @param args gli argomenti della linea di comando
     */
	public static void main(String[] args) {
		if (!parseArgs(args)) return;
			
		try {
			compiler = new Compiler(inputFileName, tabWidth, removeUnusedIds);
				
		} catch (CompilerException e) {
			System.err.println("Compilazione fallita\n\n" + e.getMessage() + "\n");
				
			return;
		}
		
		try {
			
			try {
				code = compiler.compile();
				
			} catch (SyntacticException e) {
				printLog();
				displaySyntacticError(e);
				
				return;
				
			} catch (SemanticException e) {
				printLog();
				displaySemanticErrors(e);
				
				return;
				
			} catch (CompilerException e) {
				printLog();
				System.err.println("ERRORE: " + e.getMessage());
				
				return;
			}
			
			writeFile();
			
		} catch (IOException e) {
			System.err.println("ERRORE: " + e.getMessage());
			
			return;
		}

		printLog();
		System.out.println("Compilazione terminata\n\nfile generato: " + outputFileName + "\n");
	}
	
	/**
     * Analizza gli argomenti passati dalla linea di comando e imposta i valori delle opzioni.
     * 
     * @param args gli argomenti della linea di comando
     * @return {@code true} se gli argomenti sono stati analizzati correttamente, altrimenti {@code false}
     */
	private static boolean parseArgs(String[] args) {
		if (args.length == 0) {
			printHelp();
			
			return false; 
		}

		for (String arg : args) if (arg.equals("-h")) {
			printHelp();
			
			return false; 
		}
        
        inputFileName 	= args[0]; 
    	printLog 		= DEFAULT_PRINT_LOG_OPTION;
    	tabWidth 		= Scanner.DEFAULT_TAB_WIDTH; 
    	outputFileName 	= DEFAULT_OUTPUT_FILE_NAME;
    	removeUnusedIds = Compiler.DEFAULT_REMOVE_UNUSED_IDS_OPTION;

        for (int i = 1; i < args.length; ++i) {
        	switch (args[i]) {
        		case "-l":
        			printLog = !printLog;
        			break;
        			
        		case "-t":
        			if (i + 1 >= args.length) {
        				System.err.println("ERRORE: dimensione tab (-t) richiede un valore");
        				printHelp();
        						
        				return false; 
        			}
        		
        			try {
        				tabWidth = Integer.parseInt(args[++i]);
        				
        				if (tabWidth < 1) throw new NumberFormatException();
        				
        			} catch (NumberFormatException e) {
        				System.err.println("ERRORE: dimensione tab (-t) deve essere un numero intero maggiore di 0");
        				printHelp();
						
        				return false; 
        			}
        			break;
        			
        		case "-o": 
        			if (i + 1 >= args.length) {
        				System.err.println("ERRORE: output file (-o) richiede un valore");
        				printHelp();
						
        				return false; 
        			}
        		
        			outputFileName = args[++i];
        			break;
        			
        		case "-r":
        			removeUnusedIds = !removeUnusedIds;
        			break;
        			
        		default:
        			System.err.println("ERRORE: opzione sconosciuta " + args[i]);
        			printHelp();
					
    				return false; 
        	}
        }
        
        return true;
	}
	
	/**
     * Stampa il messaggio di aiuto.
     */
    private static void printHelp() {
        System.out.println(HELP_MESSAGE);
    }
    
    /**
     * Stampa il log del compilatore.
     */
    private static void printLog() {
    	if (printLog) System.out.println(compiler.toString());
    }
    
    /**
     * Legge il contenuto del file sorgente.
     * 
     * @return Lista di righe lette dal file sorgente
     * @throws IOException se si verifica un errore nella lettura del file sorgente
     */
	private static List<String> readFile() throws IOException {
		List<String> lines = new ArrayList<>();

		try (BufferedReader reader = new BufferedReader(new FileReader(inputFileName))) {
			String line;
			while ((line = reader.readLine()) != null) lines.add(line);
		} 

		return lines;
	}

	/**
     * Scrive il codice generato nel file di output.
     * 
	 * @throws IOException se si verifica un errore nella scrittura del file
     */
	private static void writeFile() throws IOException {
		try (BufferedWriter writer = new BufferedWriter(new FileWriter(outputFileName))) {
			writer.write(code);
		} 
	}

	/**
     * Mostra gli errori semantici durante la compilazione.
     * 
     * @param semanticErrors la lista di errori semantici da visualizzare
     * @throws IOException se si verifica un errore nella lettura del file sorgente
     */
	private static void displaySemanticErrors(SemanticException e) throws IOException {
		List<SemanticError> semanticErrors = e.getErrors();
		List<String> lines = readFile();
		
		semanticErrors.sort(SemanticError::compareTo);

		System.err.println("Compilazione fallita\n");
		
		for (SemanticError error : semanticErrors) {
			printErrorLine(lines.get(error.getLine() - 1), error.getColumn());
			System.err.println(error.toString() + "\n\n");
		}
	}

	/**
     * Mostra un errore sintattico durante la compilazione.
     * 
     * @param e l'eccezione sintattica da visualizzare
     * @throws IOException se si verifica un errore nella lettura del file sorgente
     */
	private static void displaySyntacticError(SyntacticException e) throws IOException {
		int errorLine   = e.getLine();
		int errorColumn = e.getColumn();
		
		System.err.println("Compilazione fallita\n");
		
		if (errorLine >= 1 && errorColumn >= 1) printErrorLine(readFile().get(errorLine - 1), errorColumn);

		System.err.println(e.getMessage() + "\n\n");
	}
	
	/**
     * Stampa una riga del codice sorgente e un puntatore all'errore.
     * 
     * @param line la riga di codice sorgente
     * @param errorColumn la colonna dell'errore
     */
	private static void printErrorLine(String line, int errorColumn) {
		int currentColumn = 1;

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
    
}
    
