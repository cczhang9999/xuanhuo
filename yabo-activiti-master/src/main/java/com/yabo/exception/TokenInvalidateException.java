package com.yabo.exception;

public class TokenInvalidateException extends RuntimeException {
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	public TokenInvalidateException() {
		super();
	}
	
	public TokenInvalidateException(String msg) {
		super(msg);
	}
}
