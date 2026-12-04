package com.alibaba.druid.sql.dialect.presto.ast;

import com.alibaba.druid.sql.ast.statement.SQLAssignItem;
import com.alibaba.druid.sql.dialect.presto.visitor.PrestoASTVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** presto 方言的 COLUMN WITH 语法节点，保存 properties。 */
public class PrestoColumnWith extends PrestoColumnConstraint implements PrestoObject {
    private final List<SQLAssignItem> properties;

    public PrestoColumnWith() {
        properties = new ArrayList<>();
    }

    /** 追加 property，并把传入子节点的父引用指向当前 PrestoColumnWith，使其能回溯所属语法结构。 */
    public void addProperty(SQLAssignItem sqlAssignItem) {
        if (sqlAssignItem != null) {
            sqlAssignItem.setParent(this);
            properties.add(sqlAssignItem);
        }
    }

    /** 返回对象持有的 properties 集合，调用方取得的是同一个容器引用。 */
    public List<SQLAssignItem> getProperties() {
        return properties;
    }

    /** 将当前 PrestoColumnWith 交给 PrestoASTVisitor。访问器要求继续时，依次访问 properties。 */
    @Override
    public void accept0(PrestoASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, properties);
        }
    }

    /** 将通用访问器分派到 PrestoASTVisitor 的重载，具体方言节点从该入口继续遍历。 */
    @Override
    public void accept0(SQLASTVisitor visitor) {
        if (visitor instanceof PrestoASTVisitor) {
            accept0((PrestoASTVisitor) visitor);
        }
    }
}
