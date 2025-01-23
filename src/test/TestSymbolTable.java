package test;

import static org.junit.Assert.assertTrue;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import abstractSyntaxTree.LanguageType;
import symbolTable.Attributes;
import symbolTable.Registers;
import symbolTable.SymbolTable;
import symbolTable.SymbolTableException;

/**
 * Classe di test per {@link SymbolTable}, {@link Attributes} e {@link Registers}. 
 * 
 * @see SymbolTable
 * @see Attributes
 * @see Registers
 * @author Gabriele Shaban Bolognini [Matricola: 20050322]
 */
class TestSymbolTable {

	private SymbolTable			 symbolTable;
	private Registers 			 registers;
	private Attributes 			 attributes;
	private SymbolTableException ex;
	
	@BeforeEach
	void initialize() {
		symbolTable = new SymbolTable();
		registers = new Registers();
	}
	
	@Test
	void testAttributes() {
		assertDoesNotThrow(() -> {
			attributes = new Attributes(LanguageType.INT, 1, 2);
			
			assertEquals(LanguageType.INT, 	attributes.getType());
			assertEquals(1, 				attributes.getDeclarationLine());
			assertEquals(2, 				attributes.getDeclarationColumn());
			
			assertFalse(attributes.isInitialized());
			assertFalse(attributes.isUsed());
		});
		
		ex = assertThrows(SymbolTableException.class, () -> attributes.getRegister());
		assertEquals("registro non assegnato", ex.getMessage());

		ex = assertThrows(SymbolTableException.class, () -> attributes.getLastDereferencedLine());
		assertEquals("riga non assegnata", ex.getMessage());

		ex = assertThrows(SymbolTableException.class, () -> attributes.getLastDereferencedColumn());
		assertEquals("colonna non assegnata", ex.getMessage());
		
		assertDoesNotThrow(() -> {
			attributes.setLastDereferenced(1, 2);
			
			assertEquals(1, attributes.getLastDereferencedLine());
			assertEquals(2, attributes.getLastDereferencedColumn());
		});

		attributes.setUsed(true);
		assertTrue(attributes.isUsed());
		
		attributes.setInitialized(true);
		assertTrue(attributes.isInitialized());
		
		ex = assertThrows(SymbolTableException.class, () -> attributes.setLastDereferenced(0, 0));
		assertEquals("line non puo' essere minore di 1", ex.getMessage());

		ex = assertThrows(SymbolTableException.class, () -> new Attributes(null, 1, 1));
		assertEquals("type non puo' essere null", ex.getMessage());
		
		ex = assertThrows(SymbolTableException.class, () -> new Attributes(LanguageType.INT, 0, 1));
		assertEquals("declarationLine non puo' essere minore di 1", ex.getMessage());
		
		ex = assertThrows(SymbolTableException.class, () -> new Attributes(LanguageType.INT, 1, 0));
		assertEquals("declarationColumn non puo' essere minore di 1", ex.getMessage());
	}

	@Test
	void testRegister() {
		assertDoesNotThrow(() -> {
			for (char register = 'a'; register <= 'z'; ++register) assertEquals(register, registers.newRegister());
			for (char register = 'A'; register <= 'Z'; ++register) assertEquals(register, registers.newRegister());
			for (char register = '0'; register <= '9'; ++register) assertEquals(register, registers.newRegister());
		});
		
		ex = assertThrows(SymbolTableException.class, () -> registers.newRegister());
		assertEquals("registri terminati", ex.getMessage());
		
		registers.clear();
		assertDoesNotThrow(() -> assertEquals('a', registers.newRegister()));
	}
	
	@Test
	void testSymbolTable() {
		assertDoesNotThrow(() -> {
			symbolTable.put("x", new Attributes(LanguageType.INT, 1, 2));
			
			attributes = symbolTable.get("x");
			
			assertEquals(LanguageType.INT, 	attributes.getType());
			assertEquals(1, 				attributes.getDeclarationLine());
			assertEquals(2, 				attributes.getDeclarationColumn());
			
			assertEquals(null, symbolTable.get("y"));

			symbolTable.remove("x");
			
			assertEquals(null, symbolTable.get("x"));
			
			symbolTable.put("y", attributes);
		});
		
		assertEquals(1, symbolTable.size());
		symbolTable.clear();
		assertEquals(0, symbolTable.size());
		
		ex = assertThrows(SymbolTableException.class, () -> symbolTable.put(null, new Attributes(LanguageType.INT, 1, 2)));
		assertEquals("id non puo' essere null", ex.getMessage());
		
		ex = assertThrows(SymbolTableException.class, () -> symbolTable.put("x", null));
		assertEquals("attributes non puo' essere null", ex.getMessage());

		ex = assertThrows(SymbolTableException.class, () -> symbolTable.get(null));
		assertEquals("id non puo' essere null", ex.getMessage());
	}
	
}
