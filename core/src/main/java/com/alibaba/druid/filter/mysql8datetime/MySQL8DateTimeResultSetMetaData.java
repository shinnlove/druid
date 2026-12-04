package com.alibaba.druid.filter.mysql8datetime;

import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;

/**
 * 针对mysql jdbc 8.0.23及以上版本，通过该方法控制将对象类型转换成原来的类型
 * @author lizongbo
 * @see <a href="https://dev.mysql.com/doc/relnotes/connector-j/8.0/en/news-8-0-24.html">...</a>
 */
public class MySQL8DateTimeResultSetMetaData implements ResultSetMetaData {
    private ResultSetMetaData resultSetMetaData;

    /** 初始化 MySQL8DateTimeResultSetMetaData，保存 resultSetMetaData。 */
    public MySQL8DateTimeResultSetMetaData(ResultSetMetaData resultSetMetaData) {
        super();
        this.resultSetMetaData = resultSetMetaData;
    }

    /** 由 resultSetMetaData.unwrap 完成返回值计算。 */
    @Override
    public <T> T unwrap(Class<T> iface) throws SQLException {
        return resultSetMetaData.unwrap(iface);
    }

    /** 由 resultSetMetaData.getColumnCount 完成返回值计算。 */
    @Override
    public int getColumnCount() throws SQLException {
        return resultSetMetaData.getColumnCount();
    }

    /** 由 resultSetMetaData.isAutoIncrement 完成返回值计算。 */
    @Override
    public boolean isAutoIncrement(int column) throws SQLException {
        return resultSetMetaData.isAutoIncrement(column);
    }

    /** 由 resultSetMetaData.isCaseSensitive 完成返回值计算。 */
    @Override
    public boolean isCaseSensitive(int column) throws SQLException {
        return resultSetMetaData.isCaseSensitive(column);
    }

    /** 由 resultSetMetaData.isSearchable 完成返回值计算。 */
    @Override
    public boolean isSearchable(int column) throws SQLException {
        return resultSetMetaData.isSearchable(column);
    }

    /** 由 resultSetMetaData.isWrapperFor 完成返回值计算。 */
    @Override
    public boolean isWrapperFor(Class<?> iface) throws SQLException {
        return resultSetMetaData.isWrapperFor(iface);
    }

    /** 由 resultSetMetaData.isCurrency 完成返回值计算。 */
    @Override
    public boolean isCurrency(int column) throws SQLException {
        return resultSetMetaData.isCurrency(column);
    }

    /** 由 resultSetMetaData.isNullable 完成返回值计算。 */
    @Override
    public int isNullable(int column) throws SQLException {
        return resultSetMetaData.isNullable(column);
    }

    /** 由 resultSetMetaData.isSigned 完成返回值计算。 */
    @Override
    public boolean isSigned(int column) throws SQLException {
        return resultSetMetaData.isSigned(column);
    }

    /** 由 resultSetMetaData.getColumnDisplaySize 完成返回值计算。 */
    @Override
    public int getColumnDisplaySize(int column) throws SQLException {
        return resultSetMetaData.getColumnDisplaySize(column);
    }

    /** 由 resultSetMetaData.getColumnLabel 完成返回值计算。 */
    @Override
    public String getColumnLabel(int column) throws SQLException {
        return resultSetMetaData.getColumnLabel(column);
    }

    /** 由 resultSetMetaData.getColumnName 完成返回值计算。 */
    @Override
    public String getColumnName(int column) throws SQLException {
        return resultSetMetaData.getColumnName(column);
    }

    /** 由 resultSetMetaData.getSchemaName 完成返回值计算。 */
    @Override
    public String getSchemaName(int column) throws SQLException {
        return resultSetMetaData.getSchemaName(column);
    }

    /** 由 resultSetMetaData.getPrecision 完成返回值计算。 */
    @Override
    public int getPrecision(int column) throws SQLException {
        return resultSetMetaData.getPrecision(column);
    }

    /** 由 resultSetMetaData.getScale 完成返回值计算。 */
    @Override
    public int getScale(int column) throws SQLException {
        return resultSetMetaData.getScale(column);
    }

    /** 由 resultSetMetaData.getTableName 完成返回值计算。 */
    @Override
    public String getTableName(int column) throws SQLException {
        return resultSetMetaData.getTableName(column);
    }

    /** 由 resultSetMetaData.getCatalogName 完成返回值计算。 */
    @Override
    public String getCatalogName(int column) throws SQLException {
        return resultSetMetaData.getCatalogName(column);
    }

    /** 由 resultSetMetaData.getColumnType 完成返回值计算。 */
    @Override
    public int getColumnType(int column) throws SQLException {
        return resultSetMetaData.getColumnType(column);
    }

    /** 由 resultSetMetaData.getColumnTypeName 完成返回值计算。 */
    @Override
    public String getColumnTypeName(int column) throws SQLException {
        return resultSetMetaData.getColumnTypeName(column);
    }

    /** 由 resultSetMetaData.isReadOnly 完成返回值计算。 */
    @Override
    public boolean isReadOnly(int column) throws SQLException {
        return resultSetMetaData.isReadOnly(column);
    }

    /** 由 resultSetMetaData.isWritable 完成返回值计算。 */
    @Override
    public boolean isWritable(int column) throws SQLException {
        return resultSetMetaData.isWritable(column);
    }

    /** 由 resultSetMetaData.isDefinitelyWritable 完成返回值计算。 */
    @Override
    public boolean isDefinitelyWritable(int column) throws SQLException {
        return resultSetMetaData.isDefinitelyWritable(column);
    }

    /**
     * 针对8.0.24版本开始，如果把mysql DATETIME映射回Timestamp，就需要把javaClass的类型也改回去
     * 相关类在com.mysql.cj.MysqlType 中
     * 旧版本jdbc为
     *  DATETIME("DATETIME", Types.TIMESTAMP, Timestamp.class, 0, MysqlType.IS_NOT_DECIMAL, 26L, "[(fsp)]"),
     *  8.0.24及以上版本jdbc实现改为
     * DATETIME("DATETIME", Types.TIMESTAMP, LocalDateTime.class, 0, MysqlType.IS_NOT_DECIMAL, 26L, "[(fsp)]"),
     * @param column 列的索引位
     * @return 列名称
     * @see java.sql.ResultSetMetaData#getColumnClassName(int)
     * @throws SQLException 如果发生数据库访问错误
     */
    @Override
    public String getColumnClassName(int column) throws SQLException {
        String className = resultSetMetaData.getColumnClassName(column);
        if (LocalDateTime.class.getName().equals(className)) {
            return Timestamp.class.getName();
        }
        return className;
    }

}
