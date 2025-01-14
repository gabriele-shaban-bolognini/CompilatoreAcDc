package abstractSyntaxTree;

import java.util.List;

import visitor.Visitor;

public class NodeProgram extends NodeAST {

	private final List<NodeDeclarationStatement> declarationsStatements;
	
	public NodeProgram(int line, int column, List<NodeDeclarationStatement> declarationsStatements) throws ASTException {
		super(line, column);
		
		if(declarationsStatements == null) throw new ASTException("declarationsStatements non puo' essere null");
		
		this.declarationsStatements = declarationsStatements;
	}

	@Override
	public String toString() {
		return "<NodeProgram declarationsStatements=" + declarationsStatements + ">";
	}

	public List<NodeDeclarationStatement> getDeclarationsStatements() {
		return List.copyOf(declarationsStatements);
	}
	
	@Override
	public int getLine() {
		return line;
	}

	@Override
	public int getColumn() {
		return column;
	}

	@Override
	public void accept(Visitor visitor) {
		visitor.visit(this);
	}
	
}
