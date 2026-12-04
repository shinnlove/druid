package com.alibaba.druid.sql.ast;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.ast.SQLStructDataType.Field;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;
import com.alibaba.druid.util.FnvHash;

import java.sql.Types;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** 通用 SQL 的 ROW DATA TYPE 语法节点，保存数据库方言、字段清单。 */
public class SQLRowDataType extends SQLObjectImpl implements SQLDataType {
    private DbType dbType;
    private List<Field> fields = new ArrayList<Field>();

    public SQLRowDataType() {
    }

    /** 初始化 SQLRowDataType，保存数据库方言。 */
    public SQLRowDataType(DbType dbType) {
        this.dbType = dbType;
    }

    @Override
    public String getName() {
        return "ROW";
    }

    /** 根据输入计算 64 位哈希，可供后续标识比较使用。 */
    @Override
    public long nameHashCode64() {
        return FnvHash.Constants.ROW;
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

    /** 将当前 SQLRowDataType 交给 SQLASTVisitor。访问器要求继续时，依次访问字段清单，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, fields);
        }
        visitor.endVisit(this);
    }

    /** 构造 SQLRowDataType 的副本，将当前实现选择保留的内容带入返回节点。 */
    public SQLRowDataType clone() {
        SQLRowDataType x = new SQLRowDataType(dbType);

        for (Field field : fields) {
            x.addField(field.getName(), field.getDataType().clone());
        }

        return x;
    }

    /** 返回对象持有的 fields 集合，调用方取得的是同一个容器引用。 */
    public List<Field> getFields() {
        return fields;
    }

    /** 追加字段，并把传入子节点的父引用指向当前 SQLRowDataType，使其能回溯所属语法结构。 */
    public Field addField(SQLName name, SQLDataType dataType) {
        Field field = new Field(name, dataType);
        field.setParent(this);
        fields.add(field);
        return field;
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
