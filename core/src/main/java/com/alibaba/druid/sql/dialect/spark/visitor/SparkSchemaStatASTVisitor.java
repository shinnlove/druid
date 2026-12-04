/**
 * Alipay.com Inc.
 * Copyright (c) 2004-2018 All Rights Reserved.
 */
package com.alibaba.druid.sql.dialect.spark.visitor;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.ast.statement.SQLCreateTableStatement;
import com.alibaba.druid.sql.dialect.hive.visitor.HiveSchemaStatVisitor;
import com.alibaba.druid.sql.dialect.spark.ast.SparkCreateTableStatement;
import com.alibaba.druid.sql.repository.SchemaRepository;

/**
 * 接收 spark 方言语法树的节点回调。visit 的参数类型决定具体分派，跟踪单个语法节点时可直接定位到对应重载。
 *
 * @author peiheng.qph
 * @version $Id: AntsparkSchemaStatVisitor.java, v 0.1 2018年09月16日 23:09 peiheng.qph Exp $
 */
public class SparkSchemaStatASTVisitor extends HiveSchemaStatVisitor implements SparkASTVisitor {
    {
        dbType = DbType.spark;
    }

    /** 构造时将 spark 方言传给父类作为解析或输出上下文。 */
    public SparkSchemaStatASTVisitor() {
        super(DbType.spark);
    }

    /** 通过父类构造入口传递 repository。 */
    public SparkSchemaStatASTVisitor(SchemaRepository repository) {
        super(repository);
    }

    /** 沿用父访问器对 SparkCreateTableStatement 的处理，返回其子树遍历决定。 */
    @Override
    public boolean visit(SparkCreateTableStatement x) {
        return super.visit((SQLCreateTableStatement) x);
    }
}
