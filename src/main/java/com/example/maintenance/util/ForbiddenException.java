package com.example.maintenance.util;

public class ForbiddenException extends RuntimeException {
	public ForbiddenException(String m) {
		super(m);
	}
}