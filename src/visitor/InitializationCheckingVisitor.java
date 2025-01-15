package visitor;		

import java.util.ArrayList;
import java.util.List;

import abstractSyntaxTree.NodeAssign;
import abstractSyntaxTree.NodeBinaryOperation;
import abstractSyntaxTree.NodeConstant;
import abstractSyntaxTree.NodeConvert;
import abstractSyntaxTree.NodeDeclaration;
import abstractSyntaxTree.NodeDereference;
import abstractSyntaxTree.NodeId;
import abstractSyntaxTree.NodePrint;
import abstractSyntaxTree.NodeProgram;
import compiler.CompilerError;
import symbolTable.SymbolTable;
import symbolTable.SymbolTableException;
import symbolTable.Attributes;

public class InitializationCheckingVisitor implements Visitor {

	private final SymbolTable			symbolTable;
	private final List<CompilerError>	errors;
	private final StringBuilder			log;
	
	public InitializationCheckingVisitor(SymbolTable symbolTable) throws VisitorException {
		super();
		
		if (symbolTable == null) throw new VisitorException("symbolTable non puo' essere null");
		
		this.symbolTable = symbolTable;
		this.errors 	 = new ArrayList<>();
		this.log 		 = new StringBuilder("+-------------------------------+\n"
										   + "|    Initialization Checking    |\n"
										   + "+-------------------------------+\n");
	}
	
	public SymbolTable getSymbolTable() {
		return symbolTable;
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
	public String toString() {
		return log.toString();
	}

	@Override
	public void visit(NodeAssign node) {
		if (node == null) {
			logError("node non puo' essere null");

			return;
		}
	
		int line = node.getLine();
		int column = node.getColumn();
		String id = node.getId().getName();
		Attributes attributes;
		
		try {
			attributes = symbolTable.get(id);
			
		} catch (SymbolTableException e) {
			logError(line, column, e.getMessage());
			
			return;
		}
		
		node.getExpression().accept(this);
		
		if (attributes == null) {
			String errorMessage = String.format("[%d:%d] %s non e' definito", line, column, id);
			logError(line, column, errorMessage);

			return;
		}

		if (!attributes.isInitialized()) {
			attributes.setInitialized(true);
			
			String message = String.format("[%d:%d] %s %s inizializzato (dichiarato [%d:%d])", 
					line, column, attributes.getType(), id, attributes.getDeclarationLine(), attributes.getDeclarationColumn());
			logMessage(message);
		}
	}

	@Override
	public void visit(NodeBinaryOperation node) {
		if (node == null) {
			logError("node non puo' essere null");

			return;
		}
	
		node.getLeft().accept(this);
		node.getRight().accept(this);
	}

	@Override
	public void visit(NodeConstant node) {
		if (node == null) {
			logError("node non puo' essere null");

			return;
		}
	}

	@Override
	public void visit(NodeConvert node) {
		if (node == null) {
			logError("node non puo' essere null");

			return;
		}
	
		node.getExpression().accept(this);
	}

	@Override
	public void visit(NodeDeclaration node) {
		if (node == null) {
			logError("node non puo' essere null");

			return;
		}
	
		int line = node.getLine();
		int column = node.getColumn();
		String id = node.getId().getName();
		Attributes attributes;
		
		try {
			attributes = symbolTable.get(id);
	
		} catch (SymbolTableException e) {
			logError(node.getLine(), node.getColumn(), e.getMessage());
			
			return;
		}
		
		if (attributes == null) {
			String errorMessage = String.format("[%d:%d] %s non e' definito", line, column, id);
			logError(line, column, errorMessage);

			return;
		}
		
		if (node.getInitialization() != null) {
			node.getInitialization().accept(this);
			attributes.setInitialized(true);
			
			String message = String.format("[%d:%d] %s %s inizializzato (dichiarato [%d:%d])", 
					line, column, attributes.getType(), id, attributes.getDeclarationLine(), attributes.getDeclarationColumn());
			logMessage(message);
		}
		else attributes.setInitialized(false);
	}

	@Override
	public void visit(NodeDereference node) {
		if (node == null) {
			logError("node non puo' essere null");

			return;
		}
	
		node.getId().accept(this);
	}

	@Override
	public void visit(NodeId node) {
		if (node == null) {
			logError("node non puo' essere null");

			return;
		}
	
		int line = node.getLine();
		int column = node.getColumn();
		String name = node.getName();
		Attributes attributes;
		
		try {
			attributes = symbolTable.get(name);
			
		} catch (SymbolTableException e) {
			logError(line, column, e.getMessage());
			
			return;
		}
		
		if (attributes == null) {
			String errorMessage = String.format("[%d:%d] %s non e' definito", line, column, name);
			logError(line, column, errorMessage);

			return;
		}
		
		if (!attributes.isInitialized()) {
			String errorMessage = String.format("[%d:%d] %s %s non inizializzato (dichiarato [%d:%d])", 
					line, column, attributes.getType(), name, attributes.getDeclarationLine(), attributes.getDeclarationColumn());
			logError(line, column, errorMessage);
		}
	}

	@Override
	public void visit(NodePrint node) {
		if (node == null) {
			logError("node non puo' essere null");

			return;
		}
	
		node.getId().accept(this);
	}

	@Override
	public void visit(NodeProgram node) {
		if (node == null) {
			logError("node non puo' essere null");

			return;
		}
	
		node.getDeclarationsStatements().forEach(ds -> ds.accept(this));
		
		logMessage("initialization checking concluso");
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
