package com.zvonok.util.interfaces;

import java.nio.file.Path;

public interface WorkspaceManager {
	Path createWorkspace(String code);
	void deleteWorkspace(Path workspace);
}
