package com.learneco.app.dao.impl.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;

public final class JdbcMapperUtil {
    private JdbcMapperUtil() {
    }

    public static boolean toBoolean(ResultSet rs, String column) throws SQLException {
        return rs.getInt(column) == 1;
    }

    public static Long nullableLong(ResultSet rs, String column) throws SQLException {
        long value = rs.getLong(column);
        return rs.wasNull() ? null : value;
    }

    public static LocalDateTime toDateTime(ResultSet rs, String column) throws SQLException {
        String value = rs.getString(column);
        if (value == null) {
            return null;
        }
        return LocalDateTime.parse(value.replace(" ", "T"));
    }
}
