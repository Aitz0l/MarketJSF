package exceptions;

public class OwnSaleException extends Exception {
	private static final long serialVersionUID = 1L;

	public OwnSaleException() {
		super();
	}

	public OwnSaleException(String s) {
		super(s);
	}
}