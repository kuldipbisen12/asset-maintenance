package com.example.maintenance.util;

public class BadRequestException extends RuntimeException {
	public BadRequestException(String m) {
		super(m);
	}
}