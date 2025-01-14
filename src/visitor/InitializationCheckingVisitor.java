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
		String id = node.getId().getName();
		
		try {
			Attributes attributes = symbolTable.get(id);
			
			node.getExpression().accept(this);
	
			if (attributes == null) return;
	
			if (!attributes.isInitialized()) {
				attributes.setInitialized(true);
				
				String message = String.format("[%d:%d] %s %s inizializzato", 
						node.getLine(),
						node.getColumn(),
						attributes.getType(),
						id,
						attributes.getDeclarationLine(),
						attributes.getDeclarationColumn());
				logMessage(message);
			}
			
		} catch (SymbolTableException e) {
			logError(node.getLine(), node.getColumn(), e.getMessage());
		}
	}

	@Override
	public void visit(NodeBinaryOperation node) {
		node.getLeft().accept(this);
		node.getRight().accept(this);
	}

	@Override
	public void visit(NodeConstant node) {
	}

	@Override
	public void visit(NodeConvert node) {
		node.getExpression().accept(this);
	}

	@Override
	public void visit(NodeDeclaration node) {
		String id = node.getId().getName();
		
		try {
			Attributes attributes = symbolTable.get(id);
	
			if (attributes == null) return;
			
			if (node.getInitialization() != null) {
				node.getInitialization().accept(this);
				attributes.setInitialized(true);
				
				String message = String.format("[%d:%d] %s %s inizializzato", 
						node.getLine(),
						node.getColumn(),
						attributes.getType(),
						id,
						attributes.getDeclarationLine(),
						attributes.getDeclarationColumn());
				logMessage(message);
			}
			else attributes.setInitialized(false);
			
		} catch (SymbolTableException e) {
			logError(node.getLine(), node.getColumn(), e.getMessage());
		}
	}

	@Override
	public void visit(NodeDereference node) {
		String id = node.getId().getName();
		
		try {
			Attributes attributes = symbolTable.get(id);
			
			if (attributes == null) return;
			
			if (!attributes.isInitialized()) {
				String errorMessage = String.format("[%d:%d] %s %s non inizializzato (dichiarato [%d:%d])", 
						node.getLine(),
						node.getColumn(),
						attributes.getType(),
						id,
						attributes.getDeclarationLine(),
						attributes.getDeclarationColumn());
				logError(node.getLine(), node.getColumn(), errorMessage);
			}
			
		} catch (SymbolTableException e) {
			logError(node.getLine(), node.getColumn(), e.getMessage());
		}
	}

	@Override
	public void visit(NodeId node) {
		String id = node.getName();
		
		try {
			Attributes attributes = symbolTable.get(id);
			
			if (attributes == null) return;
			
			if (!attributes.isInitialized()) {
				String errorMessage = String.format("[%d:%d] %s %s non inizializzato (dichiarato [%d:%d])", 
						node.getLine(),
						node.getColumn(),
						attributes.getType(),
						id,
						attributes.getDeclarationLine(),
						attributes.getDeclarationColumn());
				logError(node.getLine(), node.getColumn(), errorMessage);
			}
			
		} catch (SymbolTableException e) {
			logError(node.getLine(), node.getColumn(), e.getMessage());
		}
	}

	@Override
	public void visit(NodePrint node) {
		node.getId().accept(this);
	}

	@Override
	public void visit(NodeProgram node) {
		node.getDeclarationsStatements().forEach(ds -> ds.accept(this));
		logMessage("initialization checking concluso");
	}
	
	private void logMessage(String message) {
		log.append("[+] ").append(message).append("\n");
	}
	
	private void logError(int line, int column, String errorMessage) {
		log.append("[-] ").append(errorMessage).append("\n");
		errors.add(new CompilerError(line, column, errorMessage));
	}
	
}
