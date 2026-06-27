package com.zvonok.service.dto;

import java.nio.file.Path;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class DockerRunConfig {
	private String image;
	private String command;
	private Path workspace;
	private String stdin;
	private int timeoutSeconds;
}
