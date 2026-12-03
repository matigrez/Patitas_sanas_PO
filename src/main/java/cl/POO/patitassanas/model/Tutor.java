package cl.POO.patitassanas.model;

import java.util.ArrayList;
import java.util.List;

public class Tutor {
    private String rut;
    private String nombre;
    private String correo;
    private String numero;
    private List<Mascota> mascotas;

    public Tutor(String rut, String nombre, String correo, String numero) {
        setRut(rut);
        setNombre(nombre);
        setCorreo(correo);
        setNumero(numero);
        this.mascotas = new ArrayList<>();
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        if(rut == null || rut.isBlank()){
            throw new ValidacionException("Rut invalido. Debe ser formato: 12345678-9");
        }
        String limpio = rut.trim().toUpperCase();
        if (!validarRutChileno(limpio)){
            throw new ValidacionException("Rut invalido. Debe ser formato: 12345678-9");
        }
        this.rut = limpio;
    }
    private boolean validarRutChileno(String rut){
        String r = rut.replace(".","").replace("-","");
        if (r.length() < 8 || r.length() > 9) return false;
        try {
            int cuerpo =  Integer.parseInt(r.substring(0, r.length()-1));
            char dvIngresado = r.charAt(r.length()-1);
            int m = 0, s = 1;
            for (; cuerpo != 0; cuerpo /= 10){
                s = (s + cuerpo % 10 *(9 - m++ %6)) % 11;
            }
            char dvCalculado = (char)(s !=0?s+47:75);
            return (dvIngresado == dvCalculado);
        } catch (NumberFormatException e){
            return false;
        }
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if(nombre == null || nombre.isEmpty()){
            throw new ValidacionException("El nombre no debe ser nulo.");
        }
        this.nombre = nombre.trim();
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        if(correo == null || correo.isBlank()){
            throw new ValidacionException("El correo no debe ser nulo.");
        }
        String c = correo.trim();
        if (!c.matches("^[\\\\w.-]+@[\\\\w.-]+\\\\.[a-zA-Z]{2,}$")) {
            throw new ValidacionException("El corre es invalido.");
        }
        this.correo = c;
    }

    public String getNumero() {
        return numero;
    }

    public void setNumero(String numero) {
        if(numero == null || numero.isBlank()){
            throw new ValidacionException("El numero no debe ser nulo.");
        }
        String tel = numero.trim();
        if (!tel.matches("^\\\\d{9}$")) {
            throw new ValidacionException("El numero debe tener 9 digitos.");
        }
        this.numero = tel;
    }

    public List<Mascota> getMascotas() {
        return mascotas;
    }

    public void setMascotas(List<Mascota> mascotas) {
        this.mascotas = mascotas;
    }

    public void agregarMascotas(Mascota mascota){
        if (mascota == null){
            throw new ValidacionException("El mascota no debe ser nulo.");
        }
        boolean yaexiste = mascotas.stream().anyMatch(m -> m.getCodigo().equalsIgnoreCase(mascota.getCodigo()));
        if (!yaexiste && mascotas.size() < 4){
            throw new ValidacionException("el tutor alcanz el maximo de mascotas");
        }
        if (!yaexiste)
            mascotas.add(mascota);
    }
}





