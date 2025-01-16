package test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import org.junit.jupiter.api.Test;

import abstractSyntaxTree.ASTException;
import abstractSyntaxTree.LanguageOperator;
import abstractSyntaxTree.LanguageType;
import abstractSyntaxTree.NodeAST;
import abstractSyntaxTree.NodeAssign;
import abstractSyntaxTree.NodeBinaryOperation;
import abstractSyntaxTree.NodeConstant;
import abstractSyntaxTree.NodeConvert;
import abstractSyntaxTree.NodeDeclaration;
import abstractSyntaxTree.NodeDereference;
import abstractSyntaxTree.NodeExpression;
import abstractSyntaxTree.NodeId;
import abstractSyntaxTree.NodePrint;
import abstractSyntaxTree.NodeProgram;

/**
 * Classe di test per l'{@link NodeAST abstract syntax tree (AST)}.
 * 
 * @see NodeAST
 * @author Gabriele Shaban Bolognini [Matricola: 20050322]
 */
class TestAbstractSyntaxTree {
	
	private ASTException ex;

	@Test
	void testAssign() {
		assertDoesNotThrow(() -> {
			NodeId id = new NodeId(1, 1, "x");
			NodeExpression expression = new NodeConstant(1, 1, LanguageType.INT, "1");
			NodeAssign assign = new NodeAssign(1, 1, id, LanguageOperator.PLUS, expression);

			assertEquals(1, assign.getLine());
			assertEquals(1, assign.getColumn());
			assertEquals(id, assign.getId());
			assertEquals(LanguageOperator.PLUS, assign.getOperator());
			assertEquals(expression, assign.getExpression());
			assertEquals("[1:1] <NodeAssign id=[1:1] <NodeId name=x>, operator=+, expression=[1:1] <NodeConstant type=int, value=1>>", assign.toString());

			ex = assertThrows(ASTException.class, () -> new NodeAssign(0, 1, id, LanguageOperator.PLUS, expression));
			assertEquals("line non puo' essere minore di 1", ex.getMessage());

			ex = assertThrows(ASTException.class, () -> new NodeAssign(1, 0, id, LanguageOperator.PLUS, expression));
			assertEquals("column non puo' essere minore di 1", ex.getMessage());

			ex = assertThrows(ASTException.class, () -> new NodeAssign(1, 1, null, LanguageOperator.PLUS, expression));
			assertEquals("id non puo' essere null", ex.getMessage());

			ex = assertThrows(ASTException.class, () -> new NodeAssign(1, 1, id, LanguageOperator.PLUS, null));
			assertEquals("expression non puo' essere null", ex.getMessage());

			assertDoesNotThrow(() -> new NodeAssign(1, 1, id, null, expression));
		});
	}

	@Test
	void testBinaryOperation() {
		assertDoesNotThrow(() -> {
			NodeExpression left = new NodeConstant(1, 1, LanguageType.INT, "1");
			NodeExpression right = new NodeDereference(1, 1, new NodeId(1, 1, "x"));
			NodeBinaryOperation binOp = new NodeBinaryOperation(1, 1, left, LanguageOperator.TIMES, right);
			
			assertEquals(1, binOp.getLine());
			assertEquals(1, binOp.getColumn());
			assertEquals(left, binOp.getLeft());
			assertEquals(LanguageOperator.TIMES, binOp.getOperator());
			assertEquals(right, binOp.getRight());
			assertEquals("[1:1] <NodeBinaryOperation left=[1:1] <NodeConstant type=int, value=1>, operator=*, right=[1:1] <NodeDereference id=[1:1] <NodeId name=x>>>", binOp.toString());
			
			ex = assertThrows(ASTException.class, () -> new NodeBinaryOperation(0, 1, left, LanguageOperator.PLUS, right));
			assertEquals("line non puo' essere minore di 1", ex.getMessage());
	
			ex = assertThrows(ASTException.class, () -> new NodeBinaryOperation(1, 0, left, LanguageOperator.PLUS, right));
			assertEquals("column non puo' essere minore di 1", ex.getMessage());
			
			ex = assertThrows(ASTException.class, () -> new NodeBinaryOperation(1, 1, null, LanguageOperator.PLUS, right));
			assertEquals("left non puo' essere null", ex.getMessage());
	
			ex = assertThrows(ASTException.class, () -> new NodeBinaryOperation(1, 1, left, null, right));
			assertEquals("operator non puo' essere null", ex.getMessage());
	
			ex = assertThrows(ASTException.class, () -> new NodeBinaryOperation(1, 1, left, LanguageOperator.PLUS, null));
			assertEquals("right non puo' essere null", ex.getMessage());
		});
	}
	
