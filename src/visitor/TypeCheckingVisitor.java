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
	private final Registers				register;
	private final List<CompilerError>	errors;
	private final StringBuilder 		log;
	private 	  TypeDescriptor 		visitResult;
	
	public TypeCheckingVisitor(SymbolTable symbolTable, Registers register) throws VisitorException {
		super();
		
		if (symbolTable == null) throw new VisitorException("symbolTable non puo' essere null");
		if (register == null) 	 throw new VisitorException("register non puo' essere null");
		
		this.symbolTable = symbolTable;
		this.register 	 = register;
		this.errors 	 = new ArrayList<>();
		this.log 		 = new StringBuilder("+-------------------------------+\n"
										   + "|         Type Checking         |\n"
										   + "+-------------------------------+\n");
	}
	
	public SymbolTable getSymbolTable() {
		return symbolTable;
	}

	public Registers getRegister() {
		return register;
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
			String errorMessage;
			try {
				errorMessage = String.format("[%d:%d] %s %s non e' compatibile con il valore assegnato", 
						node.getLine(), 
						node.getColumn(), 
						symbolTable.get(node.getId().getName()).getType().toString(),
						node.getId().getName());
				logError(node.getLine(), node.getColumn(), errorMessage);
			} catch (SymbolTableException e) {
				logError(node.getLine(), node.getColumn(), e.getMessage());
			} 
			
			visitResult = TypeDescriptor.ERROR;
			return;
		}
		
		if (!id.isCompatibleWith(expression)) { // float = int -> visitResult = id
			String message = String.format("[%d:%d] conversione in %s", 
					node.getLine(), 
					node.getColumn(), 
					LanguageType.FLOAT.toString());
			
			try {
				node.setExpression(new NodeConvert(node.getLine(), node.getColumn(), node.getExpression()));
				
			} catch (ASTException e) {
				logError(node.getLine(), node.getColumn(), e.getMessage());
				visitResult = TypeDescriptor.ERROR;
				return;
			}
			
			logMessage(message);
			visitResult = id;
			return;
		}
		
		if (!expression.isCompatibleWith(id)) { // int = float -> visitResult = error
			String errorMessage;
			try {
				errorMessage = String.format("[%d:%d] %s %s non e' compatibile con il valore assegnato", 
						node.getLine(), 
						node.getColumn(), 
						symbolTable.get(node.getId().getName()).getType().toString(),
						node.getId().getName());
				logError(node.getLine(), node.getColumn(), errorMessage);
			} catch (SymbolTableException e) {
				logError(node.getLine(), node.getColumn(), e.getMessage());
			} 
			
			visitResult = TypeDescriptor.ERROR;
			return;
		}
		
		visitResult = id; // int = int || float = float || string = string -> visitResult = id
	}

	@Override
	public void visit(NodeBinaryOperation node) {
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
			String errorMessage = String.format("[%d:%d] operazioni su stringhe non permesse", node.getLine(), node.getColumn()); 
			logError(node.getLine(), node.getColumn(), errorMessage);
			
			visitResult = TypeDescriptor.ERROR;
			return;
		}
		
		if (!left.isCompatibleWith(right)) { // float OP int -> visitResult = left
			String message = String.format("[%d:%d] conversione in %s", 
					node.getLine(), 
					node.getColumn(),
					LanguageType.FLOAT.toString());
			
			try {
				node.setRight(new NodeConvert(node.getLine(), node.getColumn(), node.getRight()));
			} catch (ASTException e) {
				logError(node.getLine(), node.getColumn(), e.getMessage());
				visitResult = TypeDescriptor.ERROR;
				return;
			}
			
			logMessage(message);
			visitResult = left;
			return;
		}
		
		if (!right.isCompatibleWith(left)) { // int OP float -> visitResult = right
			String message = String.format("[%d:%d] conversione in %s", 
					node.getLine(), 
					node.getColumn(),
					LanguageType.FLOAT.toString());
			
			try {
				node.setLeft(new NodeConvert(node.getLine(), node.getColumn(), node.getLeft()));
			} catch (ASTException e) {
				logError(node.getLine(), node.getColumn(), e.getMessage());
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
		LanguageType type = node.getType();
		
		switch (type) {
			case INT: {
				visitResult = TypeDescriptor.INT;
				break;
			}
			case FLOAT: {
				visitResult = TypeDescriptor.FLOAT;
				break;
			}
			case STRING: {
				visitResult = TypeDescriptor.STRING;
				break;
			}
			default: {
				String errorMessage = String.format("[%d:%d] %s non e' supportato", 
						type.toString(), 
						node.getLine(), 
						node.getColumn());
				logError(node.getLine(), node.getColumn(), errorMessage);
				
				visitResult = TypeDescriptor.ERROR;
			}
		}
	}

	@Override
	public void visit(NodeConvert node) {
		visitResult = TypeDescriptor.FLOAT;
	}

	@Override
	public void visit(NodeDeclaration node) {
		LanguageType type = node.getType();
		String id = node.getId().getName();
		NodeExpression initialization = node.getInitialization();
		TypeDescriptor declaredType;
		
		try {
			Attributes attributes = symbolTable.get(id);
			
			if (attributes != null) {
				String errorMessage = String.format("[%d:%d] %s %s e' gia' stato dichiarato (dichiarato [%d:%d])", 
						node.getLine(), 
						node.getColumn(),
						attributes.getType().toString(), 
						id,
						attributes.getDeclarationLine(),
						attributes.getDeclarationColumn());
				logError(node.getLine(), node.getColumn(), errorMessage);
				
				visitResult = TypeDescriptor.ERROR;
				return;
			}
			
		} catch (SymbolTableException e) {
			logError(node.getLine(), node.getColumn(), e.getMessage());
			
			visitResult = TypeDescriptor.ERROR;
			return;
		}
		
		try {
			switch (type) {
				case INT: {
					symbolTable.put(id, new Attributes(LanguageType.INT, register.newRegister(), node.getLine(), node.getColumn()));
					declaredType = TypeDescriptor.INT;
					break;
				}
				case FLOAT: {
					symbolTable.put(id, new Attributes(LanguageType.FLOAT, register.newRegister(), node.getLine(), node.getColumn()));
					declaredType = TypeDescriptor.FLOAT;
					break;
				}
				case STRING: {
					symbolTable.put(id, new Attributes(LanguageType.STRING, register.newRegister(), node.getLine(), node.getColumn()));
					declaredType = TypeDescriptor.STRING;
					break;
				}
				default: {
					String errorMessage = String.format("[%d:%d] %s non e' supportato", 
						node.getLine(), 
						node.getColumn(),
						type.toString());
				logError(node.getLine(), node.getColumn(), errorMessage);
				
				visitResult = TypeDescriptor.ERROR;
				return;
				}
			}
			
		} catch (SymbolTableException e) {
			String errorMessage = String.format("[%d:%d] %s", node.getLine(),node.getColumn(),e.getMessage());
			logError(node.getLine(), node.getColumn(), errorMessage);
			
			visitResult = TypeDescriptor.ERROR;
			return;
		}
		
		if (initialization != null) {
			initialization.accept(this);
			
			if (visitResult.equals(TypeDescriptor.ERROR)) return;
			
			if (!declaredType.isCompatibleWith(visitResult) && (declaredType.equals(TypeDescriptor.STRING) || visitResult.equals(TypeDescriptor.STRING))) {
				String errorMessage = String.format("[%d:%d] %s %s non e' compatibile con il valore assegnato", 
						node.getLine(), 
						node.getColumn(),
						type, 
						id);
				logError(node.getLine(), node.getColumn(), errorMessage);
				
				visitResult = TypeDescriptor.ERROR;
				return;
			}
			
			if (!declaredType.isCompatibleWith(visitResult)) {// float = int -> visitResult = declaredType
				String message = String.format("[%d:%d] conversione in %s", 
						node.getLine(), 
						node.getColumn(),
						LanguageType.FLOAT.toString());
				try {
					node.setInitialization(new NodeConvert(node.getLine(), node.getColumn(), node.getInitialization()));
				} catch (ASTException e) {
					logError(node.getLine(), node.getColumn(), e.getMessage());
					visitResult = TypeDescriptor.ERROR;
					return;
				}
				
				logMessage(message);
				visitResult = declaredType;
				return;
			}
			
			if (!visitResult.isCompatibleWith(declaredType)) {// int = float -> visitResult = error
				String errorMessage = String.format("[%d:%d] %s %s non e' compatibile con il valore assegnato", 
						node.getLine(), 
						node.getColumn(),
						type, 
						id);
				logError(node.getLine(), node.getColumn(), errorMessage);
				
				visitResult = TypeDescriptor.ERROR;
			}
		}
	}

	@Override
	public void visit(NodeDereference node) {
		node.getId().accept(this);
	}

	@Override
	public void visit(NodeId node) {
		String id = node.getName();
		LanguageType type;
		
		try {
			Attributes attributes = symbolTable.get(id);
			
			if (attributes == null) {
				String errorMessage = String.format("[%d:%d] %s non e' definito", 
						node.getLine(), 
						node.getColumn(),
						id);
				logError(node.getLine(), node.getColumn(), errorMessage);
				
				visitResult = TypeDescriptor.ERROR;
				return;
			}
			
			type = attributes.getType();
			
		} catch (SymbolTableException e) {
			logError(node.getLine(), node.getColumn(), e.getMessage());
			
			visitResult = TypeDescriptor.ERROR;
			return;
		}
		
		switch (type) {
			case INT: {
				visitResult = TypeDescriptor.INT;
				break;
			}
			case FLOAT: {
				visitResult = TypeDescriptor.FLOAT;
				break;
			}
			case STRING: {
				visitResult = TypeDescriptor.STRING;
				break;
			}
			default: {
				String errorMessage = String.format("[%d:%d] %s non e' supportato", 
						node.getLine(), 
						node.getColumn(),
						type.toString());
				logError(node.getLine(), node.getColumn(), errorMessage);
				
				visitResult = TypeDescriptor.ERROR;
			}
		}
	}

	@Override
	public void visit(NodePrint node) {
		node.getId().accept(this);
		if (!(visitResult.equals(TypeDescriptor.ERROR))) visitResult = TypeDescriptor.OK;
	}

	@Override
	public void visit(NodeProgram node) {
		node.getDeclarationsStatements().forEach(ds -> ds.accept(this));
		logMessage("type checking concluso");
	}

	private void logMessage(String message) {
		log.append("[+] ").append(message).append("\n");
	}
	
	private void logError(int line, int column, String errorMessage) {
		log.append("[-] ").append(errorMessage).append("\n");
		errors.add(new CompilerError(line, column, errorMessage));
	}
	
}
