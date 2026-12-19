package com.soar.db.typehandler;

import org.apache.ibatis.type.JdbcType;
import org.junit.jupiter.api.Test;
import org.postgresql.util.PGobject;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Types;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class GeographyHandlerTest {

    private final GeographyHandler handler = new GeographyHandler();

    @Test
    void setNonNullParameterAddsSridForPlainWkt() throws Exception {
        PreparedStatement ps = mock(PreparedStatement.class);

        handler.setNonNullParameter(ps, 1, "POINT(120.1551 30.2741)", JdbcType.OTHER);

        verify(ps).setObject(eq(1), org.mockito.ArgumentMatchers.argThat(value -> {
            PGobject geography = (PGobject) value;
            return "geography".equals(geography.getType())
                    && "SRID=4326;POINT(120.1551 30.2741)".equals(geography.getValue());
        }));
    }

    @Test
    void setNonNullParameterKeepsExistingSrid() throws Exception {
        PreparedStatement ps = mock(PreparedStatement.class);

        handler.setNonNullParameter(ps, 1, "SRID=4326;POINT(120.1551 30.2741)", JdbcType.OTHER);

        verify(ps).setObject(eq(1), org.mockito.ArgumentMatchers.argThat(value -> {
            PGobject geography = (PGobject) value;
            return "geography".equals(geography.getType())
                    && "SRID=4326;POINT(120.1551 30.2741)".equals(geography.getValue());
        }));
    }

    @Test
    void setNonNullParameterTreatsBlankAsNull() throws Exception {
        PreparedStatement ps = mock(PreparedStatement.class);

        handler.setNonNullParameter(ps, 1, "  ", JdbcType.OTHER);

        verify(ps).setNull(1, Types.OTHER);
    }

    @Test
    void getNullableResultRemovesSridPrefix() throws Exception {
        ResultSet rs = mock(ResultSet.class);
        when(rs.getString("location_point")).thenReturn("SRID=4326;POINT(120.1551 30.2741)");

        String value = handler.getNullableResult(rs, "location_point");

        assertThat(value).isEqualTo("POINT(120.1551 30.2741)");
    }
}
