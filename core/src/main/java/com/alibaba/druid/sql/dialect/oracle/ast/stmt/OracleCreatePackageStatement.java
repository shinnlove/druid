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
package com.alibaba.druid.sql.dialect.oracle.ast.stmt;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.SQLStatement;
import com.alibaba.druid.sql.ast.statement.SQLCreateStatement;
import com.alibaba.druid.sql.dialect.oracle.visitor.OracleASTVisitor;

import java.util.ArrayList;
import java.util.List;

/**
 * oracle 方言的 CREATE PACKAGE 语句节点，保存 orReplace、名称节点、主体等。
 *
 * Created by wenshao on 23/05/2017.
 */
public class OracleCreatePackageStatement extends OracleStatementImpl implements SQLCreateStatement {
    private boolean orReplace;
    private SQLName name;

    private boolean body;

    private final List<SQLStatement> statements = new ArrayList<SQLStatement>();

    public OracleCreatePackageStatement() {
        super.setDbType(DbType.oracle);
    }

    /** 将当前 OracleCreatePackageStatement 交给 OracleASTVisitor。访问器要求继续时，依次访问名称节点、语句列表，最后回调 endVisit。 */
    @Override
    public void accept0(OracleASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, name);
            acceptChild(visitor, statements);
        }
        visitor.endVisit(this);
    }

    /** 构造 OracleCreatePackageStatement 的副本，名称节点、stmt 使用各自的 clone 复制。 */
    public OracleCreatePackageStatement clone() {
        OracleCreatePackageStatement x = new OracleCreatePackageStatement();

        x.orReplace = orReplace;
        if (name != null) {
            x.setName(name.clone());
        }
        x.body = body;

        for (SQLStatement stmt : statements) {
            SQLStatement s2 = stmt.clone();
            s2.setParent(x);
            x.statements.add(s2);
        }

        return x;
    }

    /** 读取 OracleCreatePackageStatement 上保存的 orReplace 标志。 */
    public boolean isOrReplace() {
        return orReplace;
    }

    /** 将 orReplace 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setOrReplace(boolean orReplace) {
        this.orReplace = orReplace;
    }

    /** 读取主体，结果来自当前对象的 body 字段。 */
    public boolean isBody() {
        return body;
    }

    /** 更新主体，后续读取使用当前字段 body。 */
    public void setBody(boolean body) {
        this.body = body;
    }

    /** 取得名称节点对应的 SQLName 子结构。 */
    public SQLName getName() {
        return name;
    }

    /** 设置名称节点，并把传入子节点的父引用指向当前 OracleCreatePackageStatement，使其能回溯所属语法结构。 */
    public void setName(SQLName name) {
        if (name != null) {
            name.setParent(this);
        }
        this.name = name;
    }

    /** 返回对象持有的 statements 集合，调用方取得的是同一个容器引用。 */
    public List<SQLStatement> getStatements() {
        return statements;
    }
}
