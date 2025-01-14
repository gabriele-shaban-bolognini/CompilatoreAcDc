package compiler;

public class CompilerError implements Comparable<CompilerError> {

	private final int 	 line;
	private final int 	 column;
	private final String errorMessage;
	
	public CompilerError(int line, int column, String errorMessage) {
		super();
		
		if (line < 1) 				throw new IllegalArgumentException("line non puo' essere minore di 1");
		if (column < 1) 			throw new IllegalArgumentException("column non puo' essere minore di 1");
		if (errorMessage == null) 	throw new NullPointerException("errorMessage non puo' essere null");
		
		this.line = line;
		this.column = column;
		this.errorMessage = errorMessage;
	}

	public int getLine() {
		return line;
	}

	public int getColumn() {
		return column;
	}

	@Override
	public String toString() {
		return errorMessage;
	}

	@Override
	public int compareTo(CompilerError o) {
		int lineComparison = Integer.compare(this.line, o.line);
		int columnComparison = Integer.compare(this.column, o.column);
		
		return lineComparison != 0 ? lineComparison : columnComparison;
	}
	
}
