package com.dataflare.identity.application;

public class InvalidAccessTokenException extends RuntimeException {

	public InvalidAccessTokenException() {
		super("Access token is invalid or expired.");
	}
}
