package test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

import compiler.CompilerError;

class TestCompilerError {

	@Test
	void testCompilerError() {
		CompilerError error = new CompilerError(1, 2, "error message");
		
		assertEquals(1, 				error.getLine());
		assertEquals(2, 				error.getColumn());
		assertEquals("error message", 	error.toString());
		
		IllegalArgumentException ex1 = assertThrows(IllegalArgumentException.class, () -> new CompilerError(0, 1, "error message"));
		assertEquals("line non puo' essere minore di 1", ex1.getMessage());

		IllegalArgumentException ex2 = assertThrows(IllegalArgumentException.class, () -> new CompilerError(1, 0, "error message"));
		assertEquals("column non puo' essere minore di 1", ex2.getMessage());
		
		NullPointerException ex3 = assertThrows(NullPointerException.class, () -> new CompilerError(1, 1, null));
		assertEquals("errorMessage non puo' essere null", ex3.getMessage());
	}

}
