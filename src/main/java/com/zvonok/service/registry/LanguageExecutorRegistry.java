package com.zvonok.service.registry;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.zvonok.service.interfaces.LanguageExecutor;

@Service
public class LanguageExecutorRegistry {

	private final Map<String, LanguageExecutor> executors;

	public LanguageExecutorRegistry(List<LanguageExecutor> executorList) {
		this.executors = executorList.stream()
				.collect(Collectors.toMap(
						executor -> executor.getLanguage().toLowerCase(),
						executor -> executor,
						(first, second) -> {
							throw new IllegalStateException(
									"Duplicate language executor: " + first.getLanguage()
							);
						}
				));

		System.out.println("Found executors: " + executors.keySet());
	}

	public LanguageExecutor getExecutor(String language) {
		if (language == null || language.isBlank()) {
			throw new IllegalArgumentException("Language is required");
		}

		LanguageExecutor executor = executors.get(language.toLowerCase());

		if (executor == null) {
			throw new IllegalArgumentException("Unsupported language: " + language);
		}

		return executor;
	}
}
