package com.zvonok.util;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import com.zvonok.util.interfaces.WorkspaceManager;

@Component
public class JavaScriptWorkspaceManager implements WorkspaceManager {

	private static final String FILE_NAME = "main.js";

	@Value("${WORKSPACE_ROOT}")
	private String workspaceRoot;

	public Path createWorkspace(String code) {
		try {
			Path root = Path.of(workspaceRoot);
            Files.createDirectories(root);

			Path workspace = Files.createTempDirectory(root, "zvonok-js-");
			Path filePath = workspace.resolve(FILE_NAME);

			Files.writeString(filePath, code, StandardCharsets.UTF_8);

			return workspace;
		} catch (IOException e) {
			throw new IllegalStateException("Failed to create js workspace", e);
		}
	}

	public void deleteWorkspace(Path workspace) {
		if (workspace == null) {
			return;
		}

		try (var paths = Files.walk(workspace)) {
			paths.sorted((a, b) -> b.compareTo(a)).forEach(path -> {
				try {
					Files.deleteIfExists(path);
				} catch (IOException e) {
					System.err.println("Failed to delete file: " + path);
				}
			});
		} catch (IOException e) {
			System.err.println("Failed to delete workspace: " + workspace);
		}
	}
}
