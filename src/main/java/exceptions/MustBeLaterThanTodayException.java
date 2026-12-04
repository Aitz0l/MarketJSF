package exceptions;

public class MustBeLaterThanTodayException extends Exception {
	private static final long serialVersionUID = 1L;

	public MustBeLaterThanTodayException() {
		super();
	}

	public MustBeLaterThanTodayException(String s) {
		super(s);
	}
}
