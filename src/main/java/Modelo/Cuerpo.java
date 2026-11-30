package Modelo;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Cuerpo {
    private final int idCuerpo;
    private int idEstado;
    private boolean autopsiaRealizada;
    private LocalDateTime fechaLlegada;
    private LocalDateTime fechaDimision;
    private LocalDateTime fechaEstimadaDefuncion;
    private String genero;
    private BigDecimal peso;
    private BigDecimal altura;
    private String descripcionFisica;
    private String causaMuerte;
    private String origenCuerpo;
    private String diagnostico;
    private String detallesAdicionales;
    private String nombreEstado;

    public Cuerpo(int idCuerpo, int idEstado, boolean autopsiaRealizada,
                  LocalDateTime fechaLlegada, LocalDateTime fechaDimision,
                  LocalDateTime fechaEstimadaDefuncion, String genero,
                  BigDecimal peso, BigDecimal altura, String descripcionFisica,
                  String causaMuerte, String origenCuerpo, String diagnostico,
                  String detallesAdicionales) {
        this.idCuerpo = idCuerpo;
        this.idEstado = idEstado;
        this.autopsiaRealizada = autopsiaRealizada;
        this.fechaLlegada = fechaLlegada;
        this.fechaDimision = fechaDimision;
        this.fechaEstimadaDefuncion = fechaEstimadaDefuncion;
        this.genero = genero;
        this.peso = peso;
        this.altura = altura;
        this.descripcionFisica = descripcionFisica;
        this.causaMuerte = causaMuerte;
        this.origenCuerpo = origenCuerpo;
        this.diagnostico = diagnostico;
        this.detallesAdicionales = detallesAdicionales;
    }

    public int getIdCuerpo() {
        return idCuerpo;
    }
    public int getIdEstado() {
        return idEstado;
    }
    public boolean isAutopsiaRealizada() {
        return autopsiaRealizada;
    }
    public LocalDateTime getFechaLlegada() {
        return fechaLlegada;
    }
    public LocalDateTime getFechaDimision() {
        return fechaDimision;
    }
    public LocalDateTime getFechaEstimadaDefuncion() {
        return fechaEstimadaDefuncion;
    }
    public String getGenero() {
        return genero;
    }
    public BigDecimal getPeso() {
        return peso;
    }
    public BigDecimal getAltura() {
        return altura;
    }
    public String getDescripcionFisica() {
        return descripcionFisica;
    }
    public String getCausaMuerte() {
        return causaMuerte;
    }
    public String getOrigenCuerpo() {
        return origenCuerpo;
    }
    public String getDiagnostico() {
        return diagnostico;
    }
    public String getDetallesAdicionales() {
        return detallesAdicionales;
    }
    public String getNombreEstado() {
        return nombreEstado;
    }

    public void setIdEstado(int idEstado) {
        this.idEstado = idEstado;
    }

    public void setAutopsiaRealizada(boolean autopsiaRealizada) {
        this.autopsiaRealizada = autopsiaRealizada;
    }

    public void setFechaLlegada(LocalDateTime fechaLlegada) {
        this.fechaLlegada = fechaLlegada;
    }

    public void setFechaDimision(LocalDateTime fechaDimision) {
        this.fechaDimision = fechaDimision;
    }

    public void setFechaEstimadaDefuncion(LocalDateTime fechaEstimadaDefuncion) {
        this.fechaEstimadaDefuncion = fechaEstimadaDefuncion;
    }

    public void setGenero(String genero) {
        this.genero = genero;
    }

    public void setPeso(BigDecimal peso) {
        this.peso = peso;
    }

    public void setAltura(BigDecimal altura) {
        this.altura = altura;
    }

    public void setDescripcionFisica(String descripcionFisica) {
        this.descripcionFisica = descripcionFisica;
    }

    public void setCausaMuerte(String causaMuerte) {
        this.causaMuerte = causaMuerte;
    }

    public void setOrigenCuerpo(String origenCuerpo) {
        this.origenCuerpo = origenCuerpo;
    }

    public void setDiagnostico(String diagnostico) {
        this.diagnostico = diagnostico;
    }

    public void setDetallesAdicionales(String detallesAdicionales) {
        this.detallesAdicionales = detallesAdicionales;
    }

    public void setNombreEstado(String nombreEstado) {
        this.nombreEstado = nombreEstado;
    }

    @Override
    public String toString() {
        return "Cuerpo #" + idCuerpo;
    }
}
