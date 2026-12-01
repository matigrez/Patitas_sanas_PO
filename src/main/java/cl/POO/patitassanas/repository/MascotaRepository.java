package cl.POO.patitassanas.repository;

import cl.POO.patitassanas.model.Mascota;
import java.util.ArrayList;
import java.util.List;

public class MascotaRepository {

    private static final List<Mascota> mascotas = new ArrayList<>();

    public void guardar(Mascota mascota) throws PersistenciaException {
        if (mascota == null) {
            throw new PersistenciaException("No puede estar vacio este recuadro.");
        }
        for (Mascota m : mascotas) {
            if (m.getCodigo().equalsIgnoreCase(mascota.getCodigo())) {
                throw new PersistenciaException("Ya existe una mascota con el código " + mascota.getCodigo());
            }
        }
        mascotas.add(mascota);
    }

    public void actualizar(Mascota mascota) throws PersistenciaException {
        if (mascota == null) {
            throw new PersistenciaException("No puede estar vacio este recuadro.");
        }
        for (int i = 0; i < mascotas.size(); i++) {
            if (mascotas.get(i).getCodigo().equalsIgnoreCase(mascota.getCodigo())) {
                mascotas.set(i, mascota);
                return;
            }
        }
        throw new PersistenciaException("No se encontró la mascota con código " + mascota.getCodigo());
    }

    public void eliminar(String codigo) throws PersistenciaException {
        boolean eliminado = mascotas.removeIf(m -> m.getCodigo().equalsIgnoreCase(codigo));
        if (!eliminado) {
            throw new PersistenciaException("No se encontró una mascota con el código " + codigo);
        }
    }

    public List<Mascota> obtenerTodos() throws PersistenciaException {
        return new ArrayList<>(mascotas);
    }
}

