package test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import abstractSyntaxTree.NodeProgram;
import parser.Parser;
import scanner.Scanner;
import symbolTable.SymbolTable;
import visitor.InitializationCheckingVisitor;
import visitor.TypeCheckingVisitor;
import visitor.UsedIdsMarkerVisitor;

/**
 * Classe di test per {@link UsedIdsMarkerVisitor}
 * 
 * @see UsedIdsMarkerVisitor
 * @author Gabriele Shaban Bolognini [Matricola: 20050322]
 */
class TestUsedIdsMarker {

	private static final String TEST_FOLDER = "src/test/data/testUsedIdsMarker/";
	
	private static String getTestFilePath(String fileName) {
		return TEST_FOLDER.concat(fileName).replace('/', File.separatorChar);
	}
	
	
	
	private SymbolTable						symbolTable;
	private NodeProgram 					program;
	private TypeCheckingVisitor 			typeCheck;
	private InitializationCheckingVisitor 	initCheck;
	private UsedIdsMarkerVisitor 			usedIdsMarker;
	
	private void parseProgram(String fileName) {
		assertDoesNotThrow(() -> program = new Parser(new Scanner(getTestFilePath(fileName))).parse());
	}
	
	@BeforeEach
	void initialize() {
		symbolTable = new SymbolTable();
		
		assertDoesNotThrow(() -> {
			typeCheck  	  = new TypeCheckingVisitor(symbolTable);
			initCheck 	  = new InitializationCheckingVisitor(symbolTable);
			usedIdsMarker = new UsedIdsMarkerVisitor(symbolTable);
		});
	}

	@Test
	void testUsedIdsMarker1() {
		parseProgram("test1.txt");
		
		assertDoesNotThrow(() -> {
			program.accept(typeCheck);
			program.accept(initCheck);
			program.accept(usedIdsMarker);
		});
		
		assertEquals(0, typeCheck.getErrors().size());
		assertEquals(0, initCheck.getErrors().size());
		
		assertEquals(7, symbolTable.size());
		assertDoesNotThrow(() -> {
			assertTrue(symbolTable.get("a").isUsed());
			assertTrue(symbolTable.get("b").isUsed());
			assertTrue(symbolTable.get("c").isUsed());
			assertTrue(symbolTable.get("d").isUsed());
			assertFalse(symbolTable.get("e").isUsed());
			assertFalse(symbolTable.get("f").isUsed());
			assertTrue(symbolTable.get("hello").isUsed());
		});
	}

	@Test
	void testUsedIdsMarker2() {
		parseProgram("test2.txt");
		
		assertDoesNotThrow(() -> {
			program.accept(typeCheck);
			program.accept(initCheck);
			program.accept(usedIdsMarker);
		});
		
		assertEquals(0, typeCheck.getErrors().size());
		assertEquals(0, initCheck.getErrors().size());
		
		assertEquals(6, symbolTable.size());
		assertDoesNotThrow(() -> {
			assertFalse(symbolTable.get("hello_world").isUsed());
			assertFalse(symbolTable.get("t").isUsed());
			assertTrue(symbolTable.get("_a_").isUsed());
			assertTrue(symbolTable.get("_b_").isUsed());
			assertFalse(symbolTable.get("c").isUsed());
			assertFalse(symbolTable.get("a").isUsed());
		});
	}
	
	@Test
	void testUsedIdsMarker3() {
		parseProgram("test3.txt");
		
		assertDoesNotThrow(() -> {
			program.accept(typeCheck);
			program.accept(initCheck);
			program.accept(usedIdsMarker);
		});
		
		assertEquals(0, typeCheck.getErrors().size());
		assertEquals(0, initCheck.getErrors().size());
		
		assertEquals(6, symbolTable.size());
		assertDoesNotThrow(() -> {
			assertTrue(symbolTable.get("hello_world").isUsed());
			assertTrue(symbolTable.get("t").isUsed());
			assertTrue(symbolTable.get("_a_").isUsed());
			assertTrue(symbolTable.get("_b_").isUsed());
			assertTrue(symbolTable.get("c").isUsed());
			assertTrue(symbolTable.get("d").isUsed());
		});
	}
}
