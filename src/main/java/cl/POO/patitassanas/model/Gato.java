package cl.POO.patitassanas.model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

public class Gato extends Mascota {
    public static final String especie = "Gato";
    private static final int costoBase = 18000;
    private String estiloVida;
    private String pelaje;
    private boolean vacuna;

    public Gato(String codigo, String especie,String nombre, int meses, double peso, String estadoClinico, Tutor tutor, String estiloVida, String pelaje) {
        super(codigo,especie, nombre, meses, peso, estadoClinico,tutor);
        setEstiloVida(estiloVida);
        setPelaje(pelaje);
        this.vacuna = false;
    }

    public String getEstiloVida() {
        return estiloVida;
    }

    public void setEstiloVida(String estiloVida) {
        if(estiloVida == null || estiloVida.isEmpty()){
            throw new ValidacionException("El estilo de vida no debe ser nulo.");
        }
        this.estiloVida = estiloVida.trim();
    }

    public String getPelaje() {
        return pelaje;
    }

    public void setPelaje(String pelaje) {
        if(pelaje == null || pelaje.isEmpty()){
            throw new ValidacionException("El pelaje no debe ser nulo.");
        }
        this.pelaje = pelaje.trim();
    }
    @Override
    public int calcularPrecio(String estiloVida) {
        if (estiloVida.equals("Outdoor")){
            return costoBase + 4000;
        } else if (estiloVida.equals("Indoor")) {
            return costoBase;
        }else {
            throw new ValidacionException("Estilo de vida nulo.");
        }
    }
    @Override
    public int getCostoServicio() {
        return calcularPrecio(getEstiloVida());
    }

    @Override
    public boolean isVacunable() {
        return vacuna;
    }

    @Override
    public void setVacunable(boolean vacuna) {
        this.vacuna = vacuna;
    }

    @Override
    public void aplicarVacuna(String nombreVacuna) {
        if (nombreVacuna == null || nombreVacuna.isBlank()){
            throw new ValidacionException("El nombre de la vacuna no debe ser nulo.");
        }
        getVacunas().add(nombreVacuna.trim());
    }
    public String obtenerProximoControl(){
        return LocalDate.now().plusMonths(6).toString();
    }
}

