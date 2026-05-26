package com.dataflare.identity.application;

public class UserInactiveException extends RuntimeException {

	public UserInactiveException() {
		super("The user account is not active.");
	}
}
