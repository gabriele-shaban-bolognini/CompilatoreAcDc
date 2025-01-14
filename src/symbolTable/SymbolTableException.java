package symbolTable;

public class SymbolTableException extends Exception {

	private static final long serialVersionUID = 1L;

	
	
	public SymbolTableException() {
		super();
	}

	public SymbolTableException(String message) {
		super(message);
	}

	public SymbolTableException(Throwable cause) {
		super(cause);
	}

	public SymbolTableException(String message, Throwable cause) {
		super(message, cause);
	}

	public SymbolTableException(String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace) {
		super(message, cause, enableSuppression, writableStackTrace);
	}

}
