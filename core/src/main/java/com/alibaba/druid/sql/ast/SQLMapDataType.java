package com.alibaba.druid.sql.ast;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.ast.expr.SQLCharExpr;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;
import com.alibaba.druid.util.FnvHash;

import java.sql.Types;
import java.util.Collections;
import java.util.List;

/** 通用 SQL 的 MAP DATA TYPE 语法节点，保存数据库方言、keyType、valueType。 */
public class SQLMapDataType extends SQLObjectImpl implements SQLDataType {
    public static final SQLMapDataType MAP_CHAR_CHAR = new SQLMapDataType(SQLCharExpr.DATA_TYPE, SQLCharExpr.DATA_TYPE);

    private DbType dbType;
    private SQLDataType keyType;
    private SQLDataType valueType;

    public SQLMapDataType() {
    }

    public SQLMapDataType(SQLDataType keyType, SQLDataType valueType) {
        this.setKeyType(keyType);
        this.setValueType(valueType);
    }

    /** 初始化 SQLMapDataType，保存数据库方言。 */
    public SQLMapDataType(SQLDataType keyType, SQLDataType valueType, DbType dbType) {
        this.setKeyType(keyType);
        this.setValueType(valueType);
        this.dbType = dbType;
    }

    @Override
    public String getName() {
        return "MAP";
    }

    /** 根据输入计算 64 位哈希，可供后续标识比较使用。 */
    @Override
    public long nameHashCode64() {
        return FnvHash.Constants.MAP;
    }

    /** 此实现没有提供该操作，调用 setName 会抛出 UnsupportedOperationException。 */
    @Override
    public void setName(String name) {
        throw new UnsupportedOperationException();
    }

    /** 由 Collections.emptyList 完成返回值计算。 */
    @Override
    public List<SQLExpr> getArguments() {
        return Collections.emptyList();
    }

    @Override
    public Boolean getWithTimeZone() {
        return null;
    }

    /** 此实现没有提供该操作，调用 setWithTimeZone 会抛出 UnsupportedOperationException。 */
    @Override
    public void setWithTimeZone(Boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean isWithLocalTimeZone() {
        return false;
    }

    /** 此实现没有提供该操作，调用 setWithLocalTimeZone 会抛出 UnsupportedOperationException。 */
    @Override
    public void setWithLocalTimeZone(boolean value) {
        throw new UnsupportedOperationException();
    }

    /** 更新数据库方言，后续读取使用当前字段 dbType。 */
    @Override
    public void setDbType(DbType dbType) {
        this.dbType = dbType;
    }

    /** 读取数据库方言，结果来自当前对象的 dbType 字段。 */
    @Override
    public DbType getDbType() {
        return dbType;
    }

    /** 将当前 SQLMapDataType 交给 SQLASTVisitor。访问器要求继续时，依次访问 keyType、valueType，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, keyType);
            acceptChild(visitor, valueType);
        }
        visitor.endVisit(this);
    }

    /** 构造 SQLMapDataType 的副本，keyType、valueType 使用各自的 clone 复制。 */
    public SQLMapDataType clone() {
        SQLMapDataType x = new SQLMapDataType();
        x.dbType = dbType;

        if (keyType != null) {
            x.setKeyType(keyType.clone());
        }

        if (valueType != null) {
            x.setValueType(valueType.clone());
        }

        return x;
    }

    /** 取得 keyType 对应的 SQLDataType 子结构。 */
    public SQLDataType getKeyType() {
        return keyType;
    }

    /** 设置 keyType，并把传入子节点的父引用指向当前 SQLMapDataType，使其能回溯所属语法结构。 */
    public void setKeyType(SQLDataType x) {
        if (x != null) {
            x.setParent(this);
        }
        this.keyType = x;
    }

    /** 取得 valueType 对应的 SQLDataType 子结构。 */
    public SQLDataType getValueType() {
        return valueType;
    }

    /** 设置 valueType，并把传入子节点的父引用指向当前 SQLMapDataType，使其能回溯所属语法结构。 */
    public void setValueType(SQLDataType x) {
        if (x != null) {
            x.setParent(this);
        }
        this.valueType = x;
    }

    public int jdbcType() {
        return Types.OTHER;
    }

    @Override
    public boolean isInt() {
        return false;
    }

    @Override
    public boolean isNumberic() {
        return false;
    }

    @Override
    public boolean isString() {
        return false;
    }

    @Override
    public boolean hasKeyLength() {
        return false;
    }
}
