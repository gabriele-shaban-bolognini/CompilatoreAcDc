package test;

import static org.junit.jupiter.api.Assertions.*;

import java.util.NoSuchElementException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import abstractSyntaxTree.LanguageType;
import symbolTable.Attributes;
import symbolTable.Register;
import symbolTable.SymbolTable;

class TestSymbolTable {

	private SymbolTable	symbolTable;
	private Register 	registers;
	
	@BeforeEach
	void initialize() {
		symbolTable = new SymbolTable();
		registers = new Register();
	}
	
	@Test
	void testAttributes() {
		Attributes attributes = new Attributes(LanguageType.INT, registers.newRegister(), 1, 2);
		
		assertEquals(LanguageType.INT, 	attributes.getType());
		assertEquals(1, 				attributes.getDeclarationLine());
		assertEquals(2, 				attributes.getDeclarationColumn());
		assertEquals('a', 				attributes.getRegister());
		
		NullPointerException ex1 = assertThrows(NullPointerException.class, () -> new Attributes(null, registers.newRegister(), 1, 1));
		assertEquals("type non puo' essere null", ex1.getMessage());
		
		IllegalArgumentException ex2 = assertThrows(IllegalArgumentException.class, () -> new Attributes(LanguageType.INT, registers.newRegister(), 0, 1));
		assertEquals("declarationLine non puo' essere minore di 1", ex2.getMessage());
		
		IllegalArgumentException ex3 = assertThrows(IllegalArgumentException.class, () -> new Attributes(LanguageType.INT, registers.newRegister(), 1, 0));
		assertEquals("declarationColumn non puo' essere minore di 1", ex3.getMessage());
	}

	@Test
	void testRegister() {
		for (char register = 'a'; register <= 'z'; ++register) assertEquals(register, registers.newRegister());
		for (char register = 'A'; register <= 'Z'; ++register) assertEquals(register, registers.newRegister());
		for (char register = '0'; register <= '9'; ++register) assertEquals(register, registers.newRegister());
		
		NoSuchElementException ex = assertThrows(NoSuchElementException.class, () -> registers.newRegister());
		assertEquals("registri terminati", ex.getMessage());
		
		registers.clear();
		assertEquals('a', registers.newRegister());
	}
	
	@Test
	void testSymbolTable() {
		Attributes attributes = new Attributes(LanguageType.INT, registers.newRegister(), 1, 2);
		
		assertDoesNotThrow(() -> symbolTable.put("x", attributes));
		
		assertEquals(LanguageType.INT, 	symbolTable.get("x").getType());
		assertEquals(1, 				symbolTable.get("x").getDeclarationLine());
		assertEquals(2, 				symbolTable.get("x").getDeclarationColumn());
		
		assertEquals(null, symbolTable.get("y"));
		
		assertEquals(1, symbolTable.size());

		symbolTable.clear();
		assertEquals(0, symbolTable.size());
		
		NullPointerException ex1 = assertThrows(NullPointerException.class, () -> symbolTable.put(null, attributes));
		assertEquals("id non puo' essere null", ex1.getMessage());
		
		NullPointerException ex2 = assertThrows(NullPointerException.class, () -> symbolTable.put("x", null));
		assertEquals("attributes non puo' essere null", ex2.getMessage());

		NullPointerException ex3 = assertThrows(NullPointerException.class, () -> symbolTable.get(null));
		assertEquals("id non puo' essere null", ex3.getMessage());
	}
	
}
