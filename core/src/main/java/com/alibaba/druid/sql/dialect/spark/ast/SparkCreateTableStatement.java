/**
 * Alipay.com Inc.
 * Copyright (c) 2004-2018 All Rights Reserved.
 */
package com.alibaba.druid.sql.dialect.spark.ast;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLObject;
import com.alibaba.druid.sql.ast.statement.SQLAssignItem;
import com.alibaba.druid.sql.ast.statement.SQLExprTableSource;
import com.alibaba.druid.sql.dialect.hive.stmt.HiveCreateTableStatement;
import com.alibaba.druid.sql.dialect.spark.visitor.SparkASTVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * spark 方言的 CREATE TABLE 语句节点，保存 mappedBy、skewedBy、skewedByOn 等。
 *
 * @author peiheng.qph
 * @version $Id: AntsparkCreateTableStatement.java, v 0.1 2018年09月14日 15:02 peiheng.qph Exp $
 */
public class SparkCreateTableStatement extends HiveCreateTableStatement {
    protected List<SQLAssignItem> mappedBy = new ArrayList<SQLAssignItem>(1);
    protected List<SQLExpr> skewedBy = new ArrayList<SQLExpr>();
    protected List<SQLExpr> skewedByOn = new ArrayList<SQLExpr>();
    protected Map<String, SQLObject> serdeProperties = new LinkedHashMap<String, SQLObject>();
    protected SQLExprTableSource datasource;

    /** 构造时将 spark 方言传给父类作为解析或输出上下文。 */
    public SparkCreateTableStatement() {
        super(DbType.spark);
    }

    /** 返回对象持有的 mappedBy 集合，调用方取得的是同一个容器引用。 */
    public List<SQLAssignItem> getMappedBy() {
        return mappedBy;
    }

    /** 返回对象持有的 skewedBy 集合，调用方取得的是同一个容器引用。 */
    public List<SQLExpr> getSkewedBy() {
        return skewedBy;
    }

    /** 追加 skewedBy，并把传入子节点的父引用指向当前 SparkCreateTableStatement，使其能回溯所属语法结构。 */
    public void addSkewedBy(SQLExpr item) {
        item.setParent(this);
        this.skewedBy.add(item);
    }

    /** 返回对象持有的 skewedByOn 集合，调用方取得的是同一个容器引用。 */
    public List<SQLExpr> getSkewedByOn() {
        return skewedByOn;
    }

    /** 追加 skewedByOn，并把传入子节点的父引用指向当前 SparkCreateTableStatement，使其能回溯所属语法结构。 */
    public void addSkewedByOn(SQLExpr item) {
        item.setParent(this);
        this.skewedByOn.add(item);
    }

    /** 返回对象持有的 serdeProperties 映射，调用方取得的是同一个容器引用。 */
    public Map<String, SQLObject> getSerdeProperties() {
        return serdeProperties;
    }

    /** 将传入配置转换为 new SQLExprTableSource(datasource) 后写入 datasource。 */
    public void setDatasource(SQLExpr datasource) {
        this.datasource = new SQLExprTableSource(datasource);
    }

    /**
     * 取得 datasource 对应的 SQLExprTableSource 子结构。
     *
     * Getter method for property datasource.
     *
     * @return property value of datasource
     */
    public SQLExprTableSource getDatasource() {
        return datasource;
    }

    /** 将通用访问器分派到 SparkASTVisitor 的重载，具体方言节点从该入口继续遍历。 */
    protected void accept0(SQLASTVisitor v) {
        if (v instanceof SparkASTVisitor) {
            accept0((SparkASTVisitor) v);
            return;
        }
        super.accept0(v);
    }

    /** 将当前 SparkCreateTableStatement 交给 SparkASTVisitor，子节点的遍历由 acceptChild 负责，最后回调 endVisit。 */
    protected void accept0(SparkASTVisitor v) {
        if (v.visit(this)) {
            acceptChild(v);
        }
        v.endVisit(this);
    }

    /** 依次把 datasource、skewedBy、skewedByOn、子项交给访问器，在当前节点内保持子项的遍历顺序。 */
    protected void acceptChild(SQLASTVisitor v) {
        super.acceptChild(v);

        acceptChild(v, datasource);
        acceptChild(v, skewedBy);
        acceptChild(v, skewedByOn);
        for (SQLObject item : serdeProperties.values()) {
            acceptChild(v, item);
        }
    }
}
