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
import abstractSyntaxTree.NodeId;
import abstractSyntaxTree.NodePrint;
import abstractSyntaxTree.NodeProgram;
import compiler.CompilerError;
import symbolTable.SymbolTable;
import symbolTable.Attributes;

public class CodeGeneratorVisitor implements Visitor {
	
	private final SymbolTable			symbolTable;
	private final List<CompilerError>	errors;
	private final StringBuilder 		code;
	private final StringBuilder 		log;
	private 	  String 				visitResult;

	public CodeGeneratorVisitor(SymbolTable symbolTable) {
		super();
		
		if (symbolTable == null) throw new NullPointerException("symbolTable non puo' essere null");
		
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
		Attributes attributes = symbolTable.get(node.getId().getName());
		char register = attributes.getRegister();
		LanguageOperator operator = node.getOperator();

		node.getExpression().accept(this);
		
		if (operator == null) code.append(String.format("%s s%c 0 k\n", visitResult, register));
		else {
			switch (operator) {
				case PLUS:  {
					code.append(String.format("l%c %s + s%c 0 k\n", register, visitResult, register));
					break;
				}
				case MINUS:  {
					code.append(String.format("l%c %s - s%c 0 k\n", register, visitResult, register));
					break;
				}
				case TIMES:  {
					code.append(String.format("l%c %s * s%c 0 k\n", register, visitResult, register));
					break;
				}
				case DIVIDE:  {
					code.append(String.format("l%c %s / s%c 0 k\n", register, visitResult, register));
					break;
				}
				default: {
					logError(node.getLine(), node.getColumn(),
							String.format("[%d:%d] operatore %s non supportato", 
									node.getLine(),
									node.getColumn(), 
									node.getOperator()));
				}
			}
			
		}
		
		
		logMessage(String.format("[%d:%d] generazione assegnamento", node.getLine(), node.getColumn()));
	}

	@Override
	public void visit(NodeBinaryOperation node) {
		node.getLeft().accept(this);
		String leftCode = visitResult;
		
		node.getRight().accept(this);
		String rightCode = visitResult;
		
		visitResult = String.format("%s %s %s", leftCode, rightCode, node.getOperator().toString());
		
		logMessage(String.format("[%d:%d] generazione operazione binaria", node.getLine(), node.getColumn()));
	}

	@Override
	public void visit(NodeConstant node) {
		visitResult = node.getType() == LanguageType.STRING ? "[" + node.getValue() + "]" : node.getValue();
	}

	@Override
	public void visit(NodeConvert node) {
		node.getExpression().accept(this);
		
		visitResult += " 5 k";
		
		logMessage(String.format("[%d:%d] generazione conversione in float", node.getLine(), node.getColumn()));
	}

	@Override
	public void visit(NodeDeclaration node) {
	
		if (node.getInitialization() != null) {
			node.getInitialization().accept(this);
			code.append(visitResult).append(" s").append(symbolTable.get(node.getId().getName()).getRegister()).append(" 0 k\n");
		}
		
		logMessage(String.format("[%d:%d] generazione dichiarazione", node.getLine(), node.getColumn()));
	}

	@Override
	public void visit(NodeDereference node) {
		visitResult = "l" + symbolTable.get(node.getId().getName()).getRegister();

		logMessage(String.format("[%d:%d] generazione dereferenziamento", node.getLine(), node.getColumn()));
	}

	@Override
	public void visit(NodeId node) {
	}

	@Override
	public void visit(NodePrint node) {
		Attributes attributes = symbolTable.get(node.getId().getName());
		code.append("l").append(attributes.getRegister()).append(attributes.getType().equals(LanguageType.STRING) ? " P\n" : " p P\n");

		logMessage(String.format("[%d:%d] generazione stampa", node.getLine(), node.getColumn()));
	}

	@Override
	public void visit(NodeProgram node) {
		node.getDeclarationsStatements().forEach(ds -> ds.accept(this));
		logMessage("generazione codice conclusa");
	}

	private void logMessage(String message) {
		log.append("[+] ").append(message).append("\n");
	}
	
	private void logError(int line, int column, String errorMessage) {
		log.append("[-] ").append(errorMessage).append("\n");
		errors.add(new CompilerError(line, column, errorMessage));
	}
	
}
