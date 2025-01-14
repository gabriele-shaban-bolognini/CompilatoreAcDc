package abstractSyntaxTree;

import visitor.Visitor;

public class NodeId extends NodeAST {

	private final String name;
	
	public NodeId(int line, int column, String name) throws ASTException {
		super(line, column);
		
		if (name == null) 	throw new ASTException("name non puo' essere null");
		
		this.name 	= name;
	}

	@Override
	public String toString() {
		return String.format("[%d:%d] <NodeId name=%s>", line, column, name);
	}

	public String getName() {
		return name;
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
