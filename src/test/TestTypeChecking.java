package test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import abstractSyntaxTree.NodeProgram;
import compiler.CompilerError;
import parser.Parser;
import scanner.Scanner;
import symbolTable.Registers;
import symbolTable.SymbolTable;
import visitor.TypeCheckingVisitor;

/**
 * Classe di test per {@link TestTypeChecking} 
 * 
 * @see TestTypeChecking
 * @author Gabriele Shaban Bolognini [Matricola: 20050322]
 */
class TestTypeChecking {
	
	private static final String TEST_FOLDER = "src/test/data/testTypeChecking/";
	
	private static String getTestFilePath(String fileName) {
		return TEST_FOLDER.concat(fileName).replace('/', File.separatorChar);
	}
	
	private SymbolTable			symbolTable;
	private Registers 			registers;
	private NodeProgram 		program;
	private TypeCheckingVisitor typeCheck;
	private List<CompilerError> errors;
	
	private void parseProgram(String fileName) {
		assertDoesNotThrow(() -> program = new Parser(new Scanner(getTestFilePath(fileName))).parse());
	}
	
	@BeforeEach
	void initialize() {
		symbolTable = new SymbolTable();
		registers = new Registers();
		
		assertDoesNotThrow(() -> typeCheck = new TypeCheckingVisitor(symbolTable, registers));
	}
	
	@Test
	void testTypeChecking1() {
		parseProgram("5_corretto.txt");
		program.accept(typeCheck);
		errors = typeCheck.getErrors();
		
		assertFalse(typeCheck.hasErrors());
		assertEquals(0, errors.size());
	}
	
	@Test
	void testTypeChecking2() {
		parseProgram("6_corretto.txt");
		program.accept(typeCheck);
		errors = typeCheck.getErrors();
		
		assertFalse(typeCheck.hasErrors());
		assertEquals(0, errors.size());
	}
	
	@Test
	void testTypeChecking3() {
		parseProgram("7_corretto.txt");
		program.accept(typeCheck);
		errors = typeCheck.getErrors();
		
		assertFalse(typeCheck.hasErrors());
		assertEquals(0, errors.size());
	}
	
	@Test
	void testDichiarazioniRipetute() {
		parseProgram("1_dicRipetute.txt");
		program.accept(typeCheck);
		errors = typeCheck.getErrors();
		
		assertTrue(typeCheck.hasErrors());
		assertEquals(1, errors.size());
		assertEquals("[3:1] int a e' gia' stato dichiarato (dichiarato [1:1])", errors.get(0).toString());
	}

	@Test
	void testIdNonDichiarato1() {
		parseProgram("2_idNonDec.txt");
		program.accept(typeCheck);
		errors = typeCheck.getErrors();
		
		assertTrue(typeCheck.hasErrors());
		assertEquals(1, errors.size());
		assertEquals("[5:1] b non e' definito", errors.get(0).toString());
	}

	@Test
	void testIdNonDichiarato2() {
		parseProgram("3_idNonDec.txt");
		program.accept(typeCheck);
		errors = typeCheck.getErrors();
		
		assertTrue(typeCheck.hasErrors());
		assertEquals(1, errors.size());
		assertEquals("[6:12] c non e' definito", errors.get(0).toString());
	}

	@Test
	void testTipoNonCompatibile() {
		parseProgram("4_tipoNonCompatibile.txt");
		program.accept(typeCheck);
		errors = typeCheck.getErrors();
		
		assertTrue(typeCheck.hasErrors());
		assertEquals(4, errors.size());
		assertEquals("[3:1] int b non e' compatibile con il valore assegnato", 		errors.get(0).toString());
		assertEquals("[5:1] int b non e' compatibile con il valore assegnato", 		errors.get(1).toString());
		assertEquals("[9:1] int b non e' compatibile con il valore assegnato", 		errors.get(2).toString());
		assertEquals("[11:1] float c non e' compatibile con il valore assegnato", 	errors.get(3).toString());
	}
	
}
