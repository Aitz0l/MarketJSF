package exceptions;

public class SaleAlreadySoldException extends Exception {
	private static final long serialVersionUID = 1L;

	public SaleAlreadySoldException() {
		super();
	}

	public SaleAlreadySoldException(String s) {
		super(s);
	}
}