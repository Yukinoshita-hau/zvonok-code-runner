package com.zvonok.service.executor;

import java.nio.file.Path;
import org.springframework.stereotype.Service;
import com.zvonok.service.DockerCodeRunner;
import com.zvonok.service.dto.DockerRunConfig;
import com.zvonok.service.dto.ExecutionRequestDto;
import com.zvonok.service.dto.ExecutionResponseDto;
import com.zvonok.service.enums.ExecutionLanguage;
import com.zvonok.service.interfaces.LanguageExecutor;
import com.zvonok.util.JavaWorkspaceManager;
import lombok.RequiredArgsConstructor;

@Service("JavaExecutor")
@RequiredArgsConstructor
public class JavaExecutor implements LanguageExecutor {

	private final JavaWorkspaceManager workspaceManager;
	private final DockerCodeRunner dockerCodeRunner;

	@Override
	public ExecutionResponseDto execute(ExecutionRequestDto request) {
		Path workspace = workspaceManager.createWorkspace(request.getCode());

		try {
			DockerRunConfig config = DockerRunConfig.builder().image("eclipse-temurin:21").command(
					"javac Main.java; compile_exit=$?; if [ $compile_exit -ne 0 ]; then exit 100; fi; timeout 5s java Main")
					.workspace(workspace).stdin(request.getStdin()).timeoutSeconds(7).build();

			return dockerCodeRunner.run(config);
		} finally {
			workspaceManager.deleteWorkspace(workspace);
		}
	}

	@Override
	public String getLanguage() {
		return ExecutionLanguage.JAVA.getLanguage();
	}
}
