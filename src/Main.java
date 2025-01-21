import compiler.Compiler;
import compiler.CompilerException;
import scanner.Scanner;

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
	private static int tabSize;
	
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
			compiler = new Compiler(inputFileName, tabSize, outputFileName, removeUnusedIds);
			compiler.compile();
			
			if (printLog) System.out.println(compiler.toString());
			
			System.out.println("Compilazione terminata\n\nfile generato: " + outputFileName + "\n");
			
		} catch (CompilerException e) {
			System.err.println("Compilazione fallita\n\n" + e.getMessage() + "\n");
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
    	tabSize 		= Scanner.DEFAULT_TAB_WIDTH; 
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
        				tabSize = Integer.parseInt(args[++i]);
        				
        				if (tabSize < 1) throw new NumberFormatException();
        				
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
    
}
    
