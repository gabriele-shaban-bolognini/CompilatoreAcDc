package test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.File;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import abstractSyntaxTree.NodeProgram;
import parser.Parser;
import scanner.Scanner;
import symbolTable.Registers;
import symbolTable.SymbolTable;
import visitor.CodeGeneratorVisitor;
import visitor.InitializationCheckingVisitor;
import visitor.TypeCheckingVisitor;
import visitor.UnusedIdsRemoverVisitor;
import visitor.UsedIdsMarkerVisitor;

/**
 * Classe di test per {@link UnusedIdsRemoverVisitor}
 * 
 * @see UnusedIdsRemoverVisitor
 * @author Gabriele Shaban Bolognini [Matricola: 20050322]
 */
class TestUnusedIdsRemover {

	private static final String TEST_FOLDER = "src/test/data/testUnusedIdsRemover/";
	
	private static String getTestFilePath(String fileName) {
		return TEST_FOLDER.concat(fileName).replace('/', File.separatorChar);
	}
	
	
	
	private SymbolTable						symbolTable;
	private Registers						registers;
	private NodeProgram 					program;
	private TypeCheckingVisitor 			typeCheck;
	private InitializationCheckingVisitor 	initCheck;
	private UsedIdsMarkerVisitor 			usedIdsMarker;
	private UnusedIdsRemoverVisitor 		unusedIdsRemover;
	private CodeGeneratorVisitor 			codeGen;
	
	private void parseProgram(String fileName) {
		assertDoesNotThrow(() -> program = new Parser(new Scanner(getTestFilePath(fileName))).parse());
	}
	
	@BeforeEach
	void initialize() {
		symbolTable = new SymbolTable();
		registers   = new Registers();
		
		assertDoesNotThrow(() -> {
			typeCheck  	  	 = new TypeCheckingVisitor(symbolTable);
			initCheck 	  	 = new InitializationCheckingVisitor(symbolTable);
			usedIdsMarker 	 = new UsedIdsMarkerVisitor(symbolTable);
			unusedIdsRemover = new UnusedIdsRemoverVisitor(symbolTable);
			codeGen 		 = new CodeGeneratorVisitor(symbolTable, registers); 
		});
	}

	@Test
	void testUnusedIdsRemover1() {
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
			program.accept(unusedIdsRemover);
			program.accept(codeGen);
		});
		assertEquals(5, symbolTable.size());
		assertEquals("1 sa 0 k\n"
				   + "la 1 + 0 k sb 0 k\n"
				   + "la lb + 0 k 1 + 0 k sc 0 k\n"
				   + "lc sd 0 k\n"
				   + "ld p P\n"
				   + "[Hello World!\n"
				   + "] se 0 k\n"
				   + "le P\n", 
				   codeGen.getCode());
	}

	@Test
	void testUnusedIdsRemover2() {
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
			program.accept(unusedIdsRemover);
			program.accept(codeGen);
		});
		assertEquals(2, symbolTable.size());
		assertEquals("1 3 - 0 k sa 0 k\n"
				   + "1.54321 la 5 k + 0 k sb 0 k\n"
				   + "la p P\n"
				   + "lb p P\n"
				   + "lb 2 5 k + sb 0 k\n"
				   + "lb p P\n",
				   codeGen.getCode());
	}
	
	@Test
	void testUnusedIdsRemover3() {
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
			program.accept(unusedIdsRemover);
			program.accept(codeGen);
		});
		assertEquals(6, symbolTable.size());
		assertEquals("1 sb 0 k\n"
				  + "1 3 - 0 k sc 0 k\n"
				  + "1.54321 lc 5 k + 0 k sd 0 k\n"
				  + "12 lb + 0 k se 0 k\n"
				  + "[Hello World!\n"
				  + "] sa 0 k\n"
				  + "ld 2 5 k + sd 0 k\n"
				  + "le p P\n"
				  + "13 5 k ld + 0 k sf 0 k\n"
				  + "lf p P\n"
				  + "la P\n", 
				codeGen.getCode());
	}

}
