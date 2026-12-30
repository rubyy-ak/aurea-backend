package de.htwberlin.aurea.weather;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class OpenMeteoWeatherClientTest {

    @Test
    void returnsEmptyWhenApiIsNotReachable() {
        OpenMeteoWeatherClient client = new OpenMeteoWeatherClient("http://127.0.0.1:1", 52.52, 13.405);

        assertThat(client.currentWeather()).isEmpty();
    }
}