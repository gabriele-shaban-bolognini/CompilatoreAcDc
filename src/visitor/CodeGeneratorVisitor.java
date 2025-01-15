package visitor;

import java.util.ArrayList;
import java.util.List;

import abstractSyntaxTree.LanguageOperator;
import abstractSyntaxTree.LanguageType;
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
import compiler.CompilerError;
import symbolTable.SymbolTable;
import symbolTable.SymbolTableException;
import symbolTable.Attributes;

public class CodeGeneratorVisitor implements Visitor {
	
	private final SymbolTable			symbolTable;
	private final List<CompilerError>	errors;
	private final StringBuilder 		code;
	private final StringBuilder 		log;

	public CodeGeneratorVisitor(SymbolTable symbolTable) throws VisitorException {
		super();
		
		if (symbolTable == null) throw new VisitorException("symbolTable non puo' essere null");
		
		this.symbolTable = symbolTable;
		this.errors 	 = new ArrayList<>();
		this.code		 = new StringBuilder();
		this.log 		 = new StringBuilder("+-------------------------------+\n"
				   				   		   + "|        Code Generator         |\n"
				   				   		   + "+-------------------------------+\n");
	}
	
	public SymbolTable getSymbolTable() {
		return symbolTable;
	}

	@Override
	public String toString() {
		return log.toString();
	}

	public String getCode() {
		return code.toString();
	}
	
	@Override
	public boolean hasErrors() {
		return errors.size() > 0;
	}
	
	@Override
	public List<CompilerError> getErrors() {
		return List.copyOf(errors);
	}

	@Override
	public void visit(NodeAssign node) {
		if (node == null) {
			logError("node non puo' essere null");

			return;
		}
	
		int line = node.getLine();
		int column = node.getColumn();
		LanguageOperator operator = node.getOperator();
		NodeId id = node.getId();
		NodeExpression expression = node.getExpression();
		
		if (operator == null) expression.accept(this);
		else {
			code.append('l');
			id.accept(this);
			code.append(' ');
			expression.accept(this);
			
			switch (operator) {
				case PLUS:  
					code.append('+');
					break;

				case MINUS:  
					code.append('-');
					break;

				case TIMES:  
					code.append('*');
					break;

				case DIVIDE:  
					code.append('/');
					break;

				default: 
					logError(line, column, String.format("[%d:%d] operatore %s non supportato", line, column, operator));
			}
			
		}
		code.append(" s");
		id.accept(this);
		code.append(" 0 k\n");
		
		logMessage(String.format("[%d:%d] generazione assegnamento", line, column));
	}

	@Override
	public void visit(NodeBinaryOperation node) {
		if (node == null) {
			logError("node non puo' essere null");

			return;
		}
	
		node.getLeft().accept(this);
		node.getRight().accept(this);
		code.append(node.getOperator().toString()).append(' ');
		
		logMessage(String.format("[%d:%d] generazione operazione binaria", node.getLine(), node.getColumn()));
	}

	@Override
	public void visit(NodeConstant node) {
		if (node == null) {
			logError("node non puo' essere null");

			return;
		}
	
		if (node.getType() == LanguageType.STRING) code.append("[").append(node.getValue()).append("]");
		else code.append(node.getValue());
		
		code.append(' ');
	}

	@Override
	public void visit(NodeConvert node) {
		if (node == null) {
			logError("node non puo' essere null");

			return;
		}
	
		node.getExpression().accept(this);
		code.append("5 k ");
		
		logMessage(String.format("[%d:%d] generazione conversione in float", node.getLine(), node.getColumn()));
	}

	@Override
	public void visit(NodeDeclaration node) {
		if (node == null) {
			logError("node non puo' essere null");

			return;
		}
	
		NodeExpression initialization = node.getInitialization();
		
		if (initialization != null) {
			initialization.accept(this);
			code.append('s');
			node.getId().accept(this);
			code.append(" 0 k\n");
		}
		
		logMessage(String.format("[%d:%d] generazione dichiarazione", node.getLine(), node.getColumn()));
	}

	@Override
	public void visit(NodeDereference node) {
		if (node == null) {
			logError("node non puo' essere null");

			return;
		}
	
		code.append('l');
		node.getId().accept(this);
		code.append(' ');

		logMessage(String.format("[%d:%d] generazione dereferenziamento", node.getLine(), node.getColumn()));
	}

	@Override
	public void visit(NodeId node) {
		if (node == null) {
			logError("node non puo' essere null");

			return;
		}
	
		int line = node.getLine();
		int column = node.getColumn();
		Attributes attributes;
		
		try {
			attributes = symbolTable.get(node.getName());
			
		} catch (SymbolTableException e) {
			logError(line, column, e.getMessage());
		
			return;
		}
		
		if (attributes == null) {
			String errorMessage = String.format("[%d:%d] %s non e' definito", line, column, node.getName());
			logError(line, column, errorMessage);

			return;
		}

		code.append(attributes.getRegister()).append(' ');
		
		logMessage(String.format("[%d:%d] generazione id", line, column));
	}

	@Override
	public void visit(NodePrint node) {
		if (node == null) {
			logError("node non puo' essere null");

			return;
		}
	
		int line = node.getLine();
		int column = node.getColumn();
		Attributes attributes;
		
		try {
			attributes = symbolTable.get(node.getId().getName());
			
		} catch (SymbolTableException e) {
			logError(line, column, e.getMessage());
			return;
		}
		
		if (attributes == null) {
			String errorMessage = String.format("[%d:%d] %s non e' definito", line, column, node.getId().getName());
			logError(line, column, errorMessage);

			return;
		}
		
		code.append("l");
		node.getId().accept(this);
		code.append(attributes.getType().equals(LanguageType.STRING) ? " P\n" : " p P\n");

		logMessage(String.format("[%d:%d] generazione stampa", line, column));
	}

	@Override
	public void visit(NodeProgram node) {
		if (node == null) {
			logError("node non puo' essere null");

			return;
		}
	
		node.getDeclarationsStatements().forEach(ds -> ds.accept(this));
		
		logMessage("generazione codice conclusa");
	}

	private void logMessage(String message) {
		log.append("[+] ").append(message).append("\n");
	}
	
	private void logError(String errorMessage) {
		log.append("[-] ").append(errorMessage).append("\n");
	}
	
	private void logError(int line, int column, String errorMessage) {
		logError(errorMessage);
		errors.add(new CompilerError(line, column, errorMessage));
	}
}
