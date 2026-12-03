package cl.POO.patitassanas.repository;

import cl.POO.patitassanas.conexion.ConexionBD;
import cl.POO.patitassanas.model.Mascota;
import cl.POO.patitassanas.model.Tutor;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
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

    public Tutor buscarTutorPorRut(String rut) throws PersistenciaException {
        String sql = "SELECT rut, nombre, correo, numero FROM tutor WHERE rut = ?";

        try (Connection conn = ConexionBD.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, rut.trim());
            ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    return new Tutor(
                            rs.getString("rut"),
                            rs.getString("nombre"),
                            rs.getString("correo"),
                            rs.getString("numero")
                    );
                }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al buscar el tutor en la base de datos: " + e.getMessage());
        }

        return null;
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

