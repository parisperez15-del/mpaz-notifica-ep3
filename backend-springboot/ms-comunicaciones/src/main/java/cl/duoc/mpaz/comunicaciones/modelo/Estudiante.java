package cl.duoc.mpaz.comunicaciones.modelo;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;

/** Estudiante (identificación ficticia). Pertenece a un apoderado (1..N) y asiste a talleres (N..N). */
@Entity
@Table(name = "estudiantes")
public class Estudiante {
    @Id
    private String id;
    private String nombreReferencial;
    private String curso;
    private String apoderadoId;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "estudiante_taller", joinColumns = @JoinColumn(name = "estudiante_id"))
    @Column(name = "taller_id")
    private List<String> talleresIds = new ArrayList<>();

    protected Estudiante() {
    }

    public Estudiante(String id, String nombreReferencial, String curso, String apoderadoId, List<String> talleresIds) {
        this.id = id;
        this.nombreReferencial = nombreReferencial;
        this.curso = curso;
        this.apoderadoId = apoderadoId;
        this.talleresIds = new ArrayList<>(talleresIds);
    }

    public String getId() { return id; }
    public String getNombreReferencial() { return nombreReferencial; }
    public String getCurso() { return curso; }
    public String getApoderadoId() { return apoderadoId; }
    public List<String> getTalleresIds() { return talleresIds; }
}
