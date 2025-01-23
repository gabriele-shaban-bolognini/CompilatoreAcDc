package test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.util.List;

import org.junit.jupiter.api.Test;

import scanner.LexicalException;
import scanner.Scanner;

/**
 * Classe di test per {@link Scanner} 
 * 
 * @see Scanner
 * @author Gabriele Shaban Bolognini [Matricola: 20050322]
 */
class TestScanner {
	
	private static final String TEST_FOLDER = "src/test/data/testScanner/";
	
	private static String getTestFilePath(String fileName) {
		return TEST_FOLDER.concat(fileName).replace('/', File.separatorChar);
	}
	
	
	
	private Scanner scanner;
	private LexicalException ex;

	@Test
	void testConstructor() {
		assertDoesNotThrow(() -> {
			scanner = new Scanner(getTestFilePath("testGenerale.txt"));
			scanner.close();
			assertEquals(1, scanner.getLine());
			assertEquals(1, scanner.getColumn());
			assertEquals(Scanner.DEFAULT_TAB_WIDTH, scanner.getTabWidth());
		});
		
		assertDoesNotThrow(() -> {
			scanner = new Scanner(getTestFilePath("testGenerale.txt"), 2);
			scanner.close();
			assertEquals(1, scanner.getLine());
			assertEquals(1, scanner.getColumn());
			assertEquals(2, scanner.getTabWidth());
		});
		
		ex = assertThrows(LexicalException.class, () -> new Scanner(null));
		assertEquals("fileName non puo' essere null", ex.getMessage());
		
		ex = assertThrows(LexicalException.class, () -> new Scanner("fileInesistente.txt"));
		assertTrue(ex.getMessage().startsWith("errore apertura file: "));
		
		ex = assertThrows(LexicalException.class, () -> new Scanner("src/test/data/testScanner/testGenerale.txt", 0));
		assertEquals("tabWidth deve essere maggiore di 0", ex.getMessage());
	}

	@Test
	void testClose() {
		assertDoesNotThrow(() -> {
			scanner = new Scanner(getTestFilePath("testGenerale.txt"));
			scanner.close();
			
			ex = assertThrows(LexicalException.class, () -> scanner.nextToken());
			assertEquals("errore lettura file: scanner chiuso", ex.getMessage());
		});
	}
	
	@Test
	void testNextToken() {
		assertDoesNotThrow(() -> {
			scanner = new Scanner(getTestFilePath("testGenerale.txt"));
			
			List<String> expectedTokens = List.of(
					"[1:1] <TYINT>", "[1:5] <ID, temp>", "[1:10] <ASSIGN>", "[1:12] <INT, 1>", "[1:13] <SEMI>", 
					"[2:5] <ID, temp>", "[2:10] <OP_ASSIGN, +>", "[2:13] <INT, 5>", "[2:14] <SEMI>", 
					"[4:1] <TYINT>", "[4:5] <ID, a>", "[4:7] <ASSIGN>", "[4:9] <INT, 4>", "[4:10] <SEMI>", "[6:6] <ID, temp>", 
					"[6:11] <ASSIGN>", "[6:13] <ID, a>", "[6:15] <MINUS>", "[6:17] <ID, temp>", "[6:21] <SEMI>", 
					"[8:1] <TYFLOAT>", "[8:7] <ID, b>", "[8:8] <SEMI>",
					"[9:5] <ID, b>", "[9:7] <ASSIGN>", "[9:9] <ID, temp>", "[9:14] <PLUS>", "[9:16] <FLOAT, 3.2>", "[9:19] <SEMI>", 
					"[10:5] <PRINT>", "[10:11] <ID, b>", "[10:12] <SEMI>", 
					"[12:5] <TYFLOAT>", "[12:11] <ID, a1>", "[12:13] <SEMI>", "[12:17] <TYFLOAT>", "[12:23] <ID, b1>", "[12:25] <SEMI>", "[12:28] <TYINT>", "[12:32] <ID, c>", "[12:33] <SEMI>",
					"[14:5] <ID, a1>", "[14:8] <ASSIGN>", "[14:10] <ID, a1>", "[14:13] <PLUS>", "[14:15] <ID, b1>", "[14:18] <PLUS>", "[14:19] <ID, c>", "[14:20] <SEMI>", "[14:21] <EOF>");

			for (String token : expectedTokens) assertEquals(token, scanner.nextToken().toString());
			
			scanner.close();
		});
	}
	
	@Test
	void testPeekToken() {
		assertDoesNotThrow(() -> {
			scanner = new Scanner(getTestFilePath("testGenerale.txt"));
			
			assertEquals("[1:1] <TYINT>", 	  	scanner.peekToken().toString());
			assertEquals("[1:1] <TYINT>", 	  	scanner.peekToken().toString());
			assertEquals("[1:1] <TYINT>", 	  	scanner.nextToken().toString());

			assertEquals("[1:5] <ID, temp>",  	scanner.peekToken().toString());
			assertEquals("[1:5] <ID, temp>",  	scanner.peekToken().toString());
			assertEquals("[1:5] <ID, temp>",  	scanner.nextToken().toString());
			assertEquals("[1:10] <ASSIGN>", 	scanner.nextToken().toString());
			
			scanner.close();
		});
	}

