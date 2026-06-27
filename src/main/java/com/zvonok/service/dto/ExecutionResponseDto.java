package com.zvonok.service.dto;

import com.zvonok.service.enums.ExecutionResponseStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class ExecutionResponseDto {
	private ExecutionResponseStatus status;
	private String stdout;
	private Integer exitCode;
	private long executionTimeMs;
}
