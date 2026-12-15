package dev.jfgonzalez.openbike.dto;

import java.util.List;

public record BusquedaResultado(
        List<NombreItem> competiciones,
        List<EtapaResumen> etapas,
        List<CorredorResumen> corredores,
        List<NombreItem> equipos) {

    public int total() {
        return competiciones.size() + etapas.size() + corredores.size() + equipos.size();
    }
}