package com.zvonok.service.executor;

import java.nio.file.Path;
import org.springframework.stereotype.Service;
import com.zvonok.service.DockerCodeRunner;
import com.zvonok.service.dto.DockerRunConfig;
import com.zvonok.service.dto.ExecutionRequestDto;
import com.zvonok.service.dto.ExecutionResponseDto;
import com.zvonok.service.enums.ExecutionLanguage;
import com.zvonok.service.interfaces.LanguageExecutor;
import com.zvonok.util.JavaScriptWorkspaceManager;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class JavaScriptExecutor implements LanguageExecutor {

	private final JavaScriptWorkspaceManager workspaceManager;
	private final DockerCodeRunner dockerCodeRunner;

	@Override
	public ExecutionResponseDto execute(ExecutionRequestDto request) {
		Path workspace = workspaceManager.createWorkspace(request.getCode());

		try {
			DockerRunConfig config = DockerRunConfig.builder()
					.image("node:22-alpine")
					.command("timeout 5s node main.js")
					.workspace(workspace)
					.stdin(request.getStdin())
					.timeoutSeconds(7)
					.build();

			return dockerCodeRunner.run(config);
		} finally {
			workspaceManager.deleteWorkspace(workspace);
		}
	}

	@Override
	public String getLanguage() {
		return ExecutionLanguage.JAVASCRIPT.getLanguage();
	}
}
