package dev.jfgonzalez.openbike.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@NoArgsConstructor @Getter @Setter @ToString @EqualsAndHashCode(onlyExplicitlyIncluded = true)
@Entity
@Table(name = "etapa")
public class Etapa {
    @EqualsAndHashCode.Include
    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nombre;

    // Dia en el que se corre la etapa (puede ser null en etapas antiguas)
    @Column(nullable = true)
    private LocalDate fecha;

    @ToString.Exclude
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "competicion_id", nullable = false)
    private Competicion competicion;

    @ToString.Exclude
    @OneToMany(mappedBy = "etapa")
    private List<Localizacion> localizaciones = new ArrayList<>();

    public void addLocalizacion(Localizacion l) {
        localizaciones.add(l);
        l.setEtapa(this);
    }

    public void removeLocalizacion(Localizacion l) {
        localizaciones.remove(l);
        l.setEtapa(null);
    }

    @ToString.Exclude
    @OneToMany(mappedBy = "etapa")
    private List<Clasificacion> clasificaciones = new ArrayList<>();

    public void addClasificacion(Clasificacion c) {
        clasificaciones.add(c);
        c.setEtapa(this);
    }

    public void removeClasificacion(Clasificacion c) {
        clasificaciones.remove(c);
        c.setEtapa(null);
    }
}
