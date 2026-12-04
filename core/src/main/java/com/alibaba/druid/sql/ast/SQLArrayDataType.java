package com.alibaba.druid.sql.ast;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.ast.expr.SQLCharExpr;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;
import com.alibaba.druid.util.FnvHash;

import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/** 通用 SQL 的 ARRAY DATA TYPE 语法节点，保存数据库方言、componentType、usedForCast 等。 */
public class SQLArrayDataType extends SQLObjectImpl implements SQLDataType {
    public static final SQLArrayDataType ARRYA_CHAR = new SQLArrayDataType(SQLCharExpr.DATA_TYPE);

    private DbType dbType;
    private SQLDataType componentType;
    private boolean usedForCast;
    private List<SQLExpr> arguments = new ArrayList<SQLExpr>();
    public SQLArrayDataType() {
    }

    public SQLArrayDataType(SQLDataType componentType) {
        setComponentType(componentType);
    }

    /** 初始化 SQLArrayDataType，保存数据库方言。 */
    public SQLArrayDataType(SQLDataType componentType, DbType dbType) {
        this.dbType = dbType;
        setComponentType(componentType);
    }

    @Override
    public String getName() {
        return "ARRAY";
    }

    /** 根据输入计算 64 位哈希，可供后续标识比较使用。 */
    @Override
    public long nameHashCode64() {
        return FnvHash.Constants.ARRAY;
    }

    /** 此实现没有提供该操作，调用 setName 会抛出 UnsupportedOperationException。 */
    @Override
    public void setName(String name) {
        throw new UnsupportedOperationException();
    }

    /** 返回对象持有的 arguments 集合，调用方取得的是同一个容器引用。 */
    @Override
    public List<SQLExpr> getArguments() {
        return arguments;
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

    /** 读取 SQLArrayDataType 上保存的 usedForCast 标志。 */
    public boolean isUsedForCast() {
        return usedForCast;
    }

    /** 将 usedForCast 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setUsedForCast(boolean usedForCast) {
        this.usedForCast = usedForCast;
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

    /** 将当前 SQLArrayDataType 交给 SQLASTVisitor。访问器要求继续时，依次访问 componentType，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, componentType);
        }
        visitor.endVisit(this);
    }

    /** 构造 SQLArrayDataType 的副本，componentType、arg 使用各自的 clone 复制。 */
    public SQLArrayDataType clone() {
        SQLArrayDataType x = new SQLArrayDataType();
        if (componentType != null) {
            x.setComponentType(componentType.clone());
        }
        x.dbType = dbType;

        for (SQLExpr arg : arguments) {
            SQLExpr item = arg.clone();
            item.setParent(x);
            x.arguments.add(item);
        }
        return x;
    }

    /** 取得 componentType 对应的 SQLDataType 子结构。 */
    public SQLDataType getComponentType() {
        return componentType;
    }

    /** 设置 componentType，并把传入子节点的父引用指向当前 SQLArrayDataType，使其能回溯所属语法结构。 */
    public void setComponentType(SQLDataType x) {
        if (x != null) {
            x.setParent(this);
        }
        this.componentType = x;
    }

    public int jdbcType() {
        return Types.ARRAY;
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
