/*
 * Copyright 1999-2017 Alibaba Group Holding Ltd.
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
package com.alibaba.druid.sql.ast;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.SQLUtils;
import com.alibaba.druid.sql.ast.expr.SQLIntegerExpr;
import com.alibaba.druid.sql.ast.expr.SQLListExpr;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;
import com.alibaba.druid.util.FnvHash;

import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/** 通用 SQL 的 DATA TYPE 语法节点，保存名称节点、nameHashCode64、实参列表等。 */
public class SQLDataTypeImpl extends SQLObjectImpl
        implements SQLDataType, SQLDbTypedObject, SQLReplaceable {
    private String name;
    private long nameHashCode64;
    protected final List<SQLExpr> arguments = new ArrayList<SQLExpr>();

    protected SQLListExpr enumList;

    private Boolean withTimeZone;
    private boolean withLocalTimeZone;
    private DbType dbType;

    private boolean unsigned;
    private boolean zerofill;

    // for oracle
    private SQLExpr indexBy;

    public SQLDataTypeImpl() {
    }

    /** 初始化 SQLDataTypeImpl，保存名称节点。 */
    public SQLDataTypeImpl(String name) {
        this.name = name;
    }

    public SQLDataTypeImpl(String name, int precision) {
        this(name);
        addArgument(new SQLIntegerExpr(precision));
    }

    public SQLDataTypeImpl(String name, SQLExpr arg) {
        this(name);
        addArgument(arg);
    }

    public SQLDataTypeImpl(String name, SQLListExpr enumList) {
        this(name);
        setEnumList(enumList);
    }

    public SQLDataTypeImpl(String name, int precision, int scale) {
        this(name);
        addArgument(new SQLIntegerExpr(precision));
        addArgument(new SQLIntegerExpr(scale));
    }

    /** 将当前 SQLDataTypeImpl 交给 SQLASTVisitor，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            for (int i = 0; i < arguments.size(); i++) {
                SQLExpr arg = arguments.get(i);
                if (arg != null) {
                    arg.accept(visitor);
                }
            }
        }
        if (enumList != null) {
            visitor.visit(enumList);
        }

        visitor.endVisit(this);
    }

    /** 读取名称节点，结果来自当前对象的 name 字段。 */
    public String getName() {
        return this.name;
    }

    /** 根据输入计算 64 位哈希，可供后续标识比较使用。 */
    public long nameHashCode64() {
        if (nameHashCode64 == 0) {
            nameHashCode64 = FnvHash.hashCode64(name);
        }
        return nameHashCode64;
    }

    public void setName(String name) {
        this.name = name;
        nameHashCode64 = 0L;
    }

    /** 取得 enumList 列表对应的 SQLListExpr 子结构。 */
    public SQLListExpr getEnumList() {
        return enumList;
    }

    /** 把传入的 SQLListExpr 直接保存为 enumList 列表。 */
    public void setEnumList(SQLListExpr enumList) {
        this.enumList = enumList;
    }

    /** 返回对象持有的 arguments 集合，调用方取得的是同一个容器引用。 */
    public List<SQLExpr> getArguments() {
        return this.arguments;
    }

    /** 追加 argument，并把传入子节点的父引用指向当前 SQLDataTypeImpl，使其能回溯所属语法结构。 */
    public void addArgument(SQLExpr argument) {
        if (argument != null) {
            argument.setParent(this);
        }
        this.arguments.add(argument);
    }

    /** 先核对比较对象的类型，再按本对象保存的属性判定相等。 */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        SQLDataTypeImpl dataType = (SQLDataTypeImpl) o;

        if (name != null ? !name.equals(dataType.name) : dataType.name != null) {
            return false;
        }
        if (enumList != null ? !enumList.equals(dataType.enumList) : dataType.enumList != null) {
            return false;
        }
        if (!arguments.equals(dataType.arguments)) {
            return false;
        }
        return withTimeZone != null ? withTimeZone.equals(dataType.withTimeZone) : dataType.withTimeZone == null;
    }

    @Override
    public int hashCode() {
        long value = nameHashCode64();
        return (int) (value ^ (value >>> 32));
    }

    /** 读取 SQLDataTypeImpl 上保存的 withTimeZone 标志。 */
    @Override
    public Boolean getWithTimeZone() {
        return withTimeZone;
    }

    /** 将 withTimeZone 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setWithTimeZone(Boolean withTimeZone) {
        this.withTimeZone = withTimeZone;
    }

    /** 读取 SQLDataTypeImpl 上保存的 withLocalTimeZone 标志。 */
    public boolean isWithLocalTimeZone() {
        return withLocalTimeZone;
    }

    /** 将 withLocalTimeZone 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setWithLocalTimeZone(boolean withLocalTimeZone) {
        this.withLocalTimeZone = withLocalTimeZone;
    }

    /** 读取数据库方言，结果来自当前对象的 dbType 字段。 */
    public DbType getDbType() {
        return dbType;
    }

    @Override
    public int jdbcType() {
        long nameNash = nameHashCode64();

        if (nameNash == FnvHash.Constants.TINYINT) {
            return Types.TINYINT;
        }

        if (nameNash == FnvHash.Constants.SMALLINT) {
            return Types.SMALLINT;
        }

        if (nameNash == FnvHash.Constants.INT || nameNash == FnvHash.Constants.INTEGER) {
            return Types.INTEGER;
        }

        if (nameNash == FnvHash.Constants.BIGINT) {
            return Types.BIGINT;
        }

        if (nameNash == FnvHash.Constants.DECIMAL) {
            return Types.DECIMAL;
        }

        if (nameNash == FnvHash.Constants.FLOAT) {
            return Types.FLOAT;
        }

        if (nameNash == FnvHash.Constants.REAL) {
            return Types.REAL;
        }

        if (nameNash == FnvHash.Constants.DOUBLE) {
            return Types.DOUBLE;
        }

        if (nameNash == FnvHash.Constants.NUMBER || nameNash == FnvHash.Constants.NUMERIC) {
            return Types.NUMERIC;
        }

        if (nameNash == FnvHash.Constants.BOOLEAN) {
            return Types.BOOLEAN;
        }

        if (nameNash == FnvHash.Constants.DATE || nameNash == FnvHash.Constants.NEWDATE) {
            return Types.DATE;
        }

        if (nameNash == FnvHash.Constants.DATETIME || nameNash == FnvHash.Constants.TIMESTAMP) {
            return Types.TIMESTAMP;
        }

        if (nameNash == FnvHash.Constants.TIME) {
            return Types.TIME;
        }

        if (nameNash == FnvHash.Constants.BLOB) {
            return Types.BLOB;
        }

        if (nameNash == FnvHash.Constants.ROWID) {
            return Types.ROWID;
        }

        if (nameNash == FnvHash.Constants.REF) {
            return Types.REF;
        }

        if (nameNash == FnvHash.Constants.TINYINT || nameNash == FnvHash.Constants.TINY) {
            return Types.TINYINT;
        }

        if (nameNash == FnvHash.Constants.SMALLINT || nameNash == FnvHash.Constants.SHORT) {
            return Types.SMALLINT;
        }

        if (nameNash == FnvHash.Constants.INT
                || nameNash == FnvHash.Constants.INT24
                || nameNash == FnvHash.Constants.INTEGER) {
            return Types.INTEGER;
        }

        if (nameNash == FnvHash.Constants.NUMBER || nameNash == FnvHash.Constants.NUMERIC) {
            return Types.NUMERIC;
        }

        if (nameNash == FnvHash.Constants.BOOLEAN) {
            return Types.BOOLEAN;
        }

        if (nameNash == FnvHash.Constants.DATE
                || nameNash == FnvHash.Constants.YEAR
                || nameNash == FnvHash.Constants.NEWDATE) {
            return Types.DATE;
        }

        if (nameNash == FnvHash.Constants.DATETIME || nameNash == FnvHash.Constants.TIMESTAMP) {
            return Types.TIMESTAMP;
        }

        if (nameNash == FnvHash.Constants.TIME) {
            return Types.TIME;
        }

        if (nameNash == FnvHash.Constants.TINYBLOB) {
            return Types.VARBINARY;
        }

        if (nameNash == FnvHash.Constants.BLOB) {
            return Types.BLOB;
        }

        if (nameNash == FnvHash.Constants.LONGBLOB) {
            return Types.LONGVARBINARY;
        }

        if (nameNash == FnvHash.Constants.ROWID) {
            return Types.ROWID;
        }

        if (nameNash == FnvHash.Constants.REF) {
            return Types.REF;
        }

        if (nameNash == FnvHash.Constants.BINARY || nameNash == FnvHash.Constants.GEOMETRY) {
            return Types.BINARY;
        }

        if (nameNash == FnvHash.Constants.SQLXML) {
            return Types.SQLXML;
        }

        if (nameNash == FnvHash.Constants.BIT) {
            return Types.BIT;
        }

        if (nameNash == FnvHash.Constants.NCHAR) {
            return Types.NCHAR;
        }

        if (nameNash == FnvHash.Constants.CHAR
                || nameNash == FnvHash.Constants.ENUM
                || nameNash == FnvHash.Constants.SET
                || nameNash == FnvHash.Constants.JSON) {
            return Types.CHAR;
        }

        if (nameNash == FnvHash.Constants.VARCHAR
                || nameNash == FnvHash.Constants.VARCHAR2
                || nameNash == FnvHash.Constants.STRING) {
            return Types.VARCHAR;
        }

        if (nameNash == FnvHash.Constants.NVARCHAR || nameNash == FnvHash.Constants.NVARCHAR2) {
            return Types.NVARCHAR;
        }

        if (nameNash == FnvHash.Constants.CLOB
                || nameNash == FnvHash.Constants.TEXT
                || nameNash == FnvHash.Constants.TINYTEXT
                || nameNash == FnvHash.Constants.MEDIUMTEXT
                || nameNash == FnvHash.Constants.LONGTEXT) {
            return Types.CLOB;
        }

        if (nameNash == FnvHash.Constants.NCLOB) {
            return Types.NCLOB;
        }

        if (nameNash == FnvHash.Constants.TINYBLOB) {
            return Types.VARBINARY;
        }

        if (nameNash == FnvHash.Constants.LONGBLOB) {
            return Types.LONGVARBINARY;
        }

        if (nameNash == FnvHash.Constants.BINARY || nameNash == FnvHash.Constants.GEOMETRY) {
            return Types.BINARY;
        }

        if (nameNash == FnvHash.Constants.SQLXML) {
            return Types.SQLXML;
        }

        //

        if (nameNash == FnvHash.Constants.NCHAR) {
            return Types.NCHAR;
        }

        if (nameNash == FnvHash.Constants.CHAR || nameNash == FnvHash.Constants.JSON) {
            return Types.CHAR;
        }

        if (nameNash == FnvHash.Constants.VARCHAR
                || nameNash == FnvHash.Constants.VARCHAR2
                || nameNash == FnvHash.Constants.STRING) {
            return Types.VARCHAR;
        }

        if (nameNash == FnvHash.Constants.NVARCHAR || nameNash == FnvHash.Constants.NVARCHAR2) {
            return Types.NVARCHAR;
        }

        if (nameNash == FnvHash.Constants.CLOB
                || nameNash == FnvHash.Constants.TEXT
                || nameNash == FnvHash.Constants.TINYTEXT
                || nameNash == FnvHash.Constants.MEDIUMTEXT
                || nameNash == FnvHash.Constants.LONGTEXT) {
            return Types.CLOB;
        }

        if (nameNash == FnvHash.Constants.NCLOB) {
            return Types.NCLOB;
        }

        return 0;
    }

    /** 更新数据库方言，后续读取使用当前字段 dbType。 */
    public void setDbType(DbType dbType) {
        this.dbType = dbType;
    }

    /** 新建 SQLDataTypeImpl，交给 cloneTo 复制节点内容后返回。 */
    public SQLDataTypeImpl clone() {
        SQLDataTypeImpl x = new SQLDataTypeImpl();

        cloneTo(x);

        return x;
    }

    /** 将当前节点内容复制到目标对象，arg、indexBy 使用各自的 clone 复制。 */
    public void cloneTo(SQLDataTypeImpl x) {
        x.dbType = dbType;
        x.name = name;
        x.nameHashCode64 = nameHashCode64;

        for (SQLExpr arg : arguments) {
            x.addArgument(arg.clone());
        }

        x.withTimeZone = withTimeZone;
        x.withLocalTimeZone = withLocalTimeZone;
        x.zerofill = zerofill;
        x.unsigned = unsigned;

        if (indexBy != null) {
            x.setIndexBy(indexBy.clone());
        }
    }

    /** 由 SQLUtils.toSQLString 完成返回值计算。 */
    public String toString() {
        return SQLUtils.toSQLString(this, dbType);
    }

    /** 读取 SQLDataTypeImpl 上保存的 unsigned 标志。 */
    public boolean isUnsigned() {
        return unsigned;
    }

    /** 将 unsigned 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setUnsigned(boolean unsigned) {
        this.unsigned = unsigned;
    }

    /** 读取 SQLDataTypeImpl 上保存的 zerofill 标志。 */
    public boolean isZerofill() {
        return zerofill;
    }

    /** 将 zerofill 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setZerofill(boolean zerofill) {
        this.zerofill = zerofill;
    }

    /** 取得 indexBy 对应的 SQLExpr 子结构。 */
    public SQLExpr getIndexBy() {
        return indexBy;
    }

    /** 设置 indexBy，并把传入子节点的父引用指向当前 SQLDataTypeImpl，使其能回溯所属语法结构。 */
    public void setIndexBy(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.indexBy = x;
    }

    public boolean isInt() {
        long hashCode64 = nameHashCode64();

        return hashCode64 == FnvHash.Constants.BIGINT
            || hashCode64 == FnvHash.Constants.INT
            || hashCode64 == FnvHash.Constants.INT4
            || hashCode64 == FnvHash.Constants.INT24
            || hashCode64 == FnvHash.Constants.SMALLINT
            || hashCode64 == FnvHash.Constants.MEDIUMINT
            || hashCode64 == FnvHash.Constants.TINYINT
            || hashCode64 == FnvHash.Constants.INTEGER;
    }

    public boolean isNumberic() {
        long hashCode64 = nameHashCode64();

        return hashCode64 == FnvHash.Constants.REAL
                || hashCode64 == FnvHash.Constants.FLOAT
                || hashCode64 == FnvHash.Constants.DOUBLE
                || hashCode64 == FnvHash.Constants.DOUBLE_PRECISION
                || hashCode64 == FnvHash.Constants.NUMBER
                || hashCode64 == FnvHash.Constants.DECIMAL;
    }

    public boolean isString() {
        long hashCode64 = nameHashCode64();

        return hashCode64 == FnvHash.Constants.VARCHAR
                || hashCode64 == FnvHash.Constants.VARCHAR2
                || hashCode64 == FnvHash.Constants.CHAR
                || hashCode64 == FnvHash.Constants.NCHAR
                || hashCode64 == FnvHash.Constants.NVARCHAR
                || hashCode64 == FnvHash.Constants.NVARCHAR2
                || hashCode64 == FnvHash.Constants.TEXT
                || hashCode64 == FnvHash.Constants.TINYTEXT
                || hashCode64 == FnvHash.Constants.MEDIUMTEXT
                || hashCode64 == FnvHash.Constants.LONGTEXT
                || hashCode64 == FnvHash.Constants.CLOB
                || hashCode64 == FnvHash.Constants.NCLOB
                || hashCode64 == FnvHash.Constants.MULTIVALUE
                || hashCode64 == FnvHash.Constants.STRING;
    }

    @Override
    public boolean hasKeyLength() {
        long hashCode64 = nameHashCode64();

        return hashCode64 == FnvHash.Constants.VARCHAR
                || hashCode64 == FnvHash.Constants.VARCHAR2
                || hashCode64 == FnvHash.Constants.CHAR
                || hashCode64 == FnvHash.Constants.NCHAR
                || hashCode64 == FnvHash.Constants.NVARCHAR
                || hashCode64 == FnvHash.Constants.NVARCHAR2
                || hashCode64 == FnvHash.Constants.TEXT
                || hashCode64 == FnvHash.Constants.TINYTEXT
                || hashCode64 == FnvHash.Constants.MEDIUMTEXT
                || hashCode64 == FnvHash.Constants.LONGTEXT
                || hashCode64 == FnvHash.Constants.CLOB
                || hashCode64 == FnvHash.Constants.NCLOB
                || hashCode64 == FnvHash.Constants.MULTIVALUE
                || hashCode64 == FnvHash.Constants.STRING
                || hashCode64 == FnvHash.Constants.BLOB
                || hashCode64 == FnvHash.Constants.TINYBLOB
                || hashCode64 == FnvHash.Constants.LONGBLOB
                || hashCode64 == FnvHash.Constants.BINARY
                || hashCode64 == FnvHash.Constants.VARBINARY;
    }

    /** 按原子节点引用定位可替换项，可更新父节点。 */
    @Override
    public boolean replace(SQLExpr expr, SQLExpr target) {
        for (int i = 0; i < arguments.size(); i++) {
            if (arguments.get(i) == expr) {
                target.setParent(this);
                arguments.set(i, target);
                return true;
            }
        }
        if (indexBy == expr) {
            target.setParent(this);
            indexBy = target;
        }
        return false;
    }
}
