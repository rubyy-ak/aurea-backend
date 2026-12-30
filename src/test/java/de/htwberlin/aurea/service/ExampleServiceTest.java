package de.htwberlin.aurea.service;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ExampleServiceTest {

    @Test
    void returnsFourFixedExamples() {
        ExampleService service = new ExampleService();

        assertThat(service.examples()).hasSize(4);
        assertThat(service.examples().get(0).name()).isEqualTo("Baccarat Rouge 540");
    }
}