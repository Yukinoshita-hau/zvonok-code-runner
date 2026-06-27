package com.zvonok.service.interfaces;

import com.zvonok.service.dto.ExecutionRequestDto;
import com.zvonok.service.dto.ExecutionResponseDto;

public interface LanguageExecutor {

	ExecutionResponseDto execute(ExecutionRequestDto dto);

	String getLanguage();
}
