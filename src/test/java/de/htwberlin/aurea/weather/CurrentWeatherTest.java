package de.htwberlin.aurea.weather;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class CurrentWeatherTest {

    @Test
    void ofPlausibleAcceptsRealisticValues() {
        assertThat(CurrentWeather.ofPlausible(14.2, 3)).contains(new CurrentWeather(14.2, 3));
    }

    @Test
    void ofPlausibleRejectsMissingOrUnrealisticValues() {
        assertThat(CurrentWeather.ofPlausible(null, 3)).isEmpty();
        assertThat(CurrentWeather.ofPlausible(10.0, null)).isEmpty();
        assertThat(CurrentWeather.ofPlausible(500.0, 0)).isEmpty();
        assertThat(CurrentWeather.ofPlausible(10.0, 100)).isEmpty();
        assertThat(CurrentWeather.ofPlausible(Double.NaN, 0)).isEmpty();
    }

    @Test
    void descriptionMatchesWeatherCode() {
        assertThat(new CurrentWeather(10, 0).description()).isEqualTo("klar");
        assertThat(new CurrentWeather(10, 3).description()).isEqualTo("bewölkt");
        assertThat(new CurrentWeather(-2, 71).description()).isEqualTo("verschneit");
        assertThat(new CurrentWeather(20, 95).description()).isEqualTo("Gewitter");
    }
}