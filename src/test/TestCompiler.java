package test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

import compiler.*;
import visitor.SemanticError;

/**
 * Classe di test per {@link compiler.Compiler}
 * 
 * @see compiler.Compiler
 * @author Gabriele Shaban Bolognini [Matricola: 20050322]
 */
class TestCompiler {

	@Test
	void testCompilerError() {
		assertDoesNotThrow(() -> {
			SemanticError error = new SemanticError(1, 2, "error message");
			
			assertEquals(1, 				error.getLine());
			assertEquals(2, 				error.getColumn());
			assertEquals("error message", 	error.toString());
			
			IllegalArgumentException ex1 = assertThrows(IllegalArgumentException.class, () -> new SemanticError(0, 1, "error message"));
			assertEquals("line non puo' essere minore di 1", ex1.getMessage());
	
			IllegalArgumentException ex2 = assertThrows(IllegalArgumentException.class, () -> new SemanticError(1, 0, "error message"));
			assertEquals("column non puo' essere minore di 1", ex2.getMessage());
			
			NullPointerException ex3 = assertThrows(NullPointerException.class, () -> new SemanticError(1, 1, null));
			assertEquals("errorMessage non puo' essere null", ex3.getMessage());
		});
	}

}
