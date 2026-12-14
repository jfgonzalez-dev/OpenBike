package dev.jfgonzalez.openbike.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import dev.jfgonzalez.openbike.dto.Tiempo;

/**
 * Servicio que consulta la API de OpenWeatherMap (https://openweathermap.org).
 * Necesita una API key, que se lee de la variable de entorno OPENWEATHER_API_KEY
 * (asi la clave NO se sube a GitHub).
 */
@Service
public class TiempoService {

    private static final String URL_POR_DEFECTO = "https://api.openweathermap.org";
    private static final int TRAMOS = 24; // la prevision es cada 3 horas: 24 tramos = 3 dias
    private static final DateTimeFormatter FORMATO_HORA = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final RestClient client;
    private final String apiKey;

    // Unico constructor: Spring lo usa automaticamente sin necesitar @Autowired
    public TiempoService(
            @Value("${OPENWEATHER_API_KEY:}") String apiKey,
            @Value("${OPENWEATHER_API_URL:https://api.openweathermap.org}") String apiUrl) {
        String baseUrl = (apiUrl == null || apiUrl.isBlank()) ? URL_POR_DEFECTO : apiUrl;
        this.client = RestClient.builder().baseUrl(baseUrl).build();
        this.apiKey = apiKey;
    }

    // Factoria de prueba para tests con MockRestServiceServer sin anadir un segundo constructor
    static TiempoService forTest(RestClient.Builder restClientBuilder, String apiKey, String apiUrl) {
        String baseUrl = (apiUrl == null || apiUrl.isBlank()) ? URL_POR_DEFECTO : apiUrl;
        TiempoService service = new TiempoService(apiKey, baseUrl);
        service.setClientForTest(restClientBuilder.baseUrl(baseUrl).build());
        return service;
    }

    private void setClientForTest(RestClient client) {
        try {
            var field = TiempoService.class.getDeclaredField("client");
            field.setAccessible(true);
            field.set(this, client);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("No se pudo inyectar RestClient de prueba", e);
        }
    }

    /** Busca la ciudad por nombre y devuelve su tiempo. Vacio si no la encuentra. */
    public Optional<Tiempo> getTiempoPorNombre(String nombre) {
        comprobarApiKey();

        // 1. Geocoding: nombre de ciudad -> coordenadas
        GeoLugar[] lugares = client.get()
                .uri(u -> u.path("/geo/1.0/direct")
                        .queryParam("q", nombre)
                        .queryParam("limit", 1)
                        .queryParam("appid", apiKey)
                        .build())
                .retrieve()
                .body(GeoLugar[].class);

        if (lugares == null || lugares.length == 0) {
            return Optional.empty();
        }
        GeoLugar lugar = lugares[0];
        return Optional.of(getTiempo(lugar.name(), lugar.country(), lugar.lat(), lugar.lon()));
    }

    /** Pide el tiempo directamente con coordenadas. */
    public Tiempo getTiempo(String ciudad, String pais, double lat, double lon) {
        comprobarApiKey();

        // 2. Tiempo actual
        Actual c = client.get()
                .uri(u -> u.path("/data/2.5/weather")
                        .queryParam("lat", lat)
                        .queryParam("lon", lon)
                        .queryParam("units", "metric") // temperatura en °C
                        .queryParam("appid", apiKey)
                        .build())
                .retrieve()
                .body(Actual.class);

        // 3. Prevision cada 3 horas
        Prevision p = client.get()
                .uri(u -> u.path("/data/2.5/forecast")
                        .queryParam("lat", lat)
                        .queryParam("lon", lon)
                        .queryParam("units", "metric")
                        .queryParam("cnt", TRAMOS)
                        .queryParam("appid", apiKey)
                        .build())
                .retrieve()
                .body(Prevision.class);

        double viento = aKmh(c.wind().speed());
        double rachas = aKmh(c.wind().gust());
        double lluviaAhora = c.rain() == null || c.rain().hora() == null ? 0 : c.rain().hora();

        return new Tiempo(ciudad, pais, lat, lon,
                aHoraLocal(c.dt(), c.timezone()),
                redondear(c.main().temp()), lluviaAhora, viento, rachas,
                puntoCardinal(c.wind().deg()),
                resumirPorDias(p));
    }

