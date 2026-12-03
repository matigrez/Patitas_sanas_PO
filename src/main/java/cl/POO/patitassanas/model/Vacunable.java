package cl.POO.patitassanas.model;

public interface Vacunable {

    boolean isVacunable();
    void setVacunable(boolean vacuna);
    void aplicarVacuna(String nombreVacuna);
    String obtenerProximoControl();
}
