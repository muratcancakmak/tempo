package io.github.muratcancakmak.tempo;

import org.springframework.boot.SpringApplication;

public class TestTempoBackendApplication {

	public static void main(String[] args) {
		SpringApplication.from(TempoBackendApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
