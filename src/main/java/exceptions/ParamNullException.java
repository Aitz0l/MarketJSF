package exceptions;

public class ParamNullException extends Exception {
	private static final long serialVersionUID = 1L;

	public ParamNullException() {
		super();
	}

	public ParamNullException(String s) {
		super(s);
	}
}
