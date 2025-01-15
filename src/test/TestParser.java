package test;

import static org.junit.jupiter.api.Assertions.*;

import java.io.File;

import org.junit.jupiter.api.Test;

import parser.Parser;
import parser.SyntacticException;
import scanner.Scanner;

/**
 * Classe di test per {@link Parser}
 * 
 * @see Parser
 * @author Gabriele Shaban Bolognini [Matricola: 20050322]
 */
class TestParser {
	
	private static final String TEST_FOLDER = "src/test/data/testParser/";
	
	private static String getTestFilePath(String fileName) {
		return TEST_FOLDER.concat(fileName).replace('/', File.separatorChar);
	}
	
	private Parser parser;
	private SyntacticException ex;
	
	@Test
	void testConstructor() {
		assertDoesNotThrow(() -> new Parser(new Scanner(getTestFilePath("testParserCorretto1.txt"))));
		ex = assertThrows(SyntacticException.class, () -> new Parser(null));
		assertEquals("scanner non puo' essere null", ex.getMessage());
	}
	
	@Test
	void testParse() {
		assertDoesNotThrow(() -> {
			parser = new Parser(new Scanner(getTestFilePath("testParserCorretto1.txt")));
			parser.parse();
		});

		assertDoesNotThrow(() -> {
			parser = new Parser(new Scanner(getTestFilePath("testParserCorretto2.txt")));
			parser.parse();
		});
	}
	
	@Test
	void testParseExceptions() {
		ex = assertThrows(SyntacticException.class, () -> {
			parser = new Parser(new Scanner(getTestFilePath("testParserEcc_0.txt")));
			parser.parse();
		});
		assertEquals("token non riconosciuto: [1:4] <SEMI> (tipo token aspettato: ASSIGN)", ex.getMessage());
		
		ex = assertThrows(SyntacticException.class, () -> {
			parser = new Parser(new Scanner(getTestFilePath("testParserEcc_1.txt")));
			parser.parse();
		});
		assertEquals("espressione non riconosciuta: [2:9] <TIMES>", ex.getMessage());
		
		ex = assertThrows(SyntacticException.class, () -> {
			parser = new Parser(new Scanner(getTestFilePath("testParserEcc_2.txt")));
			parser.parse();
		});
		assertEquals("token non riconosciuto: [3:1] <INT, 1>", ex.getMessage());
		
		ex = assertThrows(SyntacticException.class, () -> {
			parser = new Parser(new Scanner(getTestFilePath("testParserEcc_3.txt")));
			parser.parse();
		});
		assertEquals("token non riconosciuto: [2:3] <PLUS> (tipo token aspettato: ASSIGN)", ex.getMessage());
		
		ex = assertThrows(SyntacticException.class, () -> {
			parser = new Parser(new Scanner(getTestFilePath("testParserEcc_4.txt")));
			parser.parse();
		});
		assertEquals("token non riconosciuto: [2:7] <INT, 1> (tipo token aspettato: ID)", ex.getMessage());
		
		ex = assertThrows(SyntacticException.class, () -> {
			parser = new Parser(new Scanner(getTestFilePath("testParserEcc_5.txt")));
			parser.parse();
		});
		assertEquals("token non riconosciuto: [3:7] <INT, 4> (tipo token aspettato: ID)", ex.getMessage());
		
		ex = assertThrows(SyntacticException.class, () -> {
			parser = new Parser(new Scanner(getTestFilePath("testParserEcc_6.txt")));
			parser.parse();
		});
		assertEquals("token non riconosciuto: [4:5] <TYFLOAT> (tipo token aspettato: ID)", ex.getMessage());
		
		ex = assertThrows(SyntacticException.class, () -> {
			parser = new Parser(new Scanner(getTestFilePath("testParserEcc_7.txt")));
			parser.parse();
		});
		assertEquals("token non riconosciuto: [2:7] <ASSIGN> (tipo token aspettato: ID)", ex.getMessage());
	}

}
