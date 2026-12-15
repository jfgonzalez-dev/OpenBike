package dev.jfgonzalez.openbike.dto;

import dev.jfgonzalez.openbike.model.Localizacion;

public record LocalizacionDto(Long id, String nombre, Double latitud, Double longitud, Integer orden) {
    public static LocalizacionDto from(Localizacion l) {
        return new LocalizacionDto(l.getId(), l.getNombre(), l.getLatitud(), l.getLongitud(), l.getOrden());
    }
}