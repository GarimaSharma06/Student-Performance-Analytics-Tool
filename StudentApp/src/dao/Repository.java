package dao;

import java.sql.SQLException;
import java.util.List;

/**
 * GENERIC interface: T = kis type ka object, K = uski id ka type.
 * Kal ko Teacher ya Course add karna ho to yahi interface reuse hoga.
 */
public interface Repository<T, K> {

    void add(T item) throws SQLException;             // Create

    T findById(K id) throws SQLException;             // Read (ek)

    List<T> findAll() throws SQLException;            // Read (sab)

    boolean update(T item) throws SQLException;       // Update

    boolean delete(K id) throws SQLException;         // Delete
}
