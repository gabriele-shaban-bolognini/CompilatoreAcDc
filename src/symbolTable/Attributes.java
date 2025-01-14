package symbolTable;

import abstractSyntaxTree.LanguageType;

public class Attributes {
	
	private final LanguageType 	type;
	private final char 			register;
	private 	  boolean 		initialized;
	private 	  int 			declarationLine;
	private 	  int 			declarationColumn;
	
	public Attributes(LanguageType type, char register, int declarationLine, int declarationColumn) {
		super();
		
		if (type == null) 			throw new NullPointerException("type non puo' essere null");
		if (declarationLine < 1) 	throw new IllegalArgumentException("declarationLine non puo' essere minore di 1");
		if (declarationColumn < 1) 	throw new IllegalArgumentException("declarationColumn non puo' essere minore di 1");
		
		this.type		 		= type;
		this.register			= register;
		this.initialized 		= false;
		this.declarationLine 	= declarationLine;
		this.declarationColumn 	= declarationColumn;
	}
	
	@Override
	public String toString() {
		return String.format("<tipo=%s, registro=%c, inizializzato=%s, dichiarato=[%d:%d]>", 
				type, 
				register, 
				initialized, 
				declarationLine, 
				declarationColumn);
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

	public void setDeclarationLine(int declarationLine) {
		if (declarationLine < 1) throw new IllegalArgumentException("declarationLine non puo' essere minore di 1");
		
		this.declarationLine = declarationLine;
	}

	public int getDeclarationColumn() {
		return declarationColumn;
	}

	public void setDeclarationColumn(int declarationColumn) {
		if (declarationColumn < 1) throw new IllegalArgumentException("declarationColumn non puo' essere minore di 1");

		this.declarationColumn = declarationColumn;
	}

	public void setInitialized(boolean initialized) {
		this.initialized = initialized;
	}

}