package cl.POO.patitassanas.model;

import java.util.ArrayList;
import java.util.List;

public abstract class Mascota implements Vacunable {
    public static final List<String> ESTADO_VALIDOS = List.of("Ingresado","En consulta","En observacion","Alta medica");


    private String codigo;
    private String especie;
    private String nombre;
    private int meses;
    private double peso;
    private String estadoClinico;
    private ArrayList<String> vacunas;
    private Tutor tutor;

    public Mascota(String codigo, String especie, String nombre, int meses, double peso, String estadoClinico, Tutor tutor) {
        setCodigo(codigo);
        setEspecie(especie);
        setNombre(nombre);
        setMeses(meses);
        setPeso(peso);
        setEstadoClinico(estadoClinico);
        this.vacunas = new ArrayList<>();
        setTutor(tutor);
    }

    public String getEspecie() {
        return especie;
    }

    public void setEspecie(String especie) {
        if (especie == null || especie.isEmpty()) {
            throw new ValidacionException("La especie no debe ser nulo.");
        }
        this.especie = especie.trim();
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            throw new ValidacionException("El codigo no puede ser nulo.");
        }
        String cod = codigo.trim().toUpperCase();
        if (!cod.matches("^VET-\\d{4}[A-Z]$")){
            throw new ValidacionException("Formato de codigo no valido. Debe ser VET -0000X");
        }
        this.codigo = cod;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.isEmpty()) {
            throw new ValidacionException("El nombre no debe estar vacio.");
        }
        this.nombre = nombre.trim();
    }

    public int getMeses() {
        return meses;
    }

    public void setMeses(int meses) {
        if (meses < 0 || meses > 360) {
            throw new ValidacionException("Meses deben estar entre 0 y 360");
        }
        this.meses = meses;
    }

    public double getPeso() {
        return peso;
    }

    public void setPeso(double peso) {
        if (peso < 0 || peso > 100) {
            throw new ValidacionException("El peso debe estar entre 0 y 100");
        }
        this.peso = peso;
    }

    public String getEstadoClinico() {
        return estadoClinico;
    }

    public void setEstadoClinico(String estadoClinico) {
        if (estadoClinico == null || estadoClinico.isBlank() || !ESTADO_VALIDOS.contains(estadoClinico)) {
            throw new IllegalArgumentException("El estado clinico no debe estar vacio.");
        }
        String estado = estadoClinico.trim();
        if(!List.of("Ingresado","En consulta","En observacion","Alta medica").contains(estado)){
            throw new ValidacionException("La estado no debe estar vacio.");
        }
        this.estadoClinico = estadoClinico;
    }

    public void setTutor(Tutor tutor) {
        if (tutor == null) {
            throw new ValidacionException("Tutor no puede ser nulo.");
        }
        this.tutor = tutor;
    }

    public Tutor getTutor() {
        return tutor;
    }

    public String getTutorNombre() {
        return tutor != null ? tutor.getNombre() : "";
    }

    public ArrayList<String> getVacunas() {
        return vacunas;
    }
    public abstract int calcularPrecio(String condicional);
    public abstract int getCostoServicio();
}


