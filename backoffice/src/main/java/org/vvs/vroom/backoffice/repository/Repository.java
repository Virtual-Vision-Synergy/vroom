package org.vvs.vroom.backoffice.repository;

import java.lang.reflect.Field;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

@SuppressWarnings({"unused", "SqlSourceToSinkFlow", "deprecation"})
public abstract class Repository<T> {

    private static final String URL      = "jdbc:postgresql://localhost:5432/vroom";
    private static final String USER     = "postgres";
    private static final String PASSWORD = "postgres";

    static {
        try {
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException e) {
            throw new ExceptionInInitializerError("PostgreSQL driver not found: " + e.getMessage());
        }
    }

    private final Class<T> entityClass;

    protected Repository(Class<T> entityClass) {
        this.entityClass = entityClass;
    }

    protected Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    protected String getTableName() {
        return entityClass.getSimpleName().toLowerCase();
    }

    public void save(T entity) {
        Field[] fields = entityClass.getDeclaredFields();

        StringBuilder columns = new StringBuilder();
        StringBuilder placeholders = new StringBuilder();

        for (int i = 0; i < fields.length; i++) {
            columns.append(fields[i].getName());
            placeholders.append("?");
            if (i < fields.length - 1) {
                columns.append(", ");
                placeholders.append(", ");
            }
        }

        String sql = "INSERT INTO " + getTableName() + " (" + columns + ") VALUES (" + placeholders + ")";
        try (Connection conn = getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            for (int i = 0; i < fields.length; i++) {
                fields[i].setAccessible(true);
                stmt.setObject(i + 1, fields[i].get(entity));
            }
            stmt.executeUpdate();

        } catch (SQLException | IllegalAccessException e) {
            throw new RuntimeException("Error during save: " + e.getMessage(), e);
        }
    }
    
    public void update(T entity) {
        Field[] fields = entityClass.getDeclaredFields();
        StringBuilder setClause = new StringBuilder();
        Field idField = null;
        for (Field field : fields) {
            if (field.getName().equalsIgnoreCase("id")) idField = field;
            else {
                if (!setClause.isEmpty()) setClause.append(", ");
                setClause.append(field.getName()).append(" = ?");
            }
        }
        if (idField == null) throw new RuntimeException("No 'id' field found in " + entityClass.getSimpleName());

        String sql = "UPDATE " + getTableName() + " SET " + setClause + " WHERE id = ?";
        try (Connection conn = getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            int index = 1;
            idField.setAccessible(true);
            for (Field field : fields) {
                if (!field.getName().equalsIgnoreCase("id")) {
                    field.setAccessible(true);
                    stmt.setObject(index++, field.get(entity));
                }
            }
            stmt.setObject(index, idField.get(entity));
            stmt.executeUpdate();

        } catch (SQLException | IllegalAccessException e) {
            throw new RuntimeException("Error during update: " + e.getMessage(), e);
        }
    }
    
    public List<T> findAll() {
        String sql = "SELECT * FROM " + getTableName();
        List<T> results = new ArrayList<>();

        try (Connection conn = getConnection(); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) results.add(mapRow(rs));

        } catch (SQLException | ReflectiveOperationException e) {
            throw new RuntimeException("Error during findAll: " + e.getMessage(), e);
        }

        return results;
    }
    
    public T findById(long id) {
        String sql = "SELECT * FROM " + getTableName() + " WHERE id = ?";

        try (Connection conn = getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, id);
            try (ResultSet rs = stmt.executeQuery()) { if (rs.next()) return mapRow(rs); }

        } catch (SQLException | ReflectiveOperationException e) {
            throw new RuntimeException("Error during findById: " + e.getMessage(), e);
        }

        return null;
    }
    
    public void deleteById(long id) {
        String sql = "DELETE FROM " + getTableName() + " WHERE id = ?";

        try (Connection conn = getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error during deleteById: " + e.getMessage(), e);
        }
    }
    
    private T mapRow(ResultSet rs) throws ReflectiveOperationException, SQLException {
        T instance = entityClass.newInstance();

        for (Field field : entityClass.getDeclaredFields()) {
            field.setAccessible(true);
            try {
                field.set(instance, rs.getObject(field.getName()));
            } catch (SQLException ignored) {}
        }

        return instance;
    }
}

