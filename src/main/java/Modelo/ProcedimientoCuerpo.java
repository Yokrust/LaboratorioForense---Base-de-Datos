package Modelo;

public class ProcedimientoCuerpo {
    private int idCuerpo;
    private int idProcedimiento;
    private int idPersonal;
    private String resultados;
    private String detallesAdicionales;

    public ProcedimientoCuerpo(int idCuerpo, int idProcedimiento, int idPersonal, String resultados, String detallesAdicionales) {
        this.idCuerpo = idCuerpo;
        this.idProcedimiento = idProcedimiento;
        this.idPersonal = idPersonal;
        this.resultados = resultados;
        this.detallesAdicionales = detallesAdicionales;
    }

    public int getIdCuerpo() {
        return idCuerpo;
    }

    public void setIdCuerpo(int idCuerpo) {
        this.idCuerpo = idCuerpo;
    }

    public int getIdProcedimiento() {
        return idProcedimiento;
    }

    public void setIdProcedimiento(int idProcedimiento) {
        this.idProcedimiento = idProcedimiento;
    }

    public int getIdPersonal() {
        return idPersonal;
    }

    public void setIdPersonal(int idPersonal) {
        this.idPersonal = idPersonal;
    }

    public String getResultados() {
        return resultados;
    }

    public void setResultados(String resultados) {
        this.resultados = resultados;
    }

    public String getDetallesAdicionales() {
        return detallesAdicionales;
    }

    public void setDetallesAdicionales(String detallesAdicionales) {
        this.detallesAdicionales = detallesAdicionales;
    }

    @Override
    public String toString() {
        return  "Cuerpo #" + idCuerpo + " - Procedimiento #" + idProcedimiento +
                " - Personal #" + idPersonal;
    }
}
