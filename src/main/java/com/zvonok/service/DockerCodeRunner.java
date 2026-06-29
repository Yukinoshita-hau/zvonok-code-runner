package com.zvonok.service;

import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import com.zvonok.service.dto.DockerRunConfig;
import com.zvonok.service.dto.ExecutionResponseDto;
import com.zvonok.service.enums.ExecutionResponseStatus;

@Service
public class DockerCodeRunner {

	private static final int COMPILE_ERROR_EXIT_CODE = 100;
	private static final int TIMEOUT_EXIT_CODE = 124;

	@Value("${DOCKER_WORKSPACE_VOLUME:code_runner_workspaces}")
	private String dockerWorkspaceVolume;

	@Value("${WORKSPACE_ROOT:/workspaces}")
	private String workspaceRoot;

	public ExecutionResponseDto run(DockerRunConfig config) {
		long durationMs = 0L;

		String runDirectoryName = config.getWorkspace().getFileName().toString();
        String containerWorkdir = workspaceRoot + "/" + runDirectoryName;

		ProcessBuilder processBuilder = new ProcessBuilder(
				"docker", "run", "--rm",
				"-i",
				"--init",
				"--memory=256m",
				"--cpus=0.5",
				"--network=none",
				"--pids-limit=128", 
				"-v", dockerWorkspaceVolume + ":" + workspaceRoot + ":rw", 
				"-w", containerWorkdir,
				config.getImage(),
				"sh", "-c", config.getCommand());

		processBuilder.redirectErrorStream(true);

		ExecutorService executor = Executors.newSingleThreadExecutor();

		try {
			long startTime = System.nanoTime();
			Process process = processBuilder.start();

			Future<String> outputFuture =
					executor.submit(() -> new String(process.getInputStream().readAllBytes(),
							StandardCharsets.UTF_8));

			try (var stdin = process.getOutputStream()) {
				if (config.getStdin() != null) {
					String input = config.getStdin();

					if (!input.endsWith("\n")) {
						input += "\n";
					}

					stdin.write(input.getBytes(StandardCharsets.UTF_8));
					stdin.flush();
				}
			}

			boolean finished = process.waitFor(config.getTimeoutSeconds(), TimeUnit.SECONDS);

			durationMs = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startTime);

			if (!finished) {
				process.destroyForcibly();
				process.waitFor();

				return new ExecutionResponseDto(ExecutionResponseStatus.TIME_LIMIT_EXCEEDED,
						"Time limit exceeded", -1, durationMs);
			}

			int exitCode = process.exitValue();
			String output = outputFuture.get();
			ExecutionResponseStatus status = resolveStatus(exitCode);

			if (status == ExecutionResponseStatus.TIME_LIMIT_EXCEEDED) {
				output = "Time limit exceeded";
			}

			return new ExecutionResponseDto(status, output, exitCode, durationMs);
		} catch (Exception e) {
			return new ExecutionResponseDto(ExecutionResponseStatus.INTERNAL_ERROR, e.getMessage(),
					-1, durationMs);
		} finally {
			executor.shutdownNow();
		}
	}


	private ExecutionResponseStatus resolveStatus(int exitCode) {
		if (exitCode == 0) {
			return ExecutionResponseStatus.SUCCESS;
		}

		if (exitCode == COMPILE_ERROR_EXIT_CODE) {
			return ExecutionResponseStatus.COMPILATION_ERROR;
		}

		if (exitCode == TIMEOUT_EXIT_CODE) {
			return ExecutionResponseStatus.TIME_LIMIT_EXCEEDED;
		}

		return ExecutionResponseStatus.RUNTIME_ERROR;
	}
}