	@Test
	void testCaratteriNonRiconosciuti() {
		assertDoesNotThrow(() -> {
			scanner = new Scanner(getTestFilePath("caratteriNonRiconosciuti.txt"));
			
			ex = assertThrows(LexicalException.class, () -> scanner.nextToken());
			assertEquals("[1:4] carattere non riconosciuto ('^')", ex.getMessage());
			
			ex = assertThrows(LexicalException.class, () -> scanner.nextToken());
			assertEquals("[1:8] carattere non riconosciuto ('&')", ex.getMessage());
			
			assertEquals("[2:4] <SEMI>", scanner.nextToken().toString());
			
			ex = assertThrows(LexicalException.class, () -> scanner.nextToken());
			assertEquals("[2:7] carattere non riconosciuto ('|')", ex.getMessage());
			
			assertEquals("[3:8] <PLUS>", scanner.nextToken().toString());
			
			assertEquals("[3:9] <EOF>", scanner.nextToken().toString());
			
			scanner.close();
		});
	}
	
	@Test
	void testCaratteriSkip() {
		assertDoesNotThrow(() -> {
			scanner = new Scanner(getTestFilePath("caratteriSkip.txt"));
			assertEquals("[5:9] <EOF>", scanner.nextToken().toString());
			scanner.close();
		});
	}
	
	@Test
	void testErroriNumbers() {
		assertDoesNotThrow(() -> {
			scanner = new Scanner(getTestFilePath("erroriNumbers.txt"));
			
			assertEquals("[1:2] <INT, 0>", scanner.nextToken().toString());
			assertEquals("[1:4] <INT, 33>", scanner.nextToken().toString());

			ex = assertThrows(LexicalException.class, () -> scanner.nextToken());
			assertEquals("[3:2] numero non riconosciuto (123.121212): piu' di 5 cifre decimali", ex.getMessage());
			
			ex = assertThrows(LexicalException.class, () -> scanner.nextToken());
			assertEquals("[5:2] numero non riconosciuto (123.123.123)", ex.getMessage());
			
			ex = assertThrows(LexicalException.class, () -> scanner.nextToken());
			assertEquals("[7:1] numero non riconosciuto (05): inizia per 0", ex.getMessage());
			
			ex = assertThrows(LexicalException.class, () -> scanner.nextToken());
			assertEquals("[7:4] numero non riconosciuto (0.a)", ex.getMessage());
			
			assertEquals("[7:7] <SEMI>", scanner.nextToken().toString());
			assertEquals("[7:8] <EOF>", scanner.nextToken().toString());
			
			scanner.close();
		});
	}
	
	@Test
	void testEOF() {
		assertDoesNotThrow(() -> {
			scanner = new Scanner(getTestFilePath("testEOF.txt"));
			assertEquals("[4:1] <EOF>", scanner.nextToken().toString());
			assertEquals("[4:1] <EOF>", scanner.nextToken().toString());
			scanner.close();
		});
	}
	
	@Test
	void testFloat() {
		assertDoesNotThrow(() -> {
			scanner = new Scanner(getTestFilePath("testFloat.txt"));

			ex = assertThrows(LexicalException.class, () -> scanner.nextToken());
			assertEquals("[1:9] numero non riconosciuto (098.8095): inizia per 0", ex.getMessage());

			assertEquals("[2:5] <FLOAT, 0.>", 		scanner.nextToken().toString());
			assertEquals("[3:9] <FLOAT, 98.>", 		scanner.nextToken().toString());
			assertEquals("[5:1] <FLOAT, 89.99999>", scanner.nextToken().toString());
			assertEquals("[5:9] <EOF>", 			scanner.nextToken().toString());
			
			scanner.close();
		});
	}
	
	@Test
	void testId() {
		assertDoesNotThrow(() -> {
			scanner = new Scanner(getTestFilePath("testId.txt"));

			assertEquals("[1:1] <ID, jskjdsfhkjdshkf>", scanner.nextToken().toString());
			assertEquals("[2:2] <ID, printl>", 			scanner.nextToken().toString());
			assertEquals("[4:5] <ID, ffloat>", 			scanner.nextToken().toString());
			assertEquals("[6:2] <ID, hhhjj>", 			scanner.nextToken().toString());
			assertEquals("[7:1] <ID, _a_>", 			scanner.nextToken().toString());
			assertEquals("[8:1] <ID, _>",	 			scanner.nextToken().toString());
			assertEquals("[8:2] <EOF>", 				scanner.nextToken().toString());
			
			scanner.close();
		});
	}
	
