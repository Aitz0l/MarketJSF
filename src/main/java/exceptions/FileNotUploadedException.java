package exceptions;

public class FileNotUploadedException extends Exception {
	private static final long serialVersionUID = 1L;

	public FileNotUploadedException() {
		super();
	}

	public FileNotUploadedException(String s) {
		super(s);
	}
}
