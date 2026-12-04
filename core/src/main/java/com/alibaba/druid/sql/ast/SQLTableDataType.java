package com.alibaba.druid.sql.ast;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.ast.statement.SQLColumnDefinition;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;
import com.alibaba.druid.util.FnvHash;

import java.sql.Types;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** 通用 SQL 的 TABLE DATA TYPE 语法节点，保存数据库方言、列清单。 */
public class SQLTableDataType extends SQLObjectImpl implements SQLDataType {
    private DbType dbType;
    private List<SQLColumnDefinition> columns = new ArrayList<SQLColumnDefinition>();

    public SQLTableDataType() {
    }

    /** 初始化 SQLTableDataType，保存数据库方言。 */
    public SQLTableDataType(DbType dbType) {
        this.dbType = dbType;
    }

    @Override
    public String getName() {
        return "TABLE";
    }

    /** 此实现没有提供该操作，调用 setName 会抛出 UnsupportedOperationException。 */
    @Override
    public void setName(String name) {
        throw new UnsupportedOperationException();
    }

    /** 根据输入计算 64 位哈希，可供后续标识比较使用。 */
    @Override
    public long nameHashCode64() {
        return FnvHash.Constants.TABLE;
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

    /** 读取数据库方言，结果来自当前对象的 dbType 字段。 */
    @Override
    public DbType getDbType() {
        return dbType;
    }

    /** 更新数据库方言，后续读取使用当前字段 dbType。 */
    @Override
    public void setDbType(DbType dbType) {
        this.dbType = dbType;
    }

    /** 将当前 SQLTableDataType 交给 SQLASTVisitor。访问器要求继续时，依次访问列清单，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, columns);
        }
        visitor.endVisit(this);
    }

    /** 构造 SQLTableDataType 的副本，将当前实现选择保留的内容带入返回节点。 */
    public SQLTableDataType clone() {
        SQLTableDataType x = new SQLTableDataType(dbType);

        for (SQLColumnDefinition item : columns) {
            SQLColumnDefinition item2 = item.clone();
            item2.setParent(x);
            x.columns.add(item2);
        }

        return x;
    }

    /** 返回对象持有的 columns 集合，调用方取得的是同一个容器引用。 */
    public List<SQLColumnDefinition> getColumns() {
        return columns;
    }

    public int jdbcType() {
        return Types.STRUCT;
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
