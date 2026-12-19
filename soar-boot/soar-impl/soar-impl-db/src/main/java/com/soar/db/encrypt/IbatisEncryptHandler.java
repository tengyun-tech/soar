package com.soar.db.encrypt;

import com.soar.crypto.cipher.SM4Util;
import org.apache.ibatis.type.JdbcType;
import org.apache.ibatis.type.StringTypeHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class IbatisEncryptHandler extends StringTypeHandler {
    private static final Logger log = LoggerFactory.getLogger(IbatisEncryptHandler.class);
    public static byte[] key = null;

    @Override
    public void setNonNullParameter(PreparedStatement preparedStatement, int columnIndex, String parameter, JdbcType jdbcType) throws SQLException {
        preparedStatement.setString(columnIndex, key == null ? parameter : SM4Util.encode(parameter, key));
    }

    @Override
    public String getNullableResult(ResultSet resultSet, String columnName) throws SQLException {
        String columnValue = resultSet.getString(columnName);
        if (key == null) {
            return columnValue;
        }
        try {
            return SM4Util.decode(columnValue, key);
        } catch (Exception e) {
            log.warn("内容无法解密，内容=" + columnValue);
            return columnValue;
        }
    }

    @Override
    public String getNullableResult(ResultSet resultSet, int columnIndex) throws SQLException {
        String columnValue = resultSet.getString(columnIndex);
        if (key == null) {
            return columnValue;
        }
        try {
            return SM4Util.decode(columnValue, key);
        } catch (Exception e) {
            log.warn("内容无法解密，内容=" + columnValue);
            return columnValue;
        }
    }

    @Override
    public String getNullableResult(CallableStatement callableStatement, int columnIndex) throws SQLException {
        String columnValue = callableStatement.getString(columnIndex);
        if (key == null) {
            return columnValue;
        }
        try {
            return SM4Util.decode(columnValue, key);
        } catch (Exception e) {
            log.warn("内容无法解密，内容=" + columnValue);
            return columnValue;
        }
    }
}
