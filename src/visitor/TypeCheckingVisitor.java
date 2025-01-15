package visitor;

import java.util.ArrayList;
import java.util.List;

import abstractSyntaxTree.ASTException;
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
import symbolTable.Attributes;
import symbolTable.Registers;
import symbolTable.SymbolTable;
import symbolTable.SymbolTableException;

public class TypeCheckingVisitor implements Visitor {
	
	private static enum TypeDescriptor {
		INT,
		FLOAT,
		STRING,
		OK,
		ERROR;
		
		public boolean isCompatibleWith(TypeDescriptor typeDescriptor) {
			if (this.equals(INT) && (typeDescriptor.equals(INT) || typeDescriptor.equals(FLOAT))) return true; 
			if (this.equals(FLOAT) &&  typeDescriptor.equals(FLOAT)) return true; 
			if (this.equals(STRING) &&  typeDescriptor.equals(STRING)) return true; 
			
			return false;
		}
	}
	
	private final SymbolTable			symbolTable;
	private final Registers				registers;
	private final List<CompilerError>	errors;
	private final StringBuilder 		log;
	private 	  TypeDescriptor 		visitResult;
	
	public TypeCheckingVisitor(SymbolTable symbolTable, Registers registers) throws VisitorException {
		super();
		
		if (symbolTable == null) throw new VisitorException("symbolTable non puo' essere null");
		if (registers == null) 	 throw new VisitorException("registers non puo' essere null");
		
		this.symbolTable = symbolTable;
		this.registers 	 = registers;
		this.errors 	 = new ArrayList<>();
		this.log 		 = new StringBuilder("+-------------------------------+\n"
										   + "|         Type Checking         |\n"
										   + "+-------------------------------+\n");
	}
	
	public SymbolTable getSymbolTable() {
		return symbolTable;
	}

	public Registers getRegisters() {
		return registers;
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

			visitResult = TypeDescriptor.ERROR;
			return;
		}
		
		int line = node.getLine();
		int column = node.getColumn();
		String name = node.getId().getName();
		LanguageType type;
		
		try {
			type = symbolTable.get(name).getType();
			
		} catch (SymbolTableException e) {
			logError(line, column, e.getMessage());
			
			visitResult = TypeDescriptor.ERROR;
			return;
		} 
		
		node.getId().accept(this);
		TypeDescriptor id = visitResult;
		if (id.equals(TypeDescriptor.ERROR)) {
			visitResult = id;
			return;
		}
		
		node.getExpression().accept(this);
		TypeDescriptor expression = visitResult;
		if (expression.equals(TypeDescriptor.ERROR)) {
			visitResult = expression;
			return;
		}
		
		if (!id.isCompatibleWith(expression) && (id.equals(TypeDescriptor.STRING) || expression.equals(TypeDescriptor.STRING))) {
			String errorMessage = String.format("[%d:%d] %s %s non e' compatibile con il valore assegnato", line, column, type.toString(), name);
			logError(line, column, errorMessage);
			
			visitResult = TypeDescriptor.ERROR;
			return;
		}
		
		if (!id.isCompatibleWith(expression)) { // float = int -> visitResult = id
			String message = String.format("[%d:%d] conversione in %s", line, column, LanguageType.FLOAT.toString());
			
			try {
				node.setExpression(new NodeConvert(line, column, node.getExpression()));
				
			} catch (ASTException e) {
				logError(line, column, e.getMessage());
				
				visitResult = TypeDescriptor.ERROR;
				return;
			}
			
			logMessage(message);
			
			visitResult = id;
			return;
		}
		
		if (!expression.isCompatibleWith(id)) { // int = float -> visitResult = error
			String errorMessage = String.format("[%d:%d] %s %s non e' compatibile con il valore assegnato", line, column, type.toString(), name);
			logError(line, column, errorMessage);
			
			visitResult = TypeDescriptor.ERROR;
			return;
		}
		
