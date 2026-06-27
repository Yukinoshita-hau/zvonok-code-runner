package com.zvonok.service.enums;

public enum ExecutionLanguage {
	JAVA("java"), JAVASCRIPT("javascript");

	private final String language;

	ExecutionLanguage(String language) {
		this.language = language;
	}

	public String getLanguage() {
		return language;
	}
}
