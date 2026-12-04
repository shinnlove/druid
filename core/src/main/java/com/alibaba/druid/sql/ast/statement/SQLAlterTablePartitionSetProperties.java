/**
 * Alipay.com Inc.
 * Copyright (c) 2004-2019 All Rights Reserved.
 */
package com.alibaba.druid.sql.ast.statement;

import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLObjectImpl;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/**
 * 通用 SQL 的 ALTER TABLE PARTITION SET PROPERTIES 语法节点，保存分区定义、partitionProperties、location。
 *
 * @author gouzhiwen
 * @version : SQLAlterTablePartition.java, v 0.1 2019年11月14日 21:50 gouzhiwen Exp $
 */
public class SQLAlterTablePartitionSetProperties extends SQLObjectImpl implements SQLAlterTableItem {
    private final List<SQLAssignItem> partition = new ArrayList<SQLAssignItem>(4);
    private final List<SQLAssignItem> partitionProperties = new ArrayList<SQLAssignItem>(4);
    private SQLExpr location;

    /** 返回对象持有的 partitionProperties 集合，调用方取得的是同一个容器引用。 */
    public List<SQLAssignItem> getPartitionProperties() {
        return partitionProperties;
    }

    /** 返回对象持有的 partition 集合，调用方取得的是同一个容器引用。 */
    public List<SQLAssignItem> getPartition() {
        return partition;
    }

    /** 取得 location 对应的 SQLExpr 子结构。 */
    public SQLExpr getLocation() {
        return location;
    }

    /** 设置 location，并把传入子节点的父引用指向当前 SQLAlterTablePartitionSetProperties，使其能回溯所属语法结构。 */
    public void setLocation(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.location = x;
    }

    /**
     * 将当前 SQLAlterTablePartitionSetProperties 交给 SQLASTVisitor。访问器要求继续时，依次访问分区定义、partitionProperties、location，最后回调 endVisit。
     */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, partition);
            acceptChild(visitor, partitionProperties);
            acceptChild(visitor, location);
        }
        visitor.endVisit(this);
    }
}
