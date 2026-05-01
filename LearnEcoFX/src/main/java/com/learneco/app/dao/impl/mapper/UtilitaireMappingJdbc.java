package com.learneco.app.dao.impl.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;

public final class UtilitaireMappingJdbc {
    private UtilitaireMappingJdbc() {
    }

    public static boolean toBoolean(ResultSet rs, String colonne) throws SQLException {
        return rs.getInt(colonne) == 1;
    }

    public static Long nullableLong(ResultSet rs, String colonne) throws SQLException {
        long valeur = rs.getLong(colonne);
        return rs.wasNull() ? null : valeur;
    }

    public static LocalDateTime toDateTime(ResultSet rs, String colonne) throws SQLException {
        String valeur = rs.getString(colonne);
        if (valeur == null) {
            return null;
        }
        return LocalDateTime.parse(valeur.replace(" ", "T"));
    }
}
