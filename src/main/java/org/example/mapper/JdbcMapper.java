package org.example.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

@FunctionalInterface
public interface JdbcMapper<T> {
    T map(ResultSet rs) throws SQLException;
}