    /**
     * OpenWeather da la prevision en tramos de 3 horas, no por dias.
     * Aqui agrupamos los tramos por fecha y sacamos min, max, lluvia total...
     */
    private List<Tiempo.Dia> resumirPorDias(Prevision p) {
        // TreeMap para que las fechas salgan ordenadas
        Map<LocalDate, List<Tramo>> porDia = new TreeMap<>();
        for (Tramo t : p.list()) {
            // dt va en UTC, le sumamos el desfase de la ciudad para saber su fecha local
            LocalDate fecha = LocalDateTime.ofEpochSecond(t.dt() + p.city().timezone(), 0, ZoneOffset.UTC).toLocalDate();
            porDia.computeIfAbsent(fecha, f -> new ArrayList<>()).add(t);
        }

        List<Tiempo.Dia> dias = new ArrayList<>();
        for (Map.Entry<LocalDate, List<Tramo>> e : porDia.entrySet()) {
            double min = Double.MAX_VALUE;
            double max = -Double.MAX_VALUE;
            double lluvia = 0;
            double prob = 0;
            double vientoMax = 0;
            for (Tramo t : e.getValue()) {
                min = Math.min(min, t.main().temp());
                max = Math.max(max, t.main().temp());
                if (t.rain() != null && t.rain().tresHoras() != null) {
                    lluvia += t.rain().tresHoras();
                }
                prob = Math.max(prob, t.pop()); // pop va de 0 a 1
                vientoMax = Math.max(vientoMax, t.wind().speed());
            }
            dias.add(new Tiempo.Dia(e.getKey().toString(), redondear(min), redondear(max),
                    redondear(lluvia), (int) Math.round(prob * 100), aKmh(vientoMax)));
        }
        return dias;
    }

    private void comprobarApiKey() {
        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException("Falta la API key: define la variable de entorno OPENWEATHER_API_KEY");
        }
    }

    // OpenWeather da el viento en m/s; lo pasamos a km/h (x 3.6)
    static double aKmh(Double metrosPorSegundo) {
        return metrosPorSegundo == null ? 0 : redondear(metrosPorSegundo * 3.6);
    }

    static double redondear(double valor) {
        return Math.round(valor * 10) / 10.0;
    }

    private static String aHoraLocal(long dt, int desfaseSegundos) {
        return LocalDateTime.ofEpochSecond(dt + desfaseSegundos, 0, ZoneOffset.UTC).format(FORMATO_HORA);
    }

    // Pasa los grados del viento a N, NE, E...
    static String puntoCardinal(double grados) {
        String[] puntos = { "N", "NE", "E", "SE", "S", "SO", "O", "NO" };
        return puntos[(int) Math.round(grados / 45) % 8];
    }

    // ---- Clases solo para leer el JSON de OpenWeather (los nombres tienen que coincidir) ----

    @JsonIgnoreProperties(ignoreUnknown = true)
    record GeoLugar(String name, String country, double lat, double lon) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record Actual(long dt, int timezone, Principal main, Viento wind, Lluvia rain) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record Prevision(List<Tramo> list, Ciudad city) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record Tramo(long dt, Principal main, Viento wind, double pop, Lluvia rain) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record Ciudad(int timezone) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    record Principal(double temp) {
    }

    // gust solo viene a veces, por eso Double (puede ser null)
    @JsonIgnoreProperties(ignoreUnknown = true)
    record Viento(double speed, double deg, Double gust) {
    }

    // "rain" solo viene si ha llovido: {"1h": 0.5} en el actual y {"3h": 1.2} en la prevision
    @JsonIgnoreProperties(ignoreUnknown = true)
    record Lluvia(@JsonProperty("1h") Double hora, @JsonProperty("3h") Double tresHoras) {
    }
}
