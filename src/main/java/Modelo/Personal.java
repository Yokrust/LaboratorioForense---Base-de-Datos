package Modelo;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class Personal {
    private final int idPersonal;
    private int idTrabajo;
    private String nombre;
    private String apellido;
    private String genero;
    private LocalDateTime fechaNacimiento;
    private LocalDateTime fechaAlta;
    private LocalDateTime fechaBaja;
    private String cualificacion;
    private String detallesAdicionales;
    private String nombreTrabajo;

    public Personal(int idPersonal, int idTrabajo, String nombre, String apellido,
                    String genero,LocalDateTime fechaNacimiento, LocalDateTime fechaAlta,
                    LocalDateTime fechaBaja,String cualificacion, String detallesAdicionales) {

        this.idPersonal = idPersonal;
        this.idTrabajo = idTrabajo;
        this.nombre = nombre;
        this.apellido = apellido;
        this.genero = genero;
        this.fechaNacimiento = fechaNacimiento;
        this.fechaAlta = fechaAlta;
        this.fechaBaja = fechaBaja;
        this.cualificacion = cualificacion;
        this.detallesAdicionales = detallesAdicionales;
    }

    public int getIdPersonal() { return idPersonal; }
    public int getIdTrabajo() { return idTrabajo; }
    public String getNombre() { return nombre; }
    public String getApellido() { return apellido; }
    public String getGenero() { return genero; }
    public LocalDateTime getFechaNacimiento() { return fechaNacimiento; }
    public LocalDateTime getFechaAlta() { return fechaAlta; }
    public LocalDateTime getFechaBaja() { return fechaBaja; }
    public String getCualificacion() { return cualificacion; }
    public String getDetallesAdicionales() { return detallesAdicionales; }
    public String getNombreTrabajo(){return nombreTrabajo;}

    public void setIdPersonal(int idTrabajo) { this.idTrabajo = idTrabajo; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public void setApellido(String apellido) { this.apellido = apellido; }
    public void setGenero(String genero) { this.genero = genero; }
    public void setFechaNacimiento(LocalDateTime fechaNacimiento) { this.fechaNacimiento = fechaNacimiento; }
    public void setFechaAlta(LocalDateTime fechaAlta) { this.fechaAlta = fechaAlta; }
    public void setFechaBaja(LocalDateTime fechaBaja) { this.fechaBaja = fechaBaja; }
    public void setCualificacion(String cualificacion) { this.cualificacion = cualificacion; }
    public void setDetallesAdicionales(String detallesAdicionales) { this.detallesAdicionales = detallesAdicionales; }
    public void setNombreTrabajo(String nombreTrabajo) { this.nombreTrabajo = nombreTrabajo;}

    @Override
    public String toString() { return  nombre + " " + apellido; }
}

