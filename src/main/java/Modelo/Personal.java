package Modelo;

import java.time.LocalDate;

public class Personal {
    private final int idPersonal;
    private int idTrabajo;
    private String nombre;
    private String apellido;
    private String genero;
    private LocalDate fechaNacimiento;
    private LocalDate fechaAlta;
    private LocalDate fechaBaja;
    private String cualificacion;
    private String detallesAdicionales;

    public Personal(int idPersonal, int idTrabajo, String nombre, String apellido, String genero
    ,LocalDate fechaNacimiento, LocalDate fechaAlta, LocalDate fechaBaja
                    ,String cualificacion, String detallesAdiciones) {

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
    public LocalDate getFechaNacimiento() { return fechaNacimiento; }
    public LocalDate getFechaAlta() { return fechaAlta; }
    public LocalDate getFechaBaja() { return fechaBaja; }
    public String getCualificacion() { return cualificacion; }
    public String getDetallesAdicionales() { return detallesAdicionales; }

    public void setIdPersonal(int idTrabajo) { this.idTrabajo = idTrabajo; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public void setApellido(String apellido) { this.apellido = apellido; }
    public void setGenero(String genero) { this.genero = genero; }
    public void setFechaNacimiento(LocalDate fechaNacimiento) { this.fechaNacimiento = fechaNacimiento; }
    public void setFechaAlta(LocalDate fechaAlta) { this.fechaAlta = fechaAlta; }
    public void setFechaBaja(LocalDate fechaBaja) { this.fechaBaja = fechaBaja; }
    public void setCualificacion(String cualificacion) { this.cualificacion = cualificacion; }
    public void setDetallesAdicionales(String detallesAdicionales) { this.detallesAdicionales = detallesAdicionales; }

    @Override
    public String toString() { return  nombre + " " + apellido; }
}

