// persistencia/PersonaDAOImpl.java
package persistencia;

import entidades.*;
import infraestructura.ConnectionFactory;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class PersonaDAOImpl implements PersonaDAO {

    @Override
    public long insert(Persona p) throws SQLException {
        final String sql = """
            INSERT INTO personas
              (tipo, nombre, apellido, doc_tipo, doc_numero, edad, fecha_cargo, sueldo, carrera)
            VALUES (?,?,?,?,?,?,?,?,?)
            """;

        try (Connection cx = ConnectionFactory.get();
             PreparedStatement ps = cx.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            String tipo = tipoDe(p);
            ps.setString(1, tipo);
            ps.setString(2, p.getNombre());
            ps.setString(3, p.getApellido());
            ps.setString(4, p.getDni().getTipoDocumento());
            ps.setInt(5, p.getDni().getNumeroDocumento());
            ps.setInt(6, p.getEdad());

            java.sql.Date fechaCargo = null;
            java.math.BigDecimal sueldo = null;
            String carrera = null;

            if (p instanceof Director d) {
                // CAMBIO: usamos getFechaCargo()
                LocalDate fc = d.getFechaCargo();
                if (fc != null) fechaCargo = Date.valueOf(fc);
                sueldo = java.math.BigDecimal.valueOf(d.getSueldo());
                carrera = d.getCarrera();
            } else if (p instanceof Profesor pr) {
                LocalDate fc = pr.getFechaCargo();
                if (fc != null) fechaCargo = Date.valueOf(fc);
                sueldo = java.math.BigDecimal.valueOf(pr.getSueldo());
            } else if (p instanceof Administrativo a) {
                LocalDate fc = a.getFechaCargo();
                if (fc != null) fechaCargo = Date.valueOf(fc);
                sueldo = java.math.BigDecimal.valueOf(a.getSueldo());
            }

            if (fechaCargo == null) ps.setNull(7, Types.DATE); else ps.setDate(7, fechaCargo);
            if (sueldo == null)     ps.setNull(8, Types.DECIMAL); else ps.setBigDecimal(8, sueldo);
            if (carrera == null)    ps.setNull(9, Types.VARCHAR); else ps.setString(9, carrera);

            ps.executeUpdate();

            long personaId = -1L;
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) personaId = rs.getLong(1);
            }

            // Relaciones N–M: Alumno y Profesor con cursos
            if (personaId > 0) {
                if (p instanceof Alumno al) {
                    upsertNombresYRelacion(cx, "cursos", "persona_curso", "curso_id", personaId, al.getCursos());
                } else if (p instanceof Profesor pr) {
                    upsertNombresYRelacion(cx, "cursos", "persona_curso", "curso_id", personaId, pr.getCursos());
                }
            }

            return personaId;
        }
    }

    @Override
    public List<Persona> findAll() throws SQLException {
        final String sql = "SELECT * FROM personas";

        try (Connection cx = ConnectionFactory.get();
             PreparedStatement ps = cx.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            List<Persona> out = new ArrayList<>();

            while (rs.next()) {
                long id = rs.getLong("id");
                String tipo = rs.getString("tipo");
                String nombre = rs.getString("nombre");
                String apellido = rs.getString("apellido");
                String docTipo = rs.getString("doc_tipo");
                int docNum = rs.getInt("doc_numero");
                int edad = rs.getInt("edad");
                Date fc = rs.getDate("fecha_cargo");
                LocalDate fecha = (fc != null) ? fc.toLocalDate() : null;
                float sueldo = (rs.getBigDecimal("sueldo") != null) ? rs.getBigDecimal("sueldo").floatValue() : 0f;
                String carrera = rs.getString("carrera");

                Dni dni = new Dni(docTipo, docNum);

                switch (tipo) {
                    case "ALUMNO" -> {
                        String[] cursos = obtenerAsociados(cx, id, "persona_curso", "curso_id", "cursos");
                        out.add(new Alumno(nombre, apellido, dni, edad, cursos));
                    }
                    case "PROFESOR" -> {
                        String[] cursos = obtenerAsociados(cx, id, "persona_curso", "curso_id", "cursos");
                        out.add(new Profesor(nombre, apellido, dni, edad, fecha, sueldo, cursos));
                    }
                    case "DIRECTOR" -> {
                        out.add(new Director(nombre, apellido, dni, edad, fecha, sueldo, carrera));
                    }
                    case "ADMINISTRATIVO" -> {
                        out.add(new Administrativo(nombre, apellido, dni, edad, fecha, sueldo));
                    }
                    default -> {
                        // Tipo desconocido: ignorar o lanzar excepción
                    }
                }
            }
            return out;
        }
    }

    @Override
    public Optional<Persona> findById(long id) throws SQLException {
        final String sql = "SELECT * FROM personas WHERE id = ?";

        try (Connection cx = ConnectionFactory.get();
             PreparedStatement ps = cx.prepareStatement(sql)) {

            ps.setLong(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return Optional.empty();

                String tipo = rs.getString("tipo");
                String nombre = rs.getString("nombre");
                String apellido = rs.getString("apellido");
                String docTipo = rs.getString("doc_tipo");
                int docNum = rs.getInt("doc_numero");
                int edad = rs.getInt("edad");
                Date fc = rs.getDate("fecha_cargo");
                LocalDate fecha = (fc != null) ? fc.toLocalDate() : null;
                float sueldo = (rs.getBigDecimal("sueldo") != null) ? rs.getBigDecimal("sueldo").floatValue() : 0f;
                String carrera = rs.getString("carrera");

                Dni dni = new Dni(docTipo, docNum);

                return switch (tipo) {
                    case "ALUMNO" -> {
                        String[] cursos = obtenerAsociados(cx, id, "persona_curso", "curso_id", "cursos");
                        yield Optional.of(new Alumno(nombre, apellido, dni, edad, cursos));
                    }
                    case "PROFESOR" -> {
                        String[] cursos = obtenerAsociados(cx, id, "persona_curso", "curso_id", "cursos");
                        yield Optional.of(new Profesor(nombre, apellido, dni, edad, fecha, sueldo, cursos));
                    }
                    case "DIRECTOR" -> {
                        yield Optional.of(new Director(nombre, apellido, dni, edad, fecha, sueldo, carrera));
                    }
                    case "ADMINISTRATIVO" -> Optional.of(new Administrativo(nombre, apellido, dni, edad, fecha, sueldo));
                    default -> Optional.empty();
                };
            }
        }
    }

    @Override
    public boolean update(long id, Persona p) throws SQLException {
        final String sql = """
            UPDATE personas
               SET tipo=?, nombre=?, apellido=?, doc_tipo=?, doc_numero=?, edad=?, fecha_cargo=?, sueldo=?, carrera=?
             WHERE id=?
            """;

        try (Connection cx = ConnectionFactory.get();
             PreparedStatement ps = cx.prepareStatement(sql)) {

            String tipo = tipoDe(p);
            ps.setString(1, tipo);
            ps.setString(2, p.getNombre());
            ps.setString(3, p.getApellido());
            ps.setString(4, p.getDni().getTipoDocumento());
            ps.setInt(5, p.getDni().getNumeroDocumento());
            ps.setInt(6, p.getEdad());

            java.sql.Date fechaCargo = null;
            java.math.BigDecimal sueldo = null;
            String carrera = null;

            if (p instanceof Director d) {
                LocalDate fc = d.getFechaCargo(); // CAMBIO
                if (fc != null) fechaCargo = Date.valueOf(fc);
                sueldo = java.math.BigDecimal.valueOf(d.getSueldo());
                carrera = d.getCarrera();
            } else if (p instanceof Profesor pr) {
                LocalDate fc = pr.getFechaCargo(); // CAMBIO
                if (fc != null) fechaCargo = Date.valueOf(fc);
                sueldo = java.math.BigDecimal.valueOf(pr.getSueldo());
            } else if (p instanceof Administrativo a) {
                LocalDate fc = a.getFechaCargo(); // CAMBIO
                if (fc != null) fechaCargo = Date.valueOf(fc);
                sueldo = java.math.BigDecimal.valueOf(a.getSueldo());
            }

            if (fechaCargo == null) ps.setNull(7, Types.DATE); else ps.setDate(7, fechaCargo);
            if (sueldo == null)     ps.setNull(8, Types.DECIMAL); else ps.setBigDecimal(8, sueldo);
            if (carrera == null)    ps.setNull(9, Types.VARCHAR); else ps.setString(9, carrera);
            ps.setLong(10, id);

            int rows = ps.executeUpdate();

            // Si necesitás actualizar cursos asociados, podés limpiar e insertar de nuevo:
            // try (PreparedStatement del = cx.prepareStatement("DELETE FROM persona_curso WHERE persona_id=?")) { del.setLong(1,id); del.executeUpdate(); }
            // upsertNombresYRelacion(cx, "cursos", "persona_curso", "curso_id", id, ...);

            return rows > 0;
        }
    }

    @Override
    public boolean delete(long id) throws SQLException {
        final String sql = "DELETE FROM personas WHERE id = ?";
        try (Connection cx = ConnectionFactory.get();
             PreparedStatement ps = cx.prepareStatement(sql)) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    // ----------------- helpers -----------------

    private static String tipoDe(Persona p) {
        if (p instanceof Alumno)         return "ALUMNO";
        if (p instanceof Director)       return "DIRECTOR";
        if (p instanceof Profesor)       return "PROFESOR";
        if (p instanceof Administrativo) return "ADMINISTRATIVO";
        throw new IllegalArgumentException("Tipo no soportado: " + p.getClass());
    }

    private static void upsertNombresYRelacion(Connection cx,
                                               String catalogo,
                                               String relTable,
                                               String relFkName,
                                               long personaId,
                                               String[] nombres) throws SQLException {
        if (nombres == null) return;

        final String insCatalogo = "INSERT INTO " + catalogo + " (nombre) VALUES (?) "
                                  + "ON DUPLICATE KEY UPDATE nombre=VALUES(nombre)";
        final String selId       = "SELECT id FROM " + catalogo + " WHERE nombre=?";
        final String insRel      = "INSERT IGNORE INTO " + relTable + " (persona_id, " + relFkName + ") VALUES (?,?)";

        for (String n : nombres) {
            if (n == null || n.isBlank()) continue;

            long id;
            try (PreparedStatement ps1 = cx.prepareStatement(insCatalogo)) {
                ps1.setString(1, n.trim());
                ps1.executeUpdate();
            }
            try (PreparedStatement ps2 = cx.prepareStatement(selId)) {
                ps2.setString(1, n.trim());
                try (ResultSet rs = ps2.executeQuery()) { rs.next(); id = rs.getLong(1); }
            }
            try (PreparedStatement ps3 = cx.prepareStatement(insRel)) {
                ps3.setLong(1, personaId);
                ps3.setLong(2, id);
                ps3.executeUpdate();
            }
        }
    }

    private static String[] obtenerAsociados(Connection cx,
                                             long personaId,
                                             String relTable,
                                             String relFkName,
                                             String catalogo) throws SQLException {
        final String sql = "SELECT c.nombre FROM " + relTable + " r " +
                           "JOIN " + catalogo + " c ON c.id = r." + relFkName + " " +
                           "WHERE r.persona_id=? ORDER BY c.nombre";

        List<String> nombres = new ArrayList<>();
        try (PreparedStatement ps = cx.prepareStatement(sql)) {
            ps.setLong(1, personaId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) nombres.add(rs.getString(1));
            }
        }
        return nombres.toArray(new String[0]);
    }
}
