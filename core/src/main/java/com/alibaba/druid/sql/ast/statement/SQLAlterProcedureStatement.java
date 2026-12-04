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
package com.alibaba.druid.sql.ast.statement;

import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLStatementImpl;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** 通用 SQL 的 ALTER PROCEDURE 语句节点，保存名称节点、compile、reuseSettings 等。 */
public class SQLAlterProcedureStatement extends SQLStatementImpl implements SQLAlterStatement {
    private SQLExpr name;

    private boolean compile;
    private boolean reuseSettings;

    private SQLExpr comment;
    private boolean languageSql;
    private boolean containsSql;
    private SQLExpr sqlSecurity;

    /** 将当前 SQLAlterProcedureStatement 交给 SQLASTVisitor。访问器要求继续时，依次访问名称节点，最后回调 endVisit。 */
    public void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, name);
        }
        visitor.endVisit(this);
    }

    /** 取得名称节点对应的 SQLExpr 子结构。 */
    public SQLExpr getName() {
        return name;
    }

    /** 把传入的 SQLExpr 直接保存为名称节点。 */
    public void setName(SQLExpr name) {
        this.name = name;
    }

    /** 读取 SQLAlterProcedureStatement 上保存的 compile 标志。 */
    public boolean isCompile() {
        return compile;
    }

    /** 将 compile 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setCompile(boolean compile) {
        this.compile = compile;
    }

    /** 读取 SQLAlterProcedureStatement 上保存的 reuseSettings 标志。 */
    public boolean isReuseSettings() {
        return reuseSettings;
    }

    /** 将 reuseSettings 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setReuseSettings(boolean reuseSettings) {
        this.reuseSettings = reuseSettings;
    }

    /** 读取 SQLAlterProcedureStatement 上保存的 languageSql 标志。 */
    public boolean isLanguageSql() {
        return languageSql;
    }

    /** 将 languageSql 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setLanguageSql(boolean languageSql) {
        this.languageSql = languageSql;
    }

    /** 读取 SQLAlterProcedureStatement 上保存的 containsSql 标志。 */
    public boolean isContainsSql() {
        return containsSql;
    }

    /** 将 containsSql 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setContainsSql(boolean containsSql) {
        this.containsSql = containsSql;
    }

    /** 取得 sqlSecurity 对应的 SQLExpr 子结构。 */
    public SQLExpr getSqlSecurity() {
        return sqlSecurity;
    }

    /** 设置 sqlSecurity，并把传入子节点的父引用指向当前 SQLAlterProcedureStatement，使其能回溯所属语法结构。 */
    public void setSqlSecurity(SQLExpr sqlSecurity) {
        if (sqlSecurity != null) {
            sqlSecurity.setParent(this);
        }
        this.sqlSecurity = sqlSecurity;
    }

    /** 取得注释对应的 SQLExpr 子结构。 */
    public SQLExpr getComment() {
        return comment;
    }

    /** 设置注释，并把传入子节点的父引用指向当前 SQLAlterProcedureStatement，使其能回溯所属语法结构。 */
    public void setComment(SQLExpr comment) {
        if (comment != null) {
            comment.setParent(this);
        }
        this.comment = comment;
    }

    /** 返回 DDLObjectType.PROCEDURE 这一固定标识。 */
    @Override
    public DDLObjectType getDDLObjectType() {
        return DDLObjectType.PROCEDURE;
    }
}
