package exceptions;

public class SaleAlreadyExistException extends Exception {
	private static final long serialVersionUID = 1L;

	public SaleAlreadyExistException() {
		super();
	}

	public SaleAlreadyExistException(String s) {
		super(s);
	}
}
