import java.nio.file.Path;

import compiler.Compiler;
import compiler.CompilerException;
import scanner.Scanner;

public class Main {
	
	private static final String HELP_MESSAGE = 
			"\nUtilizzo: java -jar " + Path.of(System.getProperty("java.class.path")).getFileName().toString() +" <input_file> [opzioni]\n"
		  + "Opzioni:\n"
		  + "  -l          		Stampa log\n"
		  + "  -t <dimensione>	Imposta dimensione tab (default: " + Scanner.DEFAULT_TAB_WIDTH + ")\n"
		  + "  -o <file>   		Imposta file di output\n"
		  + "  -h          		Stampa questo messaggio\n";
	
	
	
	private static Compiler compiler;
	private static String 	inputFileName;
	private static boolean 	printLog;
	private static int 		tabSize;
	private static String 	outputFileName;

	public static void main(String[] args) {
		if (!parseArgs(args)) return;
		
		try {
			compiler = new Compiler(inputFileName, printLog, tabSize, outputFileName);
			compiler.compile();
			
		} catch (CompilerException e) {
			System.err.println("Compilazione fallita\n\n" + e.getMessage() + "\n");
		}
	}
	
	private static boolean parseArgs(String[] args) {
		if (args.length == 0) return printHelp();

		for (String arg : args) if (arg.equals("-h")) return printHelp();
        
        inputFileName 	= args[0]; 
    	printLog 		= false;
    	tabSize 		= Scanner.DEFAULT_TAB_WIDTH; 
    	outputFileName 	= Compiler.DEFAULT_OUTPUT_FILE_NAME;

        for (int i = 1; i < args.length; ++i) {
        	switch (args[i]) {
        		case "-l":
        			printLog = true;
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
        			
        		default:
        			System.err.println("ERRORE: opzione sconosciuta " + args[i]);
        			return printHelp();
        	}
        }
        
        return true;
	}
	
    private static boolean printHelp() {
        System.out.println(HELP_MESSAGE);
        
        return false;
    }
    
}
    
