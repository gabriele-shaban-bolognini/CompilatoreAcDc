package test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

import token.Token;
import token.TokenException;
import token.TokenType;

/**
 * Classe di test per {@link Token} 
 * 
 * @see Token
 * @author Gabriele Shaban Bolognini [Matricola: 20050322]
 */
class TestToken {

	private Token token;
	private TokenException ex;
	
	@Test
	void testConstructor() {
		assertDoesNotThrow(() -> {
			token = new Token(1, 1, TokenType.ID, "id");
			assertEquals(1, token.getLine());
			assertEquals(1, token.getColumn());
			assertEquals(TokenType.ID, token.getType());
			assertEquals("id", token.getValue());
		});
		
		assertDoesNotThrow(() -> {
			token = new Token(2, 1, TokenType.EOF);
			assertEquals(2, token.getLine());
			assertEquals(1, token.getColumn());
			assertEquals(TokenType.EOF, token.getType());
			assertEquals(null, token.getValue());
		});

		assertDoesNotThrow(() -> {
			token = new Token(3, 2, TokenType.EOF, "value");
			assertEquals(3, token.getLine());
			assertEquals(2, token.getColumn());
			assertEquals(TokenType.EOF, token.getType());
			assertEquals(null, token.getValue());
		});
		
		ex = assertThrows(TokenException.class, () -> new Token(1, 1, null));
		assertEquals("type non puo' essere null", ex.getMessage());
		
		ex = assertThrows(TokenException.class, () -> new Token(0, 1, TokenType.EOF));
		assertEquals("line non puo' essere minore di 1", ex.getMessage());
		
		ex = assertThrows(TokenException.class, () -> new Token(-1, 1, TokenType.EOF));
		assertEquals("line non puo' essere minore di 1", ex.getMessage());
		
		ex = assertThrows(TokenException.class, () -> new Token(1, 0, TokenType.EOF));
		assertEquals("column non puo' essere minore di 1", ex.getMessage());
		
		ex = assertThrows(TokenException.class, () -> new Token(1, -1, TokenType.EOF));
		assertEquals("column non puo' essere minore di 1", ex.getMessage());
	}
	
}
