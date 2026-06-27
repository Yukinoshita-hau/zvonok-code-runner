package com.zvonok.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.zvonok.service.registry.LanguageExecutorRegistry;
import com.zvonok.service.dto.ExecutionRequestDto;
import com.zvonok.service.dto.ExecutionResponseDto;
import com.zvonok.service.interfaces.LanguageExecutor;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/internal")
@RequiredArgsConstructor
public class ExecutorController {

	private final LanguageExecutorRegistry executorRegistry;

	@PostMapping("/code-runs")
	public ResponseEntity<ExecutionResponseDto> codeRuns(@RequestBody ExecutionRequestDto dto) {
		LanguageExecutor executor = executorRegistry.getExecutor(dto.getLanguage());
		ExecutionResponseDto response = executor.execute(dto);

		return ResponseEntity.ok(response);
	}
}
