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
package com.alibaba.druid.sql.builder.impl;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.SQLUtils;
import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLStatement;
import com.alibaba.druid.sql.ast.expr.SQLBinaryOperator;
import com.alibaba.druid.sql.ast.expr.SQLIdentifierExpr;
import com.alibaba.druid.sql.ast.statement.SQLDeleteStatement;
import com.alibaba.druid.sql.ast.statement.SQLExprTableSource;
import com.alibaba.druid.sql.builder.SQLDeleteBuilder;
import com.alibaba.druid.sql.dialect.mysql.ast.statement.MySqlDeleteStatement;
import com.alibaba.druid.sql.dialect.oracle.ast.stmt.OracleDeleteStatement;
import com.alibaba.druid.sql.dialect.postgresql.ast.stmt.PGDeleteStatement;

import java.util.List;

/** 提供 SQLDeleteBuilderImpl 的 SQL 构建能力。与 SQLDeleteBuilderImpl、limit、from 等对照，可以看到支持的构建操作。 */
public class SQLDeleteBuilderImpl implements SQLDeleteBuilder {
    private SQLDeleteStatement stmt;
    private DbType dbType;

    /** 初始化 SQLDeleteBuilderImpl，保存数据库方言。 */
    public SQLDeleteBuilderImpl(DbType dbType) {
        this.dbType = dbType;
    }

    /** 初始化 SQLDeleteBuilderImpl，保存 stmt、数据库方言。 */
    public SQLDeleteBuilderImpl(String sql, DbType dbType) {
        List<SQLStatement> stmtList = SQLUtils.parseStatements(sql, dbType);

        if (stmtList.isEmpty()) {
            throw new IllegalArgumentException("not support empty-statement :" + sql);
        }

        if (stmtList.size() > 1) {
            throw new IllegalArgumentException("not support multi-statement :" + sql);
        }

        SQLDeleteStatement stmt = (SQLDeleteStatement) stmtList.get(0);
        this.stmt = stmt;
        this.dbType = dbType;
    }

    /** 初始化 SQLDeleteBuilderImpl，保存 stmt、数据库方言。 */
    public SQLDeleteBuilderImpl(SQLDeleteStatement stmt, DbType dbType) {
        this.stmt = stmt;
        this.dbType = dbType;
    }

    /** 此实现没有提供该操作，调用 limit 会抛出 UnsupportedOperationException。 */
    @Override
    public SQLDeleteBuilderImpl limit(int rowCount) {
        throw new UnsupportedOperationException();
    }

    /** 此实现没有提供该操作，调用 limit 会抛出 UnsupportedOperationException。 */
    @Override
    public SQLDeleteBuilderImpl limit(int rowCount, int offset) {
        throw new UnsupportedOperationException();
    }

    /** 复用同名重载，实际传入 table, null。 */
    @Override
    public SQLDeleteBuilder from(String table) {
        return from(table, null);
    }

    @Override
    public SQLDeleteBuilder from(String table, String alias) {
        SQLDeleteStatement delete = getSQLDeleteStatement();
        SQLExprTableSource from = new SQLExprTableSource(new SQLIdentifierExpr(table), alias);
        delete.setTableSource(from);
        return this;
    }

    @Override
    public SQLDeleteBuilder where(String expr) {
        SQLDeleteStatement delete = getSQLDeleteStatement();

        SQLExpr exprObj = SQLUtils.toSQLExpr(expr, dbType);
        delete.setWhere(exprObj);

        return this;
    }

    @Override
    public SQLDeleteBuilder whereAnd(String expr) {
        SQLDeleteStatement delete = getSQLDeleteStatement();

        SQLExpr exprObj = SQLUtils.toSQLExpr(expr, dbType);
        SQLExpr newCondition = SQLUtils.buildCondition(SQLBinaryOperator.BooleanAnd, exprObj, false, delete.getWhere());
        delete.setWhere(newCondition);

        return this;
    }

    @Override
    public SQLDeleteBuilder whereOr(String expr) {
        SQLDeleteStatement delete = getSQLDeleteStatement();

        SQLExpr exprObj = SQLUtils.toSQLExpr(expr, dbType);
        SQLExpr newCondition = SQLUtils.buildCondition(SQLBinaryOperator.BooleanOr, exprObj, false, delete.getWhere());
        delete.setWhere(newCondition);

        return this;
    }

    /** 本方法向 from、where 等本类调用点返回 SQLDeleteStatement。 */
    public SQLDeleteStatement getSQLDeleteStatement() {
        if (stmt == null) {
            stmt = createSQLDeleteStatement();
        }
        return stmt;
    }

    /** 构造 SQLDeleteStatement 时会创建 OracleDeleteStatement、MySqlDeleteStatement 等。 */
    public SQLDeleteStatement createSQLDeleteStatement() {
        switch (dbType) {
            case oracle:
                return new OracleDeleteStatement();
            case mysql:
            case mariadb:
            case tidb:
            case polardbx:
                return new MySqlDeleteStatement();
            case postgresql:
            case greenplum:
            case edb:
                return new PGDeleteStatement();
            default:
                return new SQLDeleteStatement();
        }
    }

    /** 由 SQLUtils.toSQLString 完成返回值计算。 */
    public String toString() {
        return SQLUtils.toSQLString(stmt, dbType);
    }
}
