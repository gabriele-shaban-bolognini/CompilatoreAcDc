package test;

import static org.junit.jupiter.api.Assertions.*;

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

/**
 * Classe di test per {@link CodeGeneratorVisitor}
 * 
 * @see CodeGeneratorVisitor
 * @author Gabriele Shaban Bolognini [Matricola: 20050322]
 */
class TestCodeGenerator {

	private static final String TEST_FOLDER = "src/test/data/testCodeGenerator/";
	
	private static String getTestFilePath(String fileName) {
		return TEST_FOLDER.concat(fileName).replace('/', File.separatorChar);
	}
	
	
	
	private SymbolTable						symbolTable;
	private Registers 						registers;
	private NodeProgram 					program;
	private TypeCheckingVisitor 			typeCheck;
	private InitializationCheckingVisitor 	initCheck;
	private CodeGeneratorVisitor 			codeGen;
	
	private void parseProgram(String fileName) {
		assertDoesNotThrow(() -> program = new Parser(new Scanner(getTestFilePath(fileName))).parse());
	}
	
	@BeforeEach
	void initialize() {
		symbolTable = new SymbolTable();
		registers = new Registers();
		
		assertDoesNotThrow(() -> {
			typeCheck = new TypeCheckingVisitor(symbolTable);
			initCheck = new InitializationCheckingVisitor(symbolTable);
			codeGen = new CodeGeneratorVisitor(symbolTable, registers);
		});
	}
	
	@Test
	void testCodeGenerator1() {
		parseProgram("1_corretto.txt");
		
		assertDoesNotThrow(() -> {
			program.accept(typeCheck);
			program.accept(initCheck);
			program.accept(codeGen);
		});
		
		assertEquals(0, typeCheck.getErrors().size());
		assertEquals(0, initCheck.getErrors().size());
		assertEquals(0, codeGen.getErrors().size());
		assertEquals("3 5 k sa 0 k\n"
				   + "0 sb 0 k\n"
				   + "la 1 5 k + 0 k sa 0 k\n"
				   + "lb 1 7 3 / 0 k + 0 k * sb 0 k\n"
				   + "lb 5 k la - 0 k sa 0 k\n"
				   + "lb p P\n", 
				   codeGen.getCode());
	}

	@Test
	void testCodeGenerator2() {
		parseProgram("2_corretto.txt");
		
		assertDoesNotThrow(() -> {
			program.accept(typeCheck);
			program.accept(initCheck);
			program.accept(codeGen);
		});
		
		assertEquals(0, typeCheck.getErrors().size());
		assertEquals(0, initCheck.getErrors().size());
		assertEquals(0, codeGen.getErrors().size());
		assertEquals("5 sa 0 k\n"
				   + "4 5 k sb 0 k\n"
				   + "la 5 k 3.2 lb / 0 k - 0 k sb 0 k\n"
				   + "lb p P\n", 
				   codeGen.getCode());
	}
	
	@Test
	void testCodeGenerator3() {
		parseProgram("3_corretto.txt");
		
		assertDoesNotThrow(() -> {
			program.accept(typeCheck);
			program.accept(initCheck);
			program.accept(codeGen);
		});
		
		assertEquals(0, typeCheck.getErrors().size());
		assertEquals(0, initCheck.getErrors().size());
		assertEquals(0, codeGen.getErrors().size());
		assertEquals("8 sa 0 k\n"
				   + "10 sb 0 k\n"
				   + "9 5 k sc 0 k\n"
				   + "la lb 7 / 0 k + 0 k 5 k sc 0 k\n"
				   + "la lb - sa 0 k\n"
				   + "lc p P\n",
				   codeGen.getCode());
	}
	
	@Test
	void testCodeGenerator4() {
		parseProgram("3_generale.txt");
		
		assertDoesNotThrow(() -> {
			program.accept(typeCheck);
			program.accept(initCheck);
			program.accept(codeGen);
		});
		
		assertEquals(0, typeCheck.getErrors().size());
		assertEquals(0, initCheck.getErrors().size());
		assertEquals(0, codeGen.getErrors().size());
		assertEquals("5 3 + 0 k sa 0 k\n"
				   + "la 5 k 0.5 + 0 k sb 0 k\n"
				   + "la p P\n"
				   + "lb 4 5 k / sb 0 k\n"
				   + "lb p P\n"
				   + "lb 1 5 k - 0 k sc 0 k\n"
				   + "lc lb * sc 0 k\n"
				   + "lc p P\n",
				   codeGen.getCode());
	}

	@Test
	void testAssign() {
		parseProgram("1_assign.txt");
		
		assertDoesNotThrow(() -> {
			program.accept(typeCheck);
			program.accept(initCheck);
			program.accept(codeGen);
		});
		
		assertEquals(0, typeCheck.getErrors().size());
		assertEquals(0, initCheck.getErrors().size());
		assertEquals(0, codeGen.getErrors().size());
		assertEquals("1 6 / 0 k sa 0 k\n"
				   + "la p P\n",
				   codeGen.getCode());
	}
	
	@Test
	void testDivisioni() {
		parseProgram("2_divisioni.txt");
		
		assertDoesNotThrow(() -> {
			program.accept(typeCheck);
			program.accept(initCheck);
			program.accept(codeGen);
		});
		
		assertEquals(0, typeCheck.getErrors().size());
		assertEquals(0, initCheck.getErrors().size());
		assertEquals(0, codeGen.getErrors().size());
		assertEquals("0 sa 0 k\n"
				   + "la 1 + sa 0 k\n"
				   + "6 sb 0 k\n"
				   + "1.0 6 5 k / 0 k la lb / 0 k 5 k + 0 k sc 0 k\n"
				   + "la p P\n"
				   + "lb p P\n"
				   + "lc p P\n",
				   codeGen.getCode());
	}
	
	@Test
	void testRegistriFiniti() {
		parseProgram("4_registriFiniti.txt");
		
		assertDoesNotThrow(() -> {
			program.accept(typeCheck);
			program.accept(initCheck);
			program.accept(codeGen);
		});
		
		assertEquals(0, typeCheck.getErrors().size());
		assertEquals(0, initCheck.getErrors().size());
		assertEquals(1, codeGen.getErrors().size());
		assertEquals("[68:1] registri terminati (int _9)", codeGen.getErrors().get(0).toString());
	}
}
