/*
 * Copyright 1999-2018 Alibaba Group Holding Ltd.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.alibaba.druid.util.jdbc;

import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ResultSetMetaDataBase implements ResultSetMetaData {
    public ResultSetMetaDataBase() {
    }

    private final List<ColumnMetaData> columns = new ArrayList<ColumnMetaData>();

    /** 返回对象持有的 columns 集合，调用方取得的是同一个容器引用。 */
    public List<ColumnMetaData> getColumns() {
        return columns;
    }

    public int findColumn(String columnName) throws SQLException {
        for (int i = 0; i < columns.size(); ++i) {
            ColumnMetaData column = columns.get(i);
            if (column.getColumnName().equals(columnName)) {
                return i + 1;
            }
        }

        throw new SQLException("column '" + columnName + "' not found.");
    }

    /** 根据调用方请求的类型取得相应实例，以供 JDBC 包装层外部使用。 */
    @SuppressWarnings("unchecked")
    @Override
    public <T> T unwrap(Class<T> iface) throws SQLException {
        if (isWrapperFor(iface)) {
            return (T) this;
        }
        return null;
    }

    /** 检查当前对象或它包装的对象是否能以调用方要求的接口访问。 */
    @Override
    public boolean isWrapperFor(Class<?> iface) throws SQLException {
        if (iface == null) {
            return false;
        }

        return iface.isAssignableFrom(this.getClass());

    }

    /** 由 columns.size 完成返回值计算。 */
    @Override
    public int getColumnCount() throws SQLException {
        return columns.size();
    }

    @Override
    public boolean isAutoIncrement(int column) throws SQLException {
        return getColumn(column).isAutoIncrement();
    }

    @Override
    public boolean isCaseSensitive(int column) throws SQLException {
        return getColumn(column).isCaseSensitive();
    }

    @Override
    public boolean isSearchable(int column) throws SQLException {
        return getColumn(column).isSearchable();
    }

    @Override
    public boolean isCurrency(int column) throws SQLException {
        return getColumn(column).isCurrency();
    }

    @Override
    public int isNullable(int column) throws SQLException {
        return getColumn(column).getNullable();
    }

    @Override
    public boolean isSigned(int column) throws SQLException {
        return getColumn(column).isSigned();
    }

    @Override
    public int getColumnDisplaySize(int column) throws SQLException {
        return getColumn(column).getColumnDisplaySize();
    }

    @Override
    public String getColumnLabel(int column) throws SQLException {
        return getColumn(column).getColumnLabel();
    }

    /** 由 columns.get 完成返回值计算。 */
    public ColumnMetaData getColumn(int column) {
        return columns.get(column - 1);
    }

    @Override
    public String getColumnName(int column) throws SQLException {
        return getColumn(column).getColumnName();
    }

    @Override
    public String getSchemaName(int column) throws SQLException {
        return getColumn(column).getSchemaName();
    }

    @Override
    public int getPrecision(int column) throws SQLException {
        return getColumn(column).getPrecision();
    }

    @Override
    public int getScale(int column) throws SQLException {
        return getColumn(column).getScale();
    }

    @Override
    public String getTableName(int column) throws SQLException {
        return getColumn(column).getTableName();
    }

    @Override
    public String getCatalogName(int column) throws SQLException {
        return getColumn(column).getCatalogName();
    }

    @Override
    public int getColumnType(int column) throws SQLException {
        return getColumn(column).getColumnType();
    }

    @Override
    public String getColumnTypeName(int column) throws SQLException {
        return getColumn(column).getColumnTypeName();
    }

    @Override
    public boolean isReadOnly(int column) throws SQLException {
        return getColumn(column).isReadOnly();
    }

    @Override
    public boolean isWritable(int column) throws SQLException {
        return getColumn(column).isWritable();
    }

    @Override
    public boolean isDefinitelyWritable(int column) throws SQLException {
        return getColumn(column).isDefinitelyWritable();
    }

    @Override
    public String getColumnClassName(int column) throws SQLException {
        return getColumn(column).getColumnClassName();
    }

    public static class ColumnMetaData {
        private boolean autoIncrement;
        private boolean caseSensitive;
        private boolean searchable;
        private boolean currency;
        private int nullable;
        private boolean signed;
        private int columnDisplaySize;
        private String columnLabel;
        private String columnName;
        private String schemaName;
        private int precision;
        private int scale;
        private String tableName;
        private String catalogName;
        private int columnType;
        private String columnTypeName;
        private boolean readOnly;
        private boolean writable;
        private boolean definitelyWritable;
        private String columnClassName;

        /** 读取 ColumnMetaData 上保存的 autoIncrement 标志。 */
        public boolean isAutoIncrement() {
            return autoIncrement;
        }

        /** 将 autoIncrement 标志写入当前 ColumnMetaData 实例。 */
        public void setAutoIncrement(boolean autoIncrement) {
            this.autoIncrement = autoIncrement;
        }

        /** 读取 ColumnMetaData 上保存的 caseSensitive 标志。 */
        public boolean isCaseSensitive() {
            return caseSensitive;
        }

        /** 将 caseSensitive 标志写入当前 ColumnMetaData 实例。 */
        public void setCaseSensitive(boolean caseSensitive) {
            this.caseSensitive = caseSensitive;
        }

        /** 读取 ColumnMetaData 上保存的 searchable 标志。 */
        public boolean isSearchable() {
            return searchable;
        }

        /** 将 searchable 标志写入当前 ColumnMetaData 实例。 */
        public void setSearchable(boolean searchable) {
            this.searchable = searchable;
        }

        /** 读取 ColumnMetaData 上保存的 currency 标志。 */
        public boolean isCurrency() {
            return currency;
        }

        /** 将 currency 标志写入当前 ColumnMetaData 实例。 */
        public void setCurrency(boolean currency) {
            this.currency = currency;
        }

        public int getNullable() {
            return nullable;
        }

        /** 将 nullable 数值写入当前 ColumnMetaData 实例。 */
        public void setNullable(int nullable) {
            this.nullable = nullable;
        }

        /** 读取 ColumnMetaData 上保存的 signed 标志。 */
        public boolean isSigned() {
            return signed;
        }

        /** 将 signed 标志写入当前 ColumnMetaData 实例。 */
        public void setSigned(boolean signed) {
            this.signed = signed;
        }

        /** 读取 ColumnMetaData 保存的 columnDisplaySize 数值。 */
        public int getColumnDisplaySize() {
            return columnDisplaySize;
        }

        /** 将 columnDisplaySize 数值写入当前 ColumnMetaData 实例。 */
        public void setColumnDisplaySize(int columnDisplaySize) {
            this.columnDisplaySize = columnDisplaySize;
        }

        public String getColumnLabel() {
            return columnLabel;
        }

        /** 将 columnLabel 文本写入当前 ColumnMetaData 实例。 */
        public void setColumnLabel(String columnLabel) {
            this.columnLabel = columnLabel;
        }

        /** 读取列名，结果来自当前对象的 columnName 字段。 */
        public String getColumnName() {
            return columnName;
        }

        /** 更新列名，后续读取使用当前字段 columnName。 */
        public void setColumnName(String columnName) {
            this.columnName = columnName;
        }

        /** 读取模式名，结果来自当前对象的 schemaName 字段。 */
        public String getSchemaName() {
            return schemaName;
        }

        /** 更新模式名，后续读取使用当前字段 schemaName。 */
        public void setSchemaName(String schemaName) {
            this.schemaName = schemaName;
        }

        /** 读取精度，结果来自当前对象的 precision 字段。 */
        public int getPrecision() {
            return precision;
        }

        /** 更新精度，后续读取使用当前字段 precision。 */
        public void setPrecision(int precision) {
            this.precision = precision;
        }

        /** 读取小数位数，结果来自当前对象的 scale 字段。 */
        public int getScale() {
            return scale;
        }

        /** 更新小数位数，后续读取使用当前字段 scale。 */
        public void setScale(int scale) {
            this.scale = scale;
        }

        /** 读取表名，结果来自当前对象的 tableName 字段。 */
        public String getTableName() {
            return tableName;
        }

        /** 更新表名，后续读取使用当前字段 tableName。 */
        public void setTableName(String tableName) {
            this.tableName = tableName;
        }

        /** 读取 ColumnMetaData 保存的 catalogName 字符串。 */
        public String getCatalogName() {
            return catalogName;
        }

        /** 将 catalogName 文本写入当前 ColumnMetaData 实例。 */
        public void setCatalogName(String catalogName) {
            this.catalogName = catalogName;
        }

        /** 读取 ColumnMetaData 保存的 columnType 数值。 */
        public int getColumnType() {
            return columnType;
        }

        /** 将 columnType 数值写入当前 ColumnMetaData 实例。 */
        public void setColumnType(int columnType) {
            this.columnType = columnType;
        }

        /** 读取 ColumnMetaData 保存的 columnTypeName 字符串。 */
        public String getColumnTypeName() {
            return columnTypeName;
        }

        /** 将 columnTypeName 文本写入当前 ColumnMetaData 实例。 */
        public void setColumnTypeName(String columnTypeName) {
            this.columnTypeName = columnTypeName;
        }

        /** 读取 ColumnMetaData 上保存的 readOnly 标志。 */
        public boolean isReadOnly() {
            return readOnly;
        }

        /** 将 readOnly 标志写入当前 ColumnMetaData 实例。 */
        public void setReadOnly(boolean readOnly) {
            this.readOnly = readOnly;
        }

        /** 读取 ColumnMetaData 上保存的 writable 标志。 */
        public boolean isWritable() {
            return writable;
        }

        /** 将 writable 标志写入当前 ColumnMetaData 实例。 */
        public void setWritable(boolean writable) {
            this.writable = writable;
        }

        /** 读取 ColumnMetaData 上保存的 definitelyWritable 标志。 */
        public boolean isDefinitelyWritable() {
            return definitelyWritable;
        }

        /** 将 definitelyWritable 标志写入当前 ColumnMetaData 实例。 */
        public void setDefinitelyWritable(boolean definitelyWritable) {
            this.definitelyWritable = definitelyWritable;
        }

        /** 读取 ColumnMetaData 保存的 columnClassName 字符串。 */
        public String getColumnClassName() {
            return columnClassName;
        }

        /** 将 columnClassName 文本写入当前 ColumnMetaData 实例。 */
        public void setColumnClassName(String columnClassName) {
            this.columnClassName = columnClassName;
        }

    }
}
