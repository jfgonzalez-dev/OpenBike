package dev.jfgonzalez.openbike.model;

import java.util.List;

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
@Table(name = "equipo")
public class Equipo {
    @EqualsAndHashCode.Include
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nombre;

    @ToString.Exclude
    @OneToMany(mappedBy = "equipo")
    private List<Corredor> corredores;

    public void addCorredor(Corredor c) {
        corredores.add(c);
        c.setEquipo(this);
    }

    public void removeCorredor(Corredor c) {
        corredores.remove(c);
        c.setEquipo(null);
    }

}
