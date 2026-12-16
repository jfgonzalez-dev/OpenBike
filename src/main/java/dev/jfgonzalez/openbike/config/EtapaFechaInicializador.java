package dev.jfgonzalez.openbike.config;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.annotation.Profile;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import dev.jfgonzalez.openbike.model.Competicion;
import dev.jfgonzalez.openbike.model.Etapa;
import dev.jfgonzalez.openbike.repository.CompeticionRepository;
import dev.jfgonzalez.openbike.repository.EtapaRepository;

/**
 * Pone fecha a las etapas que no la tienen, para poder probar el filtro por rango de fechas.
 *
 * El DataSeeder crea las etapas sin fecha, y si la base de datos ya tenia datos ni siquiera se ejecuta.
 * Por eso esto se hace aparte, cuando la aplicacion ya ha arrancado (ApplicationReadyEvent),
 * y solo toca las etapas que tienen la fecha a null.
 *
 * Cada competicion empieza un mes despues que la anterior y tiene una etapa por dia.
 * En el perfil "prod" no se ejecuta, para no inventar fechas con datos reales.
 */
@Component
@Profile("!prod")
public class EtapaFechaInicializador {

    private static final LocalDate PRIMER_DIA = LocalDate.of(2026, 7, 1);

    private final CompeticionRepository competicionRepository;
    private final EtapaRepository etapaRepository;

    public EtapaFechaInicializador(CompeticionRepository competicionRepository, EtapaRepository etapaRepository) {
        this.competicionRepository = competicionRepository;
        this.etapaRepository = etapaRepository;
    }

    @EventListener(ApplicationReadyEvent.class)
    @Transactional
    public void asignarFechas() {
        List<Competicion> competiciones = new ArrayList<>(competicionRepository.findAll());
        competiciones.sort(Comparator.comparing(Competicion::getId));

        for (int i = 0; i < competiciones.size(); i++) {
            List<Etapa> etapas = new ArrayList<>(competiciones.get(i).getEtapas());
            etapas.sort(Comparator.comparing(Etapa::getId));

            for (int j = 0; j < etapas.size(); j++) {
                Etapa etapa = etapas.get(j);
                if (etapa.getFecha() == null) {
                    etapa.setFecha(PRIMER_DIA.plusDays(i * 30L + j));
                    etapaRepository.save(etapa);
                }
            }
        }
    }
}
