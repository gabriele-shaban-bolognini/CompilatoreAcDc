package test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Test;

import token.Token;
import token.TokenType;

class TestToken {

	@Test
	void testConstructor() {
		Token idToken = new Token(1, 1, TokenType.ID, "id");
		assertEquals(1, idToken.getLine());
		assertEquals(1, idToken.getColumn());
		assertEquals(TokenType.ID, idToken.getType());
		assertEquals("id", idToken.getValue());
		
		Token eofToken = new Token(2, 1, TokenType.EOF);
		assertEquals(2, eofToken.getLine());
		assertEquals(1, eofToken.getColumn());
		assertEquals(TokenType.EOF, eofToken.getType());
		assertEquals(null, eofToken.getValue());
		
		NullPointerException nullTokenTypeEx = assertThrows(NullPointerException.class, () -> new Token(1, 1, null));
		assertEquals("type non puo' essere null", nullTokenTypeEx.getMessage());
		
		IllegalArgumentException lineZeroEx = assertThrows(IllegalArgumentException.class, () -> new Token(0, 1, TokenType.EOF));
		assertEquals("line non puo' essere minore di 1", lineZeroEx.getMessage());
		
		IllegalArgumentException negativeLineEx = assertThrows(IllegalArgumentException.class, () -> new Token(-1, 1, TokenType.EOF));
		assertEquals("line non puo' essere minore di 1", negativeLineEx.getMessage());
		
		IllegalArgumentException columnZeroEx = assertThrows(IllegalArgumentException.class, () -> new Token(1, 0, TokenType.EOF));
		assertEquals("column non puo' essere minore di 1", columnZeroEx.getMessage());
		
		IllegalArgumentException negativeColumnEx = assertThrows(IllegalArgumentException.class, () -> new Token(1, -1, TokenType.EOF));
		assertEquals("column non puo' essere minore di 1", negativeColumnEx.getMessage());
	}
	
	@Test
	void testToString() {
		List<TokenType> tokenTypesWithValue = List.of(TokenType.values()).stream().filter(type -> type.hasValue()).collect(Collectors.toList());
		List<TokenType> tokenTypesWithoutValue = List.of(TokenType.values()).stream().filter(type -> !type.hasValue()).collect(Collectors.toList());
		
		for (int i = 0; i < tokenTypesWithValue.size(); ++i) {
			Token token = new Token(i + 1, i + 2, tokenTypesWithValue.get(i), "value");
			assertEquals(String.format("[%d:%d] <%s, %s>", 
					i + 1, 
					i + 2, 
					tokenTypesWithValue.get(i), 
					tokenTypesWithValue.get(i).equals(TokenType.STRING) ? "\"value\"" : "value"
				), token.toString());
		}

		for (int i = 0; i < tokenTypesWithoutValue.size(); ++i) {
			Token token = new Token(i + 1, i + 2, tokenTypesWithoutValue.get(i), "value");
			assertEquals(String.format("[%d:%d] <%s>", 
					i + 1, 
					i + 2, 
					tokenTypesWithoutValue.get(i)
				), token.toString());
		}
	}
}
