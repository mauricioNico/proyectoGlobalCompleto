// persistencia/PersonaDAO.java
package persistencia;

import entidades.Persona;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface PersonaDAO {
    long insert(Persona p) throws SQLException;
    List<Persona> findAll() throws SQLException;

    // Opcionales, por si querés CRUD completo:
    Optional<Persona> findById(long id) throws SQLException;
    boolean update(long id, Persona p) throws SQLException;
    boolean delete(long id) throws SQLException;
}

