package abstractSyntaxTree;

import visitor.Visitor;

public class NodePrint extends NodeStatement {
	
	private final NodeId id;
	
	public NodePrint(int line, int column, NodeId id) throws ASTException {
		super(line, column);
		
		if (id == null) throw new ASTException("id non puo' essere null");
		
		this.id = id;
	}

	@Override
	public String toString() {
		return String.format("[%d:%d] <NodePrint id=%s>", line, column, id);
	}

	public NodeId getId() {
		return id;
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