	@Test
	void testConstant() {
		assertDoesNotThrow(() -> {
			NodeConstant constant = new NodeConstant(1, 1, LanguageType.STRING, "Hello World");
			
			assertEquals(1, constant.getLine());
			assertEquals(1, constant.getColumn());
			assertEquals(LanguageType.STRING, constant.getType());
			assertEquals("Hello World", constant.getValue());
			assertEquals("[1:1] <NodeConstant type=string, value=\"Hello World\">", constant.toString());
			
			ex = assertThrows(ASTException.class, () -> new NodeConstant(0, 1, LanguageType.STRING, "Hello World"));
			assertEquals("line non puo' essere minore di 1", ex.getMessage());
	
			ex = assertThrows(ASTException.class, () -> new NodeConstant(1, 0, LanguageType.STRING, "Hello World"));
			assertEquals("column non puo' essere minore di 1", ex.getMessage());
			
			ex = assertThrows(ASTException.class, () -> new NodeConstant(1, 1, null, "Hello World"));
			assertEquals("type non puo' essere null", ex.getMessage());
	
			ex = assertThrows(ASTException.class, () -> new NodeConstant(1, 1, LanguageType.STRING, null));
			assertEquals("value non puo' essere null", ex.getMessage());
		});
	}
	
	@Test
	void testConvert() {
		assertDoesNotThrow(() -> {
			NodeExpression expression = new NodeConstant(1, 1, LanguageType.INT, "1");
			NodeConvert convert = new NodeConvert(1, 1, expression);
			
			assertEquals(1, convert.getLine());
			assertEquals(1, convert.getColumn());
			assertEquals(expression, convert.getExpression());
			assertEquals("[1:1] <NodeConstant expression=[1:1] <NodeConstant type=int, value=1>>", convert.toString());
		});
	}
	
	@Test
	void testDeclaration() {
		assertDoesNotThrow(() -> {
			NodeId id = new NodeId(1, 1, "x");
			NodeExpression expression = new NodeConstant(1, 1, LanguageType.INT, "1");
			NodeDeclaration declaration = new NodeDeclaration(1, 1, LanguageType.INT, id, expression);
			
			assertEquals(1, declaration.getLine());
			assertEquals(1, declaration.getColumn());
			assertEquals(LanguageType.INT, declaration.getType());
			assertEquals(id, declaration.getId());
			assertEquals("[1:1] <NodeDeclaration type=int, id=[1:1] <NodeId name=x>, initialization=[1:1] <NodeConstant type=int, value=1>>", declaration.toString());
			
			ex = assertThrows(ASTException.class, () -> new NodeDeclaration(0, 1, LanguageType.INT, id, expression));
			assertEquals("line non puo' essere minore di 1", ex.getMessage());
	
			ex = assertThrows(ASTException.class, () -> new NodeDeclaration(1, 0, LanguageType.INT, id, expression));
			assertEquals("column non puo' essere minore di 1", ex.getMessage());
			
			ex = assertThrows(ASTException.class, () -> new NodeDeclaration(1, 1, null, id, expression));
			assertEquals("type non puo' essere null", ex.getMessage());
	
			ex = assertThrows(ASTException.class, () -> new NodeDeclaration(1, 1, LanguageType.INT, null, expression));
			assertEquals("id non puo' essere null", ex.getMessage());
			
			assertDoesNotThrow(() -> new NodeDeclaration(1, 1, LanguageType.INT, id, null));
		});
	}
	
