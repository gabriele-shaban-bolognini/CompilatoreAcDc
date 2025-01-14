package symbolTable;

import abstractSyntaxTree.LanguageType;

public class Attributes {
	
	private final LanguageType 	type;
	private final char 			register;
	private 	  boolean 		initialized;
	private 	  int 			declarationLine;
	private 	  int 			declarationColumn;
	
	public Attributes(LanguageType type, char register, int declarationLine, int declarationColumn) throws SymbolTableException {
		super();
		
		if (type == null) throw new SymbolTableException("type non puo' essere null");
		
		setDeclarationLine(declarationLine);
		setDeclarationColumn(declarationColumn);
		
		this.type		 		= type;
		this.register			= register;
		this.initialized 		= false;
	}
	
	@Override
	public String toString() {
		return String.format("<type=%s, register=%c, initialized=%s, declaration=[%d:%d]>", type, register, initialized, declarationLine, declarationColumn);
	}

	public LanguageType getType() {
		return type;
	}

	public char getRegister() {
		return register;
	}
	
	public boolean isInitialized() {
		return initialized;
	}
	
	public int getDeclarationLine() {
		return declarationLine;
	}

	public void setDeclarationLine(int declarationLine) throws SymbolTableException {
		if (declarationLine < 1) throw new SymbolTableException("declarationLine non puo' essere minore di 1");
		
		this.declarationLine = declarationLine;
	}

	public int getDeclarationColumn() {
		return declarationColumn;
	}

	public void setDeclarationColumn(int declarationColumn) throws SymbolTableException {
		if (declarationColumn < 1) throw new SymbolTableException("declarationColumn non puo' essere minore di 1");

		this.declarationColumn = declarationColumn;
	}

	public void setInitialized(boolean initialized) {
		this.initialized = initialized;
	}

}