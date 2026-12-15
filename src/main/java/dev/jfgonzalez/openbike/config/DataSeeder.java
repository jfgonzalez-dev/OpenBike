package dev.jfgonzalez.openbike.config;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import dev.jfgonzalez.openbike.model.Clasificacion;
import dev.jfgonzalez.openbike.model.Competicion;
import dev.jfgonzalez.openbike.model.Corredor;
import dev.jfgonzalez.openbike.model.Equipo;
import dev.jfgonzalez.openbike.model.Etapa;
import dev.jfgonzalez.openbike.model.Localizacion;
import dev.jfgonzalez.openbike.model.Seguimiento;
import dev.jfgonzalez.openbike.model.SeguimientoTipoEnum;
import dev.jfgonzalez.openbike.model.Usuario;
import dev.jfgonzalez.openbike.model.UsuarioRolEnum;
import dev.jfgonzalez.openbike.repository.ClasificacionRepository;
import dev.jfgonzalez.openbike.repository.CompeticionRepository;
import dev.jfgonzalez.openbike.repository.CorredorRepository;
import dev.jfgonzalez.openbike.repository.EquipoRepository;
import dev.jfgonzalez.openbike.repository.EtapaRepository;
import dev.jfgonzalez.openbike.repository.LocalizacionRepository;
import dev.jfgonzalez.openbike.repository.SeguimientoRepository;
import dev.jfgonzalez.openbike.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.datafaker.Faker;

@Configuration
@RequiredArgsConstructor
public class DataSeeder {

    private final DatabaseSeeder databaseSeeder;

    @Bean
    @Profile("!prod")
    CommandLineRunner seedDatabase() {
        return args -> databaseSeeder.seedIfEmpty();
    }

    @Slf4j
    @Component
    @RequiredArgsConstructor
    public static class DatabaseSeeder {

        private final CompeticionRepository competicionRepository;
        private final EtapaRepository etapaRepository;
        private final LocalizacionRepository localizacionRepository;
        private final EquipoRepository equipoRepository;
        private final CorredorRepository corredorRepository;
        private final ClasificacionRepository clasificacionRepository;
        private final UsuarioRepository usuarioRepository;
        private final SeguimientoRepository seguimientoRepository;

        @Transactional
        public void seedIfEmpty() {
            if (competicionRepository.count() > 0) {
                log.info("Database already contains data; skipping DataSeeder.");
                return;
            }

            Faker faker = new Faker(Locale.forLanguageTag("es-ES"));
            ThreadLocalRandom random = ThreadLocalRandom.current();

            List<Equipo> equipos = seedEquipos(faker, 6);
            List<Corredor> corredores = seedCorredores(faker, equipos, 24);
            List<Competicion> competiciones = seedCompeticiones(faker, corredores, random, 3);
            List<Etapa> etapas = collectEtapas(competiciones);
            List<Usuario> usuarios = seedUsuarios(faker, competiciones, etapas, equipos, corredores, random, 8);

            log.info(
                    "Seeded {} equipos, {} corredores, {} competiciones, {} etapas, and {} usuarios.",
                    equipos.size(),
                    corredores.size(),
                    competiciones.size(),
                    etapas.size(),
                    usuarios.size()
            );
        }

        private List<Equipo> seedEquipos(Faker faker, int count) {
            Set<String> usedNames = new HashSet<>();
            List<Equipo> equipos = new ArrayList<>(count);

            while (equipos.size() < count) {
                String candidate = "Equipo " + faker.company().name();
                if (usedNames.add(candidate)) {
                    Equipo equipo = new Equipo();
                    equipo.setNombre(candidate);
                    equipo.setCorredores(new ArrayList<>());
                    equipos.add(equipoRepository.save(equipo));
                }
            }
            return equipos;
        }

        private List<Corredor> seedCorredores(Faker faker, List<Equipo> equipos, int count) {
            List<Corredor> corredores = new ArrayList<>(count);

            for (int i = 0; i < count; i++) {
                Equipo equipo = equipos.get(i % equipos.size());
                Corredor corredor = new Corredor();
                corredor.setNombre(faker.name().fullName());
                corredor.setClasificaciones(new ArrayList<>());
                equipo.addCorredor(corredor);

                corredorRepository.save(corredor);
                corredores.add(corredor);
            }
            return corredores;
        }

        private List<Competicion> seedCompeticiones(
                Faker faker,
                List<Corredor> corredores,
                ThreadLocalRandom random,
                int count
        ) {
            List<Competicion> competiciones = new ArrayList<>(count);

            for (int i = 1; i <= count; i++) {
                Competicion competicion = new Competicion();
                competicion.setNombre("Vuelta " + faker.address().city() + " #" + i);
                competicion.setEtapas(new ArrayList<>());
                competicionRepository.save(competicion);

                int stageCount = 4;
                for (int s = 1; s <= stageCount; s++) {
                    Etapa etapa = new Etapa();
                    etapa.setNombre("Etapa " + s + ": " + faker.address().cityName());
                    etapa.setLocalizaciones(new ArrayList<>());
                    etapa.setClasificaciones(new ArrayList<>());
                    competicion.addEtapa(etapa);
                    etapaRepository.save(etapa);

                    seedLocalizaciones(faker, etapa, random);
                    seedClasificaciones(corredores, etapa, random);
                }

                competiciones.add(competicion);
            }
            return competiciones;
        }

        private void seedLocalizaciones(Faker faker, Etapa etapa, ThreadLocalRandom random) {
            int checkpoints = random.nextInt(3, 6);

            // Start near Spain/Iberian peninsula and step sequentially to form a clean stage route
            double lat = random.nextDouble(36.3, 42.5);
            double lon = random.nextDouble(-6.5, 2.5);

            for (int i = 0; i < checkpoints; i++) {
                Localizacion loc = new Localizacion();
                loc.setNombre(faker.address().streetAddress());
                loc.setOrden(i + 1);
                loc.setLatitud(Math.round(lat * 100_000.0) / 100_000.0);
                loc.setLongitud(Math.round(lon * 100_000.0) / 100_000.0);

                etapa.addLocalizacion(loc);
                localizacionRepository.save(loc);

                lat += random.nextDouble(0.03, 0.12);
                lon += random.nextDouble(-0.08, 0.12);
            }
        }

        private void seedClasificaciones(List<Corredor> corredores, Etapa etapa, ThreadLocalRandom random) {
            List<Corredor> shuffled = new ArrayList<>(corredores);
            for (int i = shuffled.size() - 1; i > 0; i--) {
                int j = random.nextInt(i + 1);
                Corredor tmp = shuffled.get(i);
                shuffled.set(i, shuffled.get(j));
                shuffled.set(j, tmp);
            }

            long pos = 1L;
            for (Corredor corredor : shuffled) {
                Clasificacion clasificacion = new Clasificacion();
                clasificacion.setPosicion(pos++);
                clasificacion.setCorredor(corredor);
                corredor.getClasificaciones().add(clasificacion);
                etapa.addClasificacion(clasificacion);
                clasificacionRepository.save(clasificacion);
            }
        }

        private List<Etapa> collectEtapas(List<Competicion> competiciones) {
            List<Etapa> etapas = new ArrayList<>();
            for (Competicion comp : competiciones) {
                if (comp.getEtapas() != null) {
                    etapas.addAll(comp.getEtapas());
                }
            }
            return etapas;
        }

        private List<Usuario> seedUsuarios(
            Faker faker,
            List<Competicion> competiciones,
            List<Etapa> etapas,
            List<Equipo> equipos,
            List<Corredor> corredores,
            ThreadLocalRandom random,
            int count
        ) {
            List<Usuario> usuarios = new ArrayList<>(count);
            SeguimientoTipoEnum[] tipos = SeguimientoTipoEnum.values();

            for (int i = 0; i < count; i++) {
                String nombre = faker.name().fullName();
                String baseSlug = faker.credentials().username()
                        .replaceAll("[^a-zA-Z0-9._-]", "")
                        .toLowerCase(Locale.ROOT);
                if (baseSlug.isBlank()) {
                    baseSlug = "usuario";
                }

                Usuario usuario = new Usuario();
                usuario.setNombre(nombre);
                usuario.setEmail(baseSlug + "." + i + "@openbike.local");
                usuario.setRol(i == 0 ? UsuarioRolEnum.ADMIN : UsuarioRolEnum.USER);
                usuario.setActivo(true);
                usuarioRepository.save(usuario);

                Set<SeguimientoKey> seen = new HashSet<>();
                int targetFollows = random.nextInt(3, 7);

                for (int f = 0; f < targetFollows; f++) {
                    SeguimientoTipoEnum tipo = tipos[random.nextInt(tipos.length)];
                    Long itemId = pickItemId(tipo, competiciones, etapas, equipos, corredores, random);
                    if (itemId != null && seen.add(new SeguimientoKey(tipo, itemId))) {
                        Seguimiento seguimiento = new Seguimiento();
                        seguimiento.setTipo(tipo);
                        seguimiento.setItemId(itemId);
                        usuario.addSeguimiento(seguimiento);
                        seguimientoRepository.save(seguimiento);
                    }
                }

                usuarios.add(usuario);
            }
            return usuarios;
        }

        private Long pickItemId(
                SeguimientoTipoEnum tipo,
                List<Competicion> competiciones,
                List<Etapa> etapas,
                List<Equipo> equipos,
                List<Corredor> corredores,
                ThreadLocalRandom random
        ) {
            return switch (tipo) {
                case COMPETICION -> competiciones.isEmpty() ? null : competiciones.get(random.nextInt(competiciones.size())).getId();
                case ETAPA -> etapas.isEmpty() ? null : etapas.get(random.nextInt(etapas.size())).getId();
                case EQUIPO -> equipos.isEmpty() ? null : equipos.get(random.nextInt(equipos.size())).getId();
                case CORREDOR -> corredores.isEmpty() ? null : corredores.get(random.nextInt(corredores.size())).getId();
            };
        }

        private record SeguimientoKey(SeguimientoTipoEnum tipo, Long itemId) {
        }
    }
}