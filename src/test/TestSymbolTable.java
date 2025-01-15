package test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import abstractSyntaxTree.LanguageType;
import symbolTable.Attributes;
import symbolTable.Registers;
import symbolTable.SymbolTable;
import symbolTable.SymbolTableException;

/**
 * Classe di test per {@link SymbolTable} 
 * 
 * @see SymbolTable
 * @author Gabriele Shaban Bolognini [Matricola: 20050322]
 */
class TestSymbolTable {

	private SymbolTable	symbolTable;
	private Registers 	registers;
	private SymbolTableException ex;
	
	@BeforeEach
	void initialize() {
		symbolTable = new SymbolTable();
		registers = new Registers();
	}
	
	@Test
	void testAttributes() {
		assertDoesNotThrow(() -> {
			Attributes attributes = new Attributes(LanguageType.INT, registers.newRegister(), 1, 2);
			
			assertEquals(LanguageType.INT, 	attributes.getType());
			assertEquals(1, 				attributes.getDeclarationLine());
			assertEquals(2, 				attributes.getDeclarationColumn());
			assertEquals('a', 				attributes.getRegister());
		});
		
		ex = assertThrows(SymbolTableException.class, () -> new Attributes(null, registers.newRegister(), 1, 1));
		assertEquals("type non puo' essere null", ex.getMessage());
		
		ex = assertThrows(SymbolTableException.class, () -> new Attributes(LanguageType.INT, registers.newRegister(), 0, 1));
		assertEquals("declarationLine non puo' essere minore di 1", ex.getMessage());
		
		ex = assertThrows(SymbolTableException.class, () -> new Attributes(LanguageType.INT, registers.newRegister(), 1, 0));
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
			symbolTable.put("x", new Attributes(LanguageType.INT, registers.newRegister(), 1, 2));
			
			assertEquals(LanguageType.INT, 	symbolTable.get("x").getType());
			assertEquals(1, 				symbolTable.get("x").getDeclarationLine());
			assertEquals(2, 				symbolTable.get("x").getDeclarationColumn());
			
			assertEquals(null, symbolTable.get("y"));
		});
		
		assertEquals(1, symbolTable.size());
		symbolTable.clear();
		assertEquals(0, symbolTable.size());
		
		ex = assertThrows(SymbolTableException.class, () -> symbolTable.put(null, new Attributes(LanguageType.INT, registers.newRegister(), 1, 2)));
		assertEquals("id non puo' essere null", ex.getMessage());
		
		ex = assertThrows(SymbolTableException.class, () -> symbolTable.put("x", null));
		assertEquals("attributes non puo' essere null", ex.getMessage());

		ex = assertThrows(SymbolTableException.class, () -> symbolTable.get(null));
		assertEquals("id non puo' essere null", ex.getMessage());
	}
	
}
