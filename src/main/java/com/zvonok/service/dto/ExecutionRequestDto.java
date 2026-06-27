package com.zvonok.service.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ExecutionRequestDto {
	private String code;
	private String stdin;
	private String language;
}
