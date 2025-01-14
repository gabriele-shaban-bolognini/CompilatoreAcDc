package visitor;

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

public interface Visitor {
	
	public abstract boolean hasErrors();
	public abstract List<CompilerError> getErrors();
	
	public abstract void visit (NodeAssign node);
	public abstract void visit (NodeBinaryOperation node);
	public abstract void visit (NodeConstant node);
	public abstract void visit (NodeConvert node);
	public abstract void visit (NodeDeclaration node);
	public abstract void visit (NodeDereference node);
	public abstract void visit (NodeId node);
	public abstract void visit (NodePrint node);
	public abstract void visit (NodeProgram node);
	
}
