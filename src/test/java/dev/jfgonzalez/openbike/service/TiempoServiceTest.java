package dev.jfgonzalez.openbike.service;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import dev.jfgonzalez.openbike.dto.Tiempo;

// Tests sin internet: OpenWeather se simula con MockRestServiceServer
class TiempoServiceTest {

    private static final String GEO = "[{\"name\":\"Oviedo\",\"lat\":43.36,\"lon\":-5.84,\"country\":\"ES\",\"state\":\"Asturias\"}]";

    // 2026-12-10 12:15 UTC, ciudad con desfase de 3600 s (UTC+1)
    private static final String ACTUAL = "{\"dt\":1796904900,\"timezone\":3600,\"name\":\"Oviedo\","
            + "\"main\":{\"temp\":9.46},\"wind\":{\"speed\":4.0,\"deg\":270,\"gust\":8.5},\"rain\":{\"1h\":0.3}}";

    // tramos: 10-dic 09:00 UTC, 10-dic 12:00 UTC, 11-dic 09:00 UTC (sin rain ni gust)
    private static final String PREVISION = "{\"city\":{\"timezone\":3600},\"list\":["
            + "{\"dt\":1796893200,\"main\":{\"temp\":5.0},\"wind\":{\"speed\":4.0,\"deg\":10},\"pop\":0.2},"
            + "{\"dt\":1796904000,\"main\":{\"temp\":10.0},\"wind\":{\"speed\":6.0,\"deg\":20},\"pop\":0.6,\"rain\":{\"3h\":1.5}},"
            + "{\"dt\":1796979600,\"main\":{\"temp\":7.0},\"wind\":{\"speed\":2.0,\"deg\":30},\"pop\":0.1}]}";

    @Test
    void devuelveElTiempoDeUnaCiudad() {
        RestClient.Builder b = RestClient.builder().baseUrl("https://api.openweathermap.org");
        MockRestServiceServer server = MockRestServiceServer.bindTo(b).build();
        server.expect(requestTo(containsString("/geo/1.0/direct?q=Oviedo")))
                .andRespond(withSuccess(GEO, MediaType.APPLICATION_JSON));
        server.expect(requestTo(containsString("/data/2.5/weather")))
                .andRespond(withSuccess(ACTUAL, MediaType.APPLICATION_JSON));
        server.expect(requestTo(containsString("/data/2.5/forecast")))
                .andRespond(withSuccess(PREVISION, MediaType.APPLICATION_JSON));

        TiempoService service = TiempoService.forTest(b, "clave-falsa", "https://api.openweathermap.org");
        Tiempo t = service.getTiempoPorNombre("Oviedo").orElseThrow();

        assertEquals("Oviedo", t.ciudad());
        assertEquals(9.5, t.temperatura());
        assertEquals(0.3, t.precipitacion());
        assertEquals(14.4, t.viento());   // 4 m/s * 3.6
        assertEquals(30.6, t.rachas());   // 8.5 m/s * 3.6
        assertEquals("O", t.direccionViento());
        assertEquals("2026-12-10 13:15", t.hora());

        assertEquals(2, t.dias().size());
        Tiempo.Dia hoy = t.dias().get(0);
        assertEquals("2026-12-10", hoy.fecha());
        assertEquals(5.0, hoy.tempMin());
        assertEquals(10.0, hoy.tempMax());
        assertEquals(1.5, hoy.lluviaMm());
        assertEquals(60, hoy.probLluvia());
        assertEquals(21.6, hoy.vientoMax());
        assertEquals(0.0, t.dias().get(1).lluviaMm()); // sin "rain" -> 0
        server.verify();
    }

    @Test
    void ciudadInexistenteDevuelveVacio() {
        RestClient.Builder b = RestClient.builder().baseUrl("https://api.openweathermap.org");
        MockRestServiceServer server = MockRestServiceServer.bindTo(b).build();
        server.expect(requestTo(containsString("q=Zzzz"))).andRespond(withSuccess("[]", MediaType.APPLICATION_JSON));

        TiempoService service = TiempoService.forTest(b, "clave-falsa", "https://api.openweathermap.org");
        assertTrue(service.getTiempoPorNombre("Zzzz").isEmpty());
    }

    @Test
    void sinApiKeyLanzaError() {
        TiempoService service = TiempoService.forTest(RestClient.builder(), "", "https://api.openweathermap.org");
        assertThrows(IllegalStateException.class, () -> service.getTiempoPorNombre("Oviedo"));
    }

    @Test
    void puntosCardinalesYUnidades() {
        assertEquals("N", TiempoService.puntoCardinal(350));
        assertEquals("E", TiempoService.puntoCardinal(90));
        assertEquals(36.0, TiempoService.aKmh(10.0));
    }
}