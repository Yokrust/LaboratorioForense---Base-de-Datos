package Modelo;

public class ProcedimientoEquipo {
    private int idProcedimiento;
    private int idEquipo;
    private int cantidadEquipo;

    public ProcedimientoEquipo(int idProcedimiento, int idEquipo, int cantidadEquipo){
        this.idProcedimiento = idProcedimiento;
        this.idEquipo = idEquipo;
        this.cantidadEquipo = cantidadEquipo;
    }

    public int getIdProcedimiento() {
        return idProcedimiento;
    }

    public int getIdEquipo() {
        return idEquipo;
    }

    public int getCantidadEquipo() {
        return cantidadEquipo;
    }

    public void setIdProcedimiento(int idProcedimiento) {
        this.idProcedimiento = idProcedimiento;
    }

    public void setIdEquipo(int idEquipo) {
        this.idEquipo = idEquipo;
    }

    public void setCantidadEquipo(int cantidadEquipo) {
        this.cantidadEquipo = cantidadEquipo;
    }

    @Override
    public String toString(){
        return "Procedimeinto #" + idEquipo + " - Equipo #" + idEquipo;
    }
}
