package test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.File;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import abstractSyntaxTree.NodeProgram;
import parser.Parser;
import scanner.Scanner;
import symbolTable.SymbolTable;
import visitor.InitializationCheckingVisitor;
import visitor.SemanticError;
import visitor.TypeCheckingVisitor;

/**
 * Classe di test per {@link InitializationCheckingVisitor} 
 * 
 * @see InitializationCheckingVisitor
 * @author Gabriele Shaban Bolognini [Matricola: 20050322]
 */
class TestInitializationChecking {

	private static final String TEST_FOLDER = "src/test/data/testInitializationChecking/";
	
	private static String getTestFilePath(String fileName) {
		return TEST_FOLDER.concat(fileName).replace('/', File.separatorChar);
	}
	
	
	
	private SymbolTable						symbolTable;
	private NodeProgram 					program;
	private TypeCheckingVisitor 			typeCheck;
	private InitializationCheckingVisitor 	initCheck;
	private List<SemanticError> 			errors;
	
	private void parseProgram(String fileName) {
		assertDoesNotThrow(() -> program = new Parser(new Scanner(getTestFilePath(fileName))).parse());
	}
	
	@BeforeEach
	void initialize() {
		symbolTable = new SymbolTable();
		
		assertDoesNotThrow(() -> {
			typeCheck = new TypeCheckingVisitor(symbolTable);
			initCheck = new InitializationCheckingVisitor(symbolTable);
		});
	}
	
	@Test
	void testInitializationChecking1() {
		parseProgram("1_corretto.txt");

		assertDoesNotThrow(() -> {
			program.accept(typeCheck);
			program.accept(initCheck);
		});
		
		
		assertEquals(0, typeCheck.getErrors().size());
		assertEquals(0, initCheck.getErrors().size());
	}

	@Test
	void testInitializationChecking2() {
		parseProgram("2_corretto.txt");

		assertDoesNotThrow(() -> {
			program.accept(typeCheck);
			program.accept(initCheck);
		});
		
		
		assertEquals(0, typeCheck.getErrors().size());
		assertEquals(0, initCheck.getErrors().size());
	}
	
	@Test
	void testInitializationChecking3() {
		parseProgram("3_corretto.txt");

		assertDoesNotThrow(() -> {
			program.accept(typeCheck);
			program.accept(initCheck);
		});
		
		assertEquals(0, typeCheck.getErrors().size());
		assertEquals(0, initCheck.getErrors().size());
	}
	
	@Test
	void testIntNonInizializzato() {
		parseProgram("4_intNonInizializzato.txt");

		assertDoesNotThrow(() -> {
			program.accept(typeCheck);
			program.accept(initCheck);
		});
		
		errors = initCheck.getErrors();
		
		assertEquals(0, typeCheck.getErrors().size());
		assertEquals(2, errors.size());
		assertEquals("[3:10] int b non inizializzato (dichiarato [1:11])", errors.get(0).toString());
		assertEquals("[5:6] int b non inizializzato (dichiarato [1:11])", errors.get(1).toString());
	}
	
	@Test
	void testFloatNonInizializzato() {
		parseProgram("5_floatNonInizializzato.txt");

		assertDoesNotThrow(() -> {
			program.accept(typeCheck);
			program.accept(initCheck);
		});
		
		errors = initCheck.getErrors();
		
		assertEquals(0, typeCheck.getErrors().size());
		assertEquals(2, errors.size());
		assertEquals("[3:10] float b non inizializzato (dichiarato [1:11])", errors.get(0).toString());
		assertEquals("[5:6] int c non inizializzato (dichiarato [1:19])", errors.get(1).toString());
	}
	
	@Test
	void testStringNonInizializzata() {
		parseProgram("6_stringNonInizializzata.txt");
		
		assertDoesNotThrow(() -> {
			program.accept(typeCheck);
			program.accept(initCheck);
		});
		errors = initCheck.getErrors();
		
		assertEquals(0, typeCheck.getErrors().size());
		assertEquals(1, errors.size());
		assertEquals("[3:7] string hello non inizializzato (dichiarato [1:1])", errors.get(0).toString());
	}
}