	@Test
	void testIdKeyWords() {
		assertDoesNotThrow(() -> {
			scanner = new Scanner(getTestFilePath("testIdKeyWords.txt"));

			assertEquals("[1:1] <TYINT>", 		scanner.nextToken().toString());
			assertEquals("[1:8] <ID, inta>", 	scanner.nextToken().toString());
			assertEquals("[2:1] <TYFLOAT>", 	scanner.nextToken().toString());
			assertEquals("[3:1] <PRINT>", 		scanner.nextToken().toString());
			assertEquals("[4:1] <ID, nome>", 	scanner.nextToken().toString());
			assertEquals("[5:1] <ID, intnome>", scanner.nextToken().toString());
			assertEquals("[6:1] <TYINT>", 		scanner.nextToken().toString());
			assertEquals("[6:5] <ID, nome>", 	scanner.nextToken().toString());
			assertEquals("[6:9] <EOF>", 		scanner.nextToken().toString());
			
			scanner.close();
		});
	}
	
	@Test
	void testInt() {
		assertDoesNotThrow(() -> {
			scanner = new Scanner(getTestFilePath("testInt.txt"));
			
			ex = assertThrows(LexicalException.class, () -> scanner.nextToken());
			assertEquals("[1:2] numero non riconosciuto (0050): inizia per 0", ex.getMessage());

			assertEquals("[2:7] <INT, 698>", 	scanner.nextToken().toString());
			assertEquals("[4:7] <INT, 560099>", scanner.nextToken().toString());
			assertEquals("[5:2] <INT, 1234>", 	scanner.nextToken().toString());
			assertEquals("[5:11] <EOF>", 		scanner.nextToken().toString());
			
			scanner.close();
		});
	}
	
	@Test
	void testKeywords() {
		assertDoesNotThrow(() -> {
			scanner = new Scanner(getTestFilePath("testKeywords.txt"));
			
			assertEquals("[2:5] <PRINT>", 		scanner.nextToken().toString());
			assertEquals("[2:17] <TYFLOAT>", 	scanner.nextToken().toString());
			assertEquals("[5:9] <TYINT>", 		scanner.nextToken().toString());
			assertEquals("[5:12] <EOF>", 		scanner.nextToken().toString());
			
			scanner.close();
		});
	}
	
	@Test
	void testOpsDels() {
		assertDoesNotThrow(() -> {
			scanner = new Scanner(getTestFilePath("testOpsDels.txt"));
			
			assertEquals("[1:3] <PLUS>", 			scanner.nextToken().toString());
			assertEquals("[1:8] <OP_ASSIGN, />", 	scanner.nextToken().toString());
			assertEquals("[2:9] <MINUS>", 			scanner.nextToken().toString());
			assertEquals("[2:11] <TIMES>", 			scanner.nextToken().toString());
			assertEquals("[3:1] <DIVIDE>", 			scanner.nextToken().toString());
			assertEquals("[5:3] <OP_ASSIGN, +>", 	scanner.nextToken().toString());
			assertEquals("[6:3] <ASSIGN>", 			scanner.nextToken().toString());
			assertEquals("[6:13] <OP_ASSIGN, ->", 	scanner.nextToken().toString());
			assertEquals("[8:1] <MINUS>", 			scanner.nextToken().toString());
			assertEquals("[8:9] <ASSIGN>", 			scanner.nextToken().toString());
			assertEquals("[8:12] <OP_ASSIGN, *>", 	scanner.nextToken().toString());
			assertEquals("[10:5] <SEMI>", 			scanner.nextToken().toString());
			assertEquals("[10:6] <EOF>", 			scanner.nextToken().toString());
			
			scanner.close();
		});
	}
	
	@Test
	void testString() {
		assertDoesNotThrow(() -> {
			scanner = new Scanner(getTestFilePath("testString.txt"));

			assertEquals("[1:9] <STRING, \"Hello\">", 			scanner.nextToken().toString());
			assertEquals("[2:5] <STRING, \"World!\">", 			scanner.nextToken().toString());
			assertEquals("[3:9] <STRING, \"Foo\">", 			scanner.nextToken().toString());
			assertEquals("[5:1] <STRING, \"Bar\">", 			scanner.nextToken().toString());
			assertEquals("[7:1] <STRING, \"\"Hello World\"\">", scanner.nextToken().toString());
			
			ex = assertThrows(LexicalException.class, () -> scanner.nextToken());
			assertEquals("[9:1] stringa non riconosciuta (\"[123]\")", ex.getMessage());

			ex = assertThrows(LexicalException.class, () -> scanner.nextToken());
			assertEquals("[9:9] stringa non riconosciuta (\"\\hello\"): dopo '\\' va inserito '\\' o '\"'", ex.getMessage());
			
			assertEquals("[9:17] <EOF>", scanner.nextToken().toString());
			
			scanner.close();
		});
	}
}
