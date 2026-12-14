package dev.jfgonzalez.openbike.model;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@NoArgsConstructor @Getter @Setter @ToString @EqualsAndHashCode(onlyExplicitlyIncluded = true)
@Entity 
@Table(name = "competicion")
public class Competicion {
    @EqualsAndHashCode.Include
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = true)
    private String nombre;

    @ToString.Exclude
    @OneToMany(mappedBy = "competicion")
    private List<Etapa> etapas = new ArrayList<>();

    public void addEtapa(Etapa e) {
        etapas.add(e);
        e.setCompeticion(this);
    }

    public void removeEtapa(Etapa e) {
        etapas.remove(e);
        e.setCompeticion(null);
    }
}
