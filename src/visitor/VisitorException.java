package visitor;

public class VisitorException extends Exception {

	private static final long serialVersionUID = 1L;

	
	
	public VisitorException() {
		super();
	}

	public VisitorException(String message) {
		super(message);
	}

	public VisitorException(Throwable cause) {
		super(cause);
	}

	public VisitorException(String message, Throwable cause) {
		super(message, cause);
	}

	public VisitorException(String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace) {
		super(message, cause, enableSuppression, writableStackTrace);
	}

}
