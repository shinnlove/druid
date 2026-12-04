package com.alibaba.druid.sql.dialect.starrocks.ast.statement;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.SQLStatementImpl;
import com.alibaba.druid.sql.ast.expr.SQLCharExpr;
import com.alibaba.druid.sql.ast.statement.SQLAssignItem;
import com.alibaba.druid.sql.ast.statement.SQLCreateStatement;
import com.alibaba.druid.sql.ast.statement.SQLDDLStatement;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.LinkedList;
import java.util.List;

/** starrocks 方言的 CREATE RESOURCE 语句节点，保存名称节点、properties、external。 */
public class StarRocksCreateResourceStatement extends SQLStatementImpl implements SQLDDLStatement, SQLCreateStatement {
    private SQLName name;
    private List<SQLAssignItem> properties = new LinkedList<>();
    private boolean external;

    public StarRocksCreateResourceStatement() {
        dbType = DbType.starrocks;
    }

    /** 通过父类构造入口传递 dbType。 */
    public StarRocksCreateResourceStatement(DbType dbType) {
        super(dbType);
    }

    /** 取得名称节点对应的 SQLName 子结构。 */
    public SQLName getName() {
        return name;
    }

    /** 设置名称节点，并把传入子节点的父引用指向当前 StarRocksCreateResourceStatement，使其能回溯所属语法结构。 */
    public void setName(SQLName x) {
        if (x != null) {
            x.setParent(this);
        }
        this.name = x;
    }

    /** 返回对象持有的 properties 集合，调用方取得的是同一个容器引用。 */
    public List<SQLAssignItem> getProperties() {
        return properties;
    }

    /** 将 properties 切换为传入的集合引用，元素沿用调用方传入的实例。 */
    public void setProperties(List<SQLAssignItem> properties) {
        this.properties = properties;
    }

    /** 追加 property，并把传入子节点的父引用指向当前 StarRocksCreateResourceStatement，使其能回溯所属语法结构。 */
    public void addProperty(SQLAssignItem assignItem) {
        if (assignItem != null) {
            assignItem.setParent(this);
        }
        this.properties.add(assignItem);
    }

    /** 复用同名重载，实际传入 new SQLAssignItem(key, value)。 */
    public void addProperty(SQLExpr key, SQLExpr value) {
        addProperty(new SQLAssignItem(key, value));
    }

    /** 复用同名重载，实际传入 new SQLCharExpr(key), new SQLCharExpr(value)。 */
    public void addProperty(String key, String value) {
        addProperty(new SQLCharExpr(key), new SQLCharExpr(value));
    }

    /** 读取 StarRocksCreateResourceStatement 上保存的 external 标志。 */
    public boolean isExternal() {
        return external;
    }

    /** 将 external 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setExternal(boolean external) {
        this.external = external;
    }

    /** 将当前 StarRocksCreateResourceStatement 交给 SQLASTVisitor，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        visitor.preVisit(this);
        visitor.visit(this);
        visitor.endVisit(this);
    }
}
