package cl.POO.patitassanas.repository;

import cl.POO.patitassanas.conexion.ConexionBD;
import cl.POO.patitassanas.model.Gato;
import cl.POO.patitassanas.model.Mascota;
import cl.POO.patitassanas.model.Perro;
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
        String sqlTutor = "INSERT INTO tutor (rut, nombre, correo, numero) VALUES (?, ?, ?, ?) " +
                "ON DUPLICATE KEY UPDATE nombre = VALUES(nombre), correo = VALUES(correo), numero = VALUES(numero)";

        String sqlMascota = "INSERT INTO mascota (codigo, rut_tutor, especie, nombre, meses, peso, estado_clinico, es_vacunable) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        String sqlPerro = "INSERT INTO perro (codigo, tamano, adiestramiento) VALUES (?, ?, ?)";
        String sqlGato  = "INSERT INTO gato (codigo, estilo_vida, pelaje) VALUES (?, ?, ?)";
        String sqlVacuna = "INSERT INTO vacuna (codigo_mascota, nombre_vacuna) VALUES (?, ?)";

        Connection conn = null;
        try {
            conn = ConexionBD.conectar();
            conn.setAutoCommit(false);

            // 1. Guardar o actualizar Tutor
            Tutor tutor = mascota.getTutor();
            try (PreparedStatement psTutor = conn.prepareStatement(sqlTutor)) {
                psTutor.setString(1, tutor.getRut());
                psTutor.setString(2, tutor.getNombre());
                psTutor.setString(3, tutor.getCorreo());
                psTutor.setString(4, tutor.getNumero());
                psTutor.executeUpdate();
            }

            // 2. Guardar Mascota
            try (PreparedStatement psMascota = conn.prepareStatement(sqlMascota)) {
                psMascota.setString(1, mascota.getCodigo());
                psMascota.setString(2, tutor.getRut());
                psMascota.setString(3, mascota.getEspecie());
                psMascota.setString(4, mascota.getNombre());
                psMascota.setInt(5, mascota.getMeses());
                psMascota.setDouble(6, mascota.getPeso());
                psMascota.setString(7, mascota.getEstadoClinico());
                psMascota.setBoolean(8, mascota.isVacunable());
                psMascota.executeUpdate();
            }

            
            if (mascota instanceof Perro perro) {
                try (PreparedStatement psPerro = conn.prepareStatement(sqlPerro)) {
                    psPerro.setString(1, perro.getCodigo());
                    psPerro.setString(2, perro.getTamano());
                    psPerro.setString(3, perro.getAdiestramiento());
                    psPerro.executeUpdate();
                }
            } else if (mascota instanceof Gato gato) {
                try (PreparedStatement psGato = conn.prepareStatement(sqlGato)) {
                    psGato.setString(1, gato.getCodigo());
                    psGato.setString(2, gato.getEstiloVida());
                    psGato.setString(3, gato.getPelaje());
                    psGato.executeUpdate();
                }
            }

            if (mascota.isVacunable() && mascota.getVacunas() != null) {
                try (PreparedStatement psVacuna = conn.prepareStatement(sqlVacuna)) {
                    for (String vacuna : mascota.getVacunas()) {
                        psVacuna.setString(1, mascota.getCodigo());
                        psVacuna.setString(2, vacuna);
                        psVacuna.addBatch();
                    }
                    psVacuna.executeBatch();
                }
            }

            conn.commit();

        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    throw new PersistenciaException("Error al revertir la transacción: " + ex.getMessage());
                }
            }

            if (e.getErrorCode() == 1062) {
                throw new PersistenciaException("Ya existe una mascota registrada con el código: " + mascota.getCodigo());
            }
            throw new PersistenciaException("Error al guardar en la base de datos: " + e.getMessage());
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException ignored) {}
            }
        }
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
        List<Mascota> lista = new ArrayList<>();

        String sql = """
        SELECT m.codigo, m.especie, m.nombre AS nombre_mascota, m.meses, m.peso, 
               m.estado_clinico, m.es_vacunable,
               t.rut, t.nombre AS nombre_tutor, t.correo, t.numero,
               p.tamano, p.adiestramiento,
               g.estilo_vida, g.pelaje
        FROM mascota m
        INNER JOIN tutor t ON m.rut_tutor = t.rut
        LEFT JOIN perro p ON m.codigo = p.codigo
        LEFT JOIN gato g ON m.codigo = g.codigo
    """;

        try (Connection conn = ConexionBD.conectar(); 
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                // 1. Reconstruir el Tutor
                Tutor tutor = new Tutor(
                        rs.getString("rut"),
                        rs.getString("nombre_tutor"),
                        rs.getString("correo"),
                        rs.getString("numero")
                );

                String codigo = rs.getString("codigo");
                String especie = rs.getString("especie");
                String nombreMascota = rs.getString("nombre_mascota");
                int meses = rs.getInt("meses");
                double peso = rs.getDouble("peso");
                String estado = rs.getString("estado_clinico");
                boolean esVacunable = rs.getBoolean("es_vacunable");

                Mascota mascota = null;

                // 2. Instanciar Perro o Gato según la especie
                if ("Perro".equalsIgnoreCase(especie)) {
                    mascota = new Perro(
                            codigo, especie, nombreMascota, meses, peso, estado, tutor,
                            rs.getString("tamano"),
                            rs.getString("adiestramiento")
                    );
                } else if ("Gato".equalsIgnoreCase(especie)) {
                    mascota = new Gato(
                            codigo, especie, nombreMascota, meses, peso, estado, tutor,
                            rs.getString("pelaje"),
                            rs.getString("estilo_vida")
                    );
                }

                if (mascota != null) {
                    mascota.setVacunable(esVacunable);
                    lista.add(mascota);
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al listar las mascotas: " + e.getMessage());
        }

        return lista;
    }
}

