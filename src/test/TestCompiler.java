package test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.File;

import org.junit.jupiter.api.Test;

import compiler.Compiler;
import compiler.CompilerException;
import compiler.SemanticException;
import parser.SyntacticException;

/**
 * Classe di test per {@link Compiler} 
 * 
 * @see Compiler
 * @author Gabriele Shaban Bolognini [Matricola: 20050322]
 */
class TestCompiler {

	private static final String TEST_FOLDER = "src/test/data/testCompiler/";
	
	private static String getTestFilePath(String fileName) {
		return TEST_FOLDER.concat(fileName).replace('/', File.separatorChar);
	}
	
	
	
	private Compiler compiler;
	
	@Test
	void testCompiler() {
		assertDoesNotThrow(() -> {
			compiler = new Compiler(getTestFilePath("corretto_1.txt"));
			
			assertEquals("5 sa 0 k\n"
					   + "4 5 k sb 0 k\n"
					   + "la 5 k 3.2 lb / 0 k - 0 k sb 0 k\n"
					   + "lb p P\n", 
					   compiler.compile());
		});
		
		assertDoesNotThrow(() -> {
			compiler = new Compiler(getTestFilePath("corretto_2.txt"), true);
			
			assertEquals("1 sa 0 k\n"
					   + "la 1 + 0 k sb 0 k\n"
					   + "la lb + 0 k 1 + 0 k sc 0 k\n"
					   + "lc sd 0 k\n"
					   + "ld p P\n"
					   + "[Hello World!\n"
					   + "] se 0 k\n"
					   + "le P\n", 
					   compiler.compile());
		});
	}

	@Test
	void testFileInestitente() {
		assertThrows(CompilerException.class, () -> new Compiler("fileInestitente"));

		CompilerException ex = assertThrows(CompilerException.class, () -> new Compiler(null));
		assertEquals("inputFileName non puo' essere null", ex.getMessage());
	}

	@Test
	void testLexicalError() {
		SyntacticException ex = assertThrows(SyntacticException.class, () -> new Compiler(getTestFilePath("lexical_error.txt")).compile());
		assertEquals("[1:4] carattere non riconosciuto ('^')", ex.getMessage());
	}
	
	@Test
	void testSyntacticError() {
		SyntacticException ex = assertThrows(SyntacticException.class, () -> new Compiler(getTestFilePath("syntactic_error.txt")).compile());
		assertEquals("token non riconosciuto: [2:7] <INT, 1> (tipo token aspettato: ID)", ex.getMessage());
	}
	
	@Test
	void testSemanticError() {
		SemanticException ex = assertThrows(SemanticException.class, () -> new Compiler(getTestFilePath("semantic_error.txt")).compile());
		assertEquals("errori semantici", ex.getMessage());
	}
}