		visitResult = id; // int = int || float = float || string = string -> visitResult = id
	}

	@Override
	public void visit(NodeBinaryOperation node) {
		if (node == null) {
			logError("node non puo' essere null");

			visitResult = TypeDescriptor.ERROR;
			return;
		}
	
		int line = node.getLine();
		int column = node.getColumn();
		
		node.getLeft().accept(this);
		TypeDescriptor left = visitResult;
		if (left.equals(TypeDescriptor.ERROR)) {
			visitResult = left;
			return;
		}
		
		node.getRight().accept(this);
		TypeDescriptor right = visitResult;
		if (right.equals(TypeDescriptor.ERROR)) {
			visitResult = right;
			return;
		}
		
		if (left.equals(TypeDescriptor.STRING) || right.equals(TypeDescriptor.STRING)) {
			String errorMessage = String.format("[%d:%d] operazioni su stringhe non permesse", line, column); 
			logError(line, column, errorMessage);
			
			visitResult = TypeDescriptor.ERROR;
			return;
		}
		
		if (!left.isCompatibleWith(right)) { // float OP int -> visitResult = left
			String message = String.format("[%d:%d] conversione in %s", line, column, LanguageType.FLOAT.toString());
			
			try {
				node.setRight(new NodeConvert(line, column, node.getRight()));
				
			} catch (ASTException e) {
				logError(line, column, e.getMessage());
				
				visitResult = TypeDescriptor.ERROR;
				return;
			}
			
			logMessage(message);
			
			visitResult = left;
			return;
		}
		
		if (!right.isCompatibleWith(left)) { // int OP float -> visitResult = right
			String message = String.format("[%d:%d] conversione in %s", line, column, LanguageType.FLOAT.toString());
			
			try {
				node.setLeft(new NodeConvert(line, column, node.getLeft()));
				
			} catch (ASTException e) {
				logError(line, column, e.getMessage());
				
				visitResult = TypeDescriptor.ERROR;
				return;
			}
			
			logMessage(message);
			
			visitResult = right;
			return;
		}
		
		visitResult = left; // leftType == rightType -> visitResult = left
	}

	@Override
	public void visit(NodeConstant node) {
		if (node == null) {
			logError("node non puo' essere null");

			visitResult = TypeDescriptor.ERROR;
			return;
		}
	
		LanguageType type = node.getType();
		int line = node.getLine();
		int column = node.getColumn();
		
		switch (type) {
			case INT: 
				visitResult = TypeDescriptor.INT;
				break;
			
			case FLOAT: 
				visitResult = TypeDescriptor.FLOAT;
				break;
			
			case STRING: 
				visitResult = TypeDescriptor.STRING;
				break;
			
			default: 
				String errorMessage = String.format("[%d:%d] %s non e' supportato", type.toString(), line, column);
				logError(line, column, errorMessage);
				
				visitResult = TypeDescriptor.ERROR;
		}
	}

	@Override
	public void visit(NodeConvert node) {
		if (node == null) {
			logError("node non puo' essere null");

			visitResult = TypeDescriptor.ERROR;
			return;
		}
	
		visitResult = TypeDescriptor.FLOAT;
	}

	@Override
	public void visit(NodeDeclaration node) {
		if (node == null) {
			logError("node non puo' essere null");

			visitResult = TypeDescriptor.ERROR;
			return;
		}
	
		LanguageType type = node.getType();
		String id = node.getId().getName();
		NodeExpression initialization = node.getInitialization();
		int line = node.getLine();
		int column = node.getColumn();
		TypeDescriptor declaredType;
		Attributes attributes;
		
		try {
			attributes = symbolTable.get(id);
			
		} catch (SymbolTableException e) {
			logError(line, node.getColumn(), e.getMessage());
			
			visitResult = TypeDescriptor.ERROR;
			return;
		}
		
		if (attributes != null) {
			String errorMessage = String.format("[%d:%d] %s %s e' gia' stato dichiarato (dichiarato [%d:%d])", 
					line, column, attributes.getType().toString(), id, attributes.getDeclarationLine(), attributes.getDeclarationColumn());
			logError(line, column, errorMessage);
			
			visitResult = TypeDescriptor.ERROR;
			return;
		}
		
		try {
			char register = registers.newRegister();
			
			switch (type) {
				case INT: 
					declaredType = TypeDescriptor.INT;
					break;
				
				case FLOAT: 
					declaredType = TypeDescriptor.FLOAT;
					break;
				
				case STRING: 
					declaredType = TypeDescriptor.STRING;
					break;
				
				default: 
					String errorMessage = String.format("[%d:%d] %s non e' supportato", line, column, type.toString());
					logError(line, column, errorMessage);
					
					visitResult = TypeDescriptor.ERROR;
					return;
			}
			symbolTable.put(id, new Attributes(type, register, line, column));
			
		} catch (SymbolTableException e) {
			String errorMessage = String.format("[%d:%d] %s", line, column, e.getMessage());
			logError(line, column, errorMessage);
			
			visitResult = TypeDescriptor.ERROR;
			return;
		}
		
		if (initialization != null) {
			initialization.accept(this);
			
			if (visitResult.equals(TypeDescriptor.ERROR)) return;
			
			if (!declaredType.isCompatibleWith(visitResult) && (declaredType.equals(TypeDescriptor.STRING) || visitResult.equals(TypeDescriptor.STRING))) {
				String errorMessage = String.format("[%d:%d] %s %s non e' compatibile con il valore assegnato", line, column, type, id);
				logError(line, column, errorMessage);
				
				visitResult = TypeDescriptor.ERROR;
				return;
			}
			
			if (!declaredType.isCompatibleWith(visitResult)) {// float = int-> visitResult = declaredType
				String message = String.format("[%d:%d] conversione in %s", line, column, LanguageType.FLOAT.toString());
				try {
					node.setInitialization(new NodeConvert(line, column, node.getInitialization()));
					
				} catch (ASTException e) {
					logError(line, column, e.getMessage());
					visitResult = TypeDescriptor.ERROR;
					return;
				}
				
				logMessage(message);
				visitResult = declaredType;
				return;
			}
			
			if (!visitResult.isCompatibleWith(declaredType)) {// int = float -> visitResult = error
				String errorMessage = String.format("[%d:%d] %s %s non e' compatibile con il valore assegnato", line, column, type, id);
				logError(line, column, errorMessage);
				
				visitResult = TypeDescriptor.ERROR;
			}
		}
	}

	@Override
	public void visit(NodeDereference node) {
		if (node == null) {
			logError("node non puo' essere null");

			visitResult = TypeDescriptor.ERROR;
			return;
		}
	
		node.getId().accept(this);
	}

	@Override
	public void visit(NodeId node) {
		if (node == null) {
			logError("node non puo' essere null");

			visitResult = TypeDescriptor.ERROR;
			return;
		}
	
		String id = node.getName();
		LanguageType type;
		Attributes attributes;
		int line = node.getLine();
		int column = node.getColumn();
		
		try {
			attributes = symbolTable.get(id);
			
		} catch (SymbolTableException e) {
			logError(line, column, e.getMessage());
			
			visitResult = TypeDescriptor.ERROR;
			return;
		}
		
		if (attributes == null) {
			String errorMessage = String.format("[%d:%d] %s non e' definito", line, column, id);
			logError(line, column, errorMessage);
			
			visitResult = TypeDescriptor.ERROR;
			return;
		}
		
		type = attributes.getType();
		
		switch (type) {
			case INT: 
				visitResult = TypeDescriptor.INT;
				break;
			
			case FLOAT: 
				visitResult = TypeDescriptor.FLOAT;
				break;
			
			case STRING: 
				visitResult = TypeDescriptor.STRING;
				break;
			
			default: 
				String errorMessage = String.format("[%d:%d] %s non e' supportato", line, column, type.toString());
				logError(node.getLine(), node.getColumn(), errorMessage);
				
				visitResult = TypeDescriptor.ERROR;
		}
	}

	@Override
	public void visit(NodePrint node) {
		if (node == null) {
			logError("node non puo' essere null");

			visitResult = TypeDescriptor.ERROR;
			return;
		}
	
		node.getId().accept(this);
		if (!visitResult.equals(TypeDescriptor.ERROR)) visitResult = TypeDescriptor.OK;
	}

	@Override
	public void visit(NodeProgram node) {
		if (node == null) {
			logError("node non puo' essere null");

			visitResult = TypeDescriptor.ERROR;
			return;
		}
	
		node.getDeclarationsStatements().forEach(ds -> ds.accept(this));
		
		logMessage("type checking concluso");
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