	@Test
	void testDereference() {
		assertDoesNotThrow(() -> {
			NodeId id = new NodeId(1, 1, "x");
			NodeDereference deref = new NodeDereference(1, 1, id);
			
			assertEquals(1, deref.getLine());
			assertEquals(1, deref.getColumn());
			assertEquals(id, deref.getId());
			assertEquals("[1:1] <NodeDereference id=[1:1] <NodeId name=x>>", deref.toString());
			
			ex = assertThrows(ASTException.class, () -> new NodeDereference(0, 1, id));
			assertEquals("line non puo' essere minore di 1", ex.getMessage());
	
			ex = assertThrows(ASTException.class, () -> new NodeDereference(1, 0, id));
			assertEquals("column non puo' essere minore di 1", ex.getMessage());
			
			ex = assertThrows(ASTException.class, () -> new NodeDereference(1, 1, null));
			assertEquals("id non puo' essere null", ex.getMessage());
		});
	}
	
	@Test
	void testId() {
		assertDoesNotThrow(() -> {
			NodeId id = new NodeId(1, 1, "x");
			
			assertEquals(1, id.getLine());
			assertEquals(1, id.getColumn());
			assertEquals("x", id.getName());
			assertEquals("[1:1] <NodeId name=x>", id.toString());
			
			ex = assertThrows(ASTException.class, () -> new NodeId(0, 1, "x"));
			assertEquals("line non puo' essere minore di 1", ex.getMessage());
	
			ex = assertThrows(ASTException.class, () -> new NodeId(1, 0, "x"));
			assertEquals("column non puo' essere minore di 1", ex.getMessage());
			
			ex = assertThrows(ASTException.class, () -> new NodeId(1, 1, null));
			assertEquals("name non puo' essere null", ex.getMessage());
		});
	}
	
	@Test
	void testPrint() {
		assertDoesNotThrow(() -> {
			NodeId id = new NodeId(1, 1, "x");
			NodePrint print = new NodePrint(1, 1, id);
			
			assertEquals(1, print.getLine());
			assertEquals(1, print.getColumn());
			assertEquals(id, print.getId());
			assertEquals("[1:1] <NodePrint id=[1:1] <NodeId name=x>>", print.toString());
			
			ex = assertThrows(ASTException.class, () -> new NodePrint(0, 1, id));
			assertEquals("line non puo' essere minore di 1", ex.getMessage());
	
			ex = assertThrows(ASTException.class, () -> new NodePrint(1, 0, id));
			assertEquals("column non puo' essere minore di 1", ex.getMessage());
			
			ex = assertThrows(ASTException.class, () -> new NodePrint(1, 1, null));
			assertEquals("id non puo' essere null", ex.getMessage());
		});
	}
	
	@Test
	void testProgram() {
		assertDoesNotThrow(() -> {
			NodePrint print = new NodePrint(1, 1, new NodeId(1, 1, "x"));
			NodeProgram program = new NodeProgram(1, 1, List.of(print));
			
			assertEquals(1, program.getLine());
			assertEquals(1, program.getColumn());
			assertEquals(print, program.getDeclarationsStatements().get(0));
			assertEquals("<NodeProgram declarationsStatements=[[1:1] <NodePrint id=[1:1] <NodeId name=x>>]>", program.toString());
			
			ex = assertThrows(ASTException.class, () -> new NodeProgram(0, 1, List.of(print)));
			assertEquals("line non puo' essere minore di 1", ex.getMessage());
	
			ex = assertThrows(ASTException.class, () -> new NodeProgram(1, 0, List.of(print)));
			assertEquals("column non puo' essere minore di 1", ex.getMessage());
			
			ex = assertThrows(ASTException.class, () -> new NodeProgram(1, 1, null));
			assertEquals("declarationsStatements non puo' essere null", ex.getMessage());
		});
	}
	
}
