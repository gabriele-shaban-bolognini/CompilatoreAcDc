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
import scanner.LexicalException;
import scanner.Scanner;
import symbolTable.Registers;
import symbolTable.SymbolTable;
import visitor.CodeGeneratorVisitor;
import visitor.InitializationCheckingVisitor;
import visitor.TypeCheckingVisitor;
import visitor.Visitor;
import visitor.VisitorException;

public class Compiler {
	
	public static final String DEFAULT_OUTPUT_FILE_NAME = "a.dc";
	public static final boolean DEFAULT_PRINT_LOG_OPTION = false;
	
	
	private final List<CompilerError> 	errors;
	private final SymbolTable			symbolTable;
	private final Registers				registers;
	private final String 				inputFileName;
	private final boolean 				printLog;
	private final int 					tabWidth;
	private final String 				outputFileName;
	private final Scanner				scanner;
	private final Parser				parser;
	private final Visitor[]				checkingVisitors;
	private final CodeGeneratorVisitor 	codeGenerator;
	private NodeProgram program;

	public Compiler(String inputFileName, boolean printLog, int tabWidth, String outputFileName) throws CompilerException {
		
		if (inputFileName == null)  throw new CompilerException("inputFileName non puo' essere null");
		if (outputFileName == null) throw new CompilerException("outputFileName non puo' essere null");
		
		try {
			this.scanner	  	  = new Scanner(inputFileName, tabWidth);
			this.parser 	  	  = new Parser(scanner);
			this.symbolTable	  = new SymbolTable();
			this.registers	      = new Registers();
			this.codeGenerator	  = new CodeGeneratorVisitor(symbolTable);
			this.checkingVisitors = new Visitor[] { new TypeCheckingVisitor(symbolTable, registers), new InitializationCheckingVisitor(symbolTable) };
			
		} catch (LexicalException | SyntacticException | VisitorException e) {
			throw new CompilerException(e.getMessage(), e);
		}
		
		this.errors 		= new ArrayList<>();
		this.inputFileName 	= inputFileName;
		this.printLog 		= printLog;
		this.tabWidth 	    = tabWidth;
		this.outputFileName = outputFileName;
	}
	
	
	public Compiler(String inputFileName, boolean printLog, String outputFileName) throws CompilerException {
		this(inputFileName, printLog, Scanner.DEFAULT_TAB_WIDTH, outputFileName);
	}
	
	public Compiler(String inputFileName, boolean printLog, int tabWidth) throws CompilerException {
		this(inputFileName, printLog, tabWidth, DEFAULT_OUTPUT_FILE_NAME);
	}
	
	public Compiler(String inputFileName, boolean printLog) throws CompilerException {
		this(inputFileName, printLog, Scanner.DEFAULT_TAB_WIDTH);
	}
	public Compiler(String inputFileName, int tabWidth, String outputFileName) throws CompilerException {
		this(inputFileName, DEFAULT_PRINT_LOG_OPTION, tabWidth, outputFileName);
	}
	
	public Compiler(String inputFileName, int tabWidth) throws CompilerException {
		this(inputFileName, DEFAULT_PRINT_LOG_OPTION, tabWidth, DEFAULT_OUTPUT_FILE_NAME);
	}
	
	public Compiler(String inputFileName, String outputFileName) throws CompilerException {
		this(inputFileName, DEFAULT_PRINT_LOG_OPTION, Scanner.DEFAULT_TAB_WIDTH, DEFAULT_OUTPUT_FILE_NAME);
	}
	
	public Compiler(String inputFileName) throws CompilerException {
		this(inputFileName, DEFAULT_PRINT_LOG_OPTION, Scanner.DEFAULT_TAB_WIDTH, DEFAULT_OUTPUT_FILE_NAME);
	}
	
	public String getInputFileName() {
		return inputFileName;
	}

	public boolean isLogPrinted() {
		return printLog;
	}

	public int getTabSize() {
		return tabWidth;
	}

	public String getOutputFileName() {
		return outputFileName;
	}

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

	private void writeFile(String code) throws CompilerException {
		try (BufferedWriter writer = new BufferedWriter(new FileWriter(outputFileName))) {
			writer.write(code);
		} catch (IOException e) {
			throw new CompilerException(e.getMessage(), e);
		}
	}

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

	private void printLog(String log) {
		if (printLog) System.out.println(log);
	}

}
