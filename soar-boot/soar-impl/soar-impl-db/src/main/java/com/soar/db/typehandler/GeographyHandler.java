package com.soar.db.typehandler;

import org.apache.ibatis.type.BaseTypeHandler;
import org.apache.ibatis.type.JdbcType;
import org.apache.ibatis.type.MappedJdbcTypes;
import org.apache.ibatis.type.MappedTypes;
import org.postgresql.util.PGobject;

import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.Locale;

/**
 * PostGIS geography(Point, 4326) 与 Java String 的转换器。
 *
 * <p>Java 侧使用 WKT 文本，例如 {@code POINT(116.397128 39.916527)}。
 * 写入数据库时会补齐 {@code SRID=4326;} 并作为 PostgreSQL geography 类型传入。</p>
 */
@MappedTypes(String.class)
@MappedJdbcTypes(JdbcType.OTHER)
public class GeographyHandler extends BaseTypeHandler<String> {

    private static final String SRID_4326_PREFIX = "SRID=4326;";

    @Override
    public void setNonNullParameter(PreparedStatement ps, int i, String parameter, JdbcType jdbcType)
            throws SQLException {
        String normalized = normalize(parameter);
        if (normalized == null) {
            ps.setNull(i, Types.OTHER);
            return;
        }

        PGobject geography = new PGobject();
        geography.setType("geography");
        geography.setValue(normalized);
        ps.setObject(i, geography);
    }

    @Override
    public String getNullableResult(ResultSet rs, String columnName) throws SQLException {
        return readableValue(rs.getString(columnName));
    }

    @Override
    public String getNullableResult(ResultSet rs, int columnIndex) throws SQLException {
        return readableValue(rs.getString(columnIndex));
    }

    @Override
    public String getNullableResult(CallableStatement cs, int columnIndex) throws SQLException {
        return readableValue(cs.getString(columnIndex));
    }

    private static String normalize(String value) {
        if (value == null) {
            return null;
        }

        String text = value.trim();
        if (text.isEmpty()) {
            return null;
        }

        if (text.toUpperCase(Locale.ROOT).startsWith("SRID=")) {
            return text;
        }

        return SRID_4326_PREFIX + text;
    }

    private static String readableValue(String value) {
        if (value == null) {
            return null;
        }

        String text = value.trim();
        if (text.toUpperCase(Locale.ROOT).startsWith(SRID_4326_PREFIX)) {
            return text.substring(SRID_4326_PREFIX.length());
        }
        return text;
    }
}
