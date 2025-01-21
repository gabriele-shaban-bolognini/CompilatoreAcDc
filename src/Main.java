import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import compiler.Compiler;
import compiler.CompilerException;
import parser.SyntacticException;
import scanner.Scanner;
import visitor.SemanticError;

/**
 * Classe che gestisce le opzioni da linea di comando ed esegue la compilazione del file di input.
 * 
 * @see Compiler
 * @see CompilerException
 * @author Gabriele Shaban Bolognini [Matricola: 20050322]
 */
public class Main {
	
	private static final boolean DEFAULT_PRINT_LOG_OPTION = false;
	
	/** 
	 * Messaggio di aiuto. 
	 */
	private static final String HELP_MESSAGE = 
			"\nUtilizzo: java -jar " + System.getProperty("java.class.path") + " <input_file> [opzioni]\n"
		  + "Opzioni:\n"
		  + "  -l          		Stampa log\n"
		  + "  -t <dimensione>	Imposta dimensione tab (default: " + Scanner.DEFAULT_TAB_WIDTH + ")\n"
		  + "  -o <file>   		Imposta file di output\n"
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
	
	private static boolean removeUnusedIds;

	/**
     * Punto di ingresso del programma. Analizza gli argomenti della linea di comando,
     * configura il compilatore e avvia il processo di compilazione.
     * 
     * @param args gli argomenti della linea di comando
     */
	public static void main(String[] args) {
		if (!parseArgs(args)) return;
		
		try {
			
			try {
				compiler = new Compiler(inputFileName, tabWidth, removeUnusedIds);
				
			} catch (CompilerException e) {
				System.err.println("Compilazione fallita\n\n" + e.getMessage() + "\n");
				
				return;
			}
			
			try {
				writeFile(compiler.compile());
				
			} catch (SyntacticException e) {
				if (printLog) System.out.println(compiler.toString());
				displaySyntacticError(e);
				
				return;
				
			} catch (CompilerException e) {
				if (printLog) System.out.println(compiler.toString());
				displaySemanticErrors(compiler.getSemanticErrors());
				
				return;
			}
			
			if (printLog) System.out.println(compiler.toString());
			System.out.println("Compilazione terminata\n\nfile generato: " + outputFileName + "\n");
			
		} catch (IOException e) {
			System.err.println("ERRORE: " + e.getMessage());
		}
	}
	
	/**
     * Analizza gli argomenti passati dalla linea di comando e imposta i valori delle opzioni.
     * 
     * @param args gli argomenti della linea di comando
     * @return {@code true} se gli argomenti sono stati analizzati correttamente, altrimenti {@code false}
     */
	private static boolean parseArgs(String[] args) {
		if (args.length == 0) return printHelp();

		for (String arg : args) if (arg.equals("-h")) return printHelp();
        
        inputFileName 	= args[0]; 
    	printLog 		= DEFAULT_PRINT_LOG_OPTION;
    	tabWidth 		= Scanner.DEFAULT_TAB_WIDTH; 
    	outputFileName 	= Compiler.DEFAULT_OUTPUT_FILE_NAME;
    	removeUnusedIds = Compiler.DEFAULT_REMOVE_UNUSED_IDS_OPTION;

        for (int i = 1; i < args.length; ++i) {
        	switch (args[i]) {
        		case "-l":
        			printLog = !printLog;
        			break;
        			
        		case "-t":
        			if (i + 1 >= args.length) {
        				System.err.println("ERRORE: dimensione tab (-t) richiede un valore");
        				return printHelp();
        			}
        		
        			try {
        				tabWidth = Integer.parseInt(args[++i]);
        				
        				if (tabWidth < 1) throw new NumberFormatException();
        				
        			} catch (NumberFormatException e) {
        				System.err.println("ERRORE: dimensione tab (-t) deve essere un numero intero maggiore di 0");
        				return printHelp();
        			}
        			break;
        			
        		case "-o": 
        			if (i + 1 >= args.length) {
        				System.err.println("ERRORE: output file (-o) richiede un valore");
        				return printHelp();
        			}
        		
        			outputFileName = args[++i];
        			break;
        			
        		case "-r":
        			removeUnusedIds = !removeUnusedIds;
        			break;
        			
        		default:
        			System.err.println("ERRORE: opzione sconosciuta " + args[i]);
        			return printHelp();
        	}
        }
        
        return true;
	}
	
	/**
     * Stampa il messaggio di aiuto.
     * 
     * @return {@code false} poiche' il programma termina dopo aver stampato il messaggio di aiuto
     */
    private static boolean printHelp() {
        System.out.println(HELP_MESSAGE);
        
        return false;
    }
    
    /**
     * Legge il contenuto del file sorgente.
     * 
     * @return Lista di righe lette dal file sorgente
     * @throws IOException 
     * @throws CompilerException Se c'e' un errore nella lettura del file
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
     * @param code Il codice generato da scrivere nel file
	 * @throws IOException 
     */
	private static void writeFile(String code) throws IOException {
		try (BufferedWriter writer = new BufferedWriter(new FileWriter(outputFileName))) {
			writer.write(code);
		} 
	}

	/**
     * Mostra gli errori di compilazione, stampando i dettagli e il codice sorgente con i puntatori sugli errori.
	 * @throws IOException 
     */
	private static void displaySemanticErrors(List<SemanticError> semanticErrors) throws IOException {
		List<String> lines = readFile();
		
		semanticErrors.sort(SemanticError::compareTo);

		System.err.println("Compilazione fallita\n");
		
		for (SemanticError error : semanticErrors) {
			printErrorLine(lines.get(error.getLine() - 1), error.getColumn());
			System.err.println(error.toString() + "\n\n");
		}
	}

	private static void displaySyntacticError(SyntacticException e) throws IOException {
		int errorLine   = e.getLine();
		int errorColumn = e.getColumn();
		
		System.err.println("Compilazione fallita\n");
		
		if (errorLine >= 1 && errorColumn >= 1) printErrorLine(readFile().get(errorLine - 1), errorColumn);

		System.err.println(e.getMessage() + "\n\n");
	}
	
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
    
