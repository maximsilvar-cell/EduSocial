package cl.duoc.equipo10.edusocial.dao;

import cl.duoc.equipo10.edusocial.conexion.ConexionBD;
import cl.duoc.equipo10.edusocial.model.Apoderado;
import cl.duoc.equipo10.edusocial.model.Matricula;
import cl.duoc.equipo10.edusocial.model.MatriculaPrivada;
import cl.duoc.equipo10.edusocial.model.MatriculaPublica;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class MatriculaDAOImpl implements MatriculaDAO {

    private static final String SQL_SELECCIONAR_TODOS =
            "SELECT m.id, t.descripcion AS tipo, m.codigo, m.nombre_estudiante, m.edad, m.nivel, m.estado, "
                    + "a.rut, a.nombre AS nombre_apoderado, a.telefono, "
                    + "m.beca_alimentacion, m.distancia, m.jornada, m.cuotas "
                    + "FROM matricula m "
                    + "JOIN tipo_matricula t ON t.id_tipo = m.id_tipo "
                    + "JOIN apoderado a ON a.rut = m.rut_apoderado "
                    + "ORDER BY m.id";

    private static final String SQL_INSERTAR =
            "INSERT INTO matricula (id_tipo, codigo, nombre_estudiante, edad, nivel, estado, rut_apoderado, "
                    + "beca_alimentacion, distancia, jornada, cuotas) "
                    + "VALUES ((SELECT id_tipo FROM tipo_matricula WHERE descripcion = ?), ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String SQL_ACTUALIZAR =
            "UPDATE matricula SET nombre_estudiante = ?, edad = ?, nivel = ?, estado = ?, rut_apoderado = ?, "
                    + "beca_alimentacion = ?, distancia = ?, jornada = ?, cuotas = ? "
                    + "WHERE id = ?";

    private static final String SQL_ELIMINAR =
            "DELETE FROM matricula WHERE id = ?";

    private static final String SQL_APODERADO_ACTUALIZAR =
            "UPDATE apoderado SET nombre = ?, telefono = ? WHERE rut = ?";

    private static final String SQL_APODERADO_INSERTAR =
            "INSERT INTO apoderado (rut, nombre, telefono) VALUES (?, ?, ?)";

    private static final String SQL_RUT_DE_MATRICULA =
            "SELECT rut_apoderado FROM matricula WHERE id = ?";

    private static final String SQL_APODERADO_ELIMINAR_HUERFANO =
            "DELETE FROM apoderado a WHERE a.rut = ? "
                    + "AND NOT EXISTS (SELECT 1 FROM matricula m WHERE m.rut_apoderado = a.rut)";

    // ----------------------------------------------------------------

    @Override
    public List<Matricula> obtenerTodos() throws PersistenciaException {
        List<Matricula> matriculas = new ArrayList<>();
        try (Connection con = conectar();
             PreparedStatement ps = con.prepareStatement(SQL_SELECCIONAR_TODOS);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Apoderado apoderado = new Apoderado(
                        rs.getString("rut"), rs.getString("nombre_apoderado"), rs.getString("telefono"));
                String tipo = rs.getString("tipo");
                String codigo = rs.getString("codigo");
                String nombre = rs.getString("nombre_estudiante");
                int edad = rs.getInt("edad");
                String nivel = rs.getString("nivel");

                Matricula matricula;
                if (MatriculaPublica.TIPO.equals(tipo)) {
                    matricula = new MatriculaPublica(codigo, nombre, edad, nivel, apoderado,
                            rs.getBoolean("beca_alimentacion"), rs.getDouble("distancia"));
                } else {
                    matricula = new MatriculaPrivada(codigo, nombre, edad, nivel, apoderado,
                            rs.getString("jornada"), rs.getInt("cuotas"));
                }
                matricula.setId(rs.getInt("id"));
                matricula.restaurarEstado(rs.getString("estado"));

                matriculas.add(matricula);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible obtener las matrículas desde la base de datos.", e);
        } catch (IllegalArgumentException e) {
            throw new PersistenciaException("Los datos almacenados no son válidos: " + e.getMessage(), e);
        }
        return matriculas;
    }

    // ----------------------------------------------------------------

    @Override
    public void insertar(Matricula matricula) throws PersistenciaException {
        try (Connection con = conectar()) {
            con.setAutoCommit(false);
            try {
                guardarApoderado(con, matricula.getApoderado());
                try (PreparedStatement ps = con.prepareStatement(SQL_INSERTAR)) {
                    ps.setString(1, matricula.getTipo());
                    ps.setString(2, matricula.getCodigo());
                    ps.setString(3, matricula.getNombreEstudiante());
                    ps.setInt(4, matricula.getEdad());
                    ps.setString(5, matricula.getNivel());
                    ps.setString(6, matricula.getEstado());
                    ps.setString(7, matricula.getApoderado().getRut());
                    asignarDatosPropios(ps, 8, matricula);
                    ps.executeUpdate();
                }
                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible registrar la matrícula " + matricula.getCodigo()
                    + " en la base de datos.", e);
        }
    }

    // ----------------------------------------------------------------

    @Override
    public void actualizar(Matricula matricula) throws PersistenciaException {
        int filasModificadas = 0;
        try (Connection con = conectar()) {
            con.setAutoCommit(false);
            try {
                guardarApoderado(con, matricula.getApoderado());
                try (PreparedStatement ps = con.prepareStatement(SQL_ACTUALIZAR)) {
                    ps.setString(1, matricula.getNombreEstudiante());
                    ps.setInt(2, matricula.getEdad());
                    ps.setString(3, matricula.getNivel());
                    ps.setString(4, matricula.getEstado());
                    ps.setString(5, matricula.getApoderado().getRut());
                    asignarDatosPropios(ps, 6, matricula);
                    ps.setInt(10, matricula.getId());
                    filasModificadas = ps.executeUpdate();
                }
                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible actualizar la matrícula " + matricula.getCodigo()
                    + " en la base de datos.", e);
        }
        if (filasModificadas == 0) {
            throw new PersistenciaException("No fue posible actualizar la matrícula " + matricula.getCodigo()
                    + ": ya no existe en la base de datos.");
        }
    }

    // ----------------------------------------------------------------

    @Override
    public void eliminar(int id) throws PersistenciaException {
        int filasEliminadas = 0;
        try (Connection con = conectar()) {
            con.setAutoCommit(false);
            try {
                String rut = null;
                try (PreparedStatement ps = con.prepareStatement(SQL_RUT_DE_MATRICULA)) {
                    ps.setInt(1, id);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            rut = rs.getString(1);
                        }
                    }
                }
                try (PreparedStatement ps = con.prepareStatement(SQL_ELIMINAR)) {
                    ps.setInt(1, id);
                    filasEliminadas = ps.executeUpdate();
                }
                if (filasEliminadas > 0 && rut != null) {
                    try (PreparedStatement ps = con.prepareStatement(SQL_APODERADO_ELIMINAR_HUERFANO)) {
                        ps.setString(1, rut);
                        ps.executeUpdate();
                    }
                }
                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible eliminar la matrícula con ID " + id
                    + " de la base de datos.", e);
        }
        if (filasEliminadas == 0) {
            throw new PersistenciaException("No fue posible eliminar la matrícula con ID " + id
                    + ": ya no existe en la base de datos.");
        }
    }

    // ----------------------------------------------------------------

    /** Obtiene una conexión mediante {@link ConexionBD}. */
    private Connection conectar() throws PersistenciaException {
        try {
            return ConexionBD.getConnection();
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible conectarse a la base de datos", e);
        }
    }

    /**
     * Actualiza el apoderado si ya existe; si no, lo inserta. Así, un mismo apoderado
     * puede tener varias matrículas sin duplicarse.
     */
    private void guardarApoderado(Connection con, Apoderado apoderado) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(SQL_APODERADO_ACTUALIZAR)) {
            ps.setString(1, apoderado.getNombre());
            ps.setString(2, apoderado.getTelefono());
            ps.setString(3, apoderado.getRut());
            if (ps.executeUpdate() > 0) {
                return;
            }
        }
        try (PreparedStatement ps = con.prepareStatement(SQL_APODERADO_INSERTAR)) {
            ps.setString(1, apoderado.getRut());
            ps.setString(2, apoderado.getNombre());
            ps.setString(3, apoderado.getTelefono());
            ps.executeUpdate();
        }
    }

    private void asignarDatosPropios(PreparedStatement ps, int posicion, Matricula matricula) throws SQLException {
        if (matricula instanceof MatriculaPublica publica) {
            ps.setBoolean(posicion, publica.isBecaAlimentacion());
            ps.setDouble(posicion + 1, publica.getDistancia());
            ps.setNull(posicion + 2, Types.VARCHAR);
            ps.setNull(posicion + 3, Types.INTEGER);
        } else if (matricula instanceof MatriculaPrivada privada) {
            ps.setNull(posicion, Types.INTEGER);
            ps.setNull(posicion + 1, Types.DOUBLE);
            ps.setString(posicion + 2, privada.getJornada());
            ps.setInt(posicion + 3, privada.getCuotas());
        }
    }
}
