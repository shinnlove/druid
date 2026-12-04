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

import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.SQLParameter;
import com.alibaba.druid.sql.ast.SQLStatement;
import com.alibaba.druid.sql.ast.SQLStatementImpl;
import com.alibaba.druid.sql.ast.expr.SQLCharExpr;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** 通用 SQL 的 CREATE PROCEDURE 语句节点，保存 definer、create、orReplace 等。 */
public class SQLCreateProcedureStatement extends SQLStatementImpl implements SQLCreateStatement {
    private SQLName definer;

    private boolean create = true;
    private boolean orReplace;
    private SQLName name;
    private SQLStatement block;
    private List<SQLParameter> parameters = new ArrayList<SQLParameter>();

    // for oracle
    private String javaCallSpec;

    private SQLName authid;

    // for mysql
    private boolean deterministic;
    private boolean containsSql;
    private boolean noSql;
    private boolean readSqlData;
    private boolean modifiesSqlData;
    private boolean languageSql;

    private String wrappedSource;

    private SQLCharExpr comment;

    /** 将当前 SQLCreateProcedureStatement 交给 SQLASTVisitor。访问器要求继续时，依次访问 definer、名称节点、参数列表、block 等，最后回调 endVisit。 */
    @Override
    public void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, definer);
            acceptChild(visitor, name);
            acceptChild(visitor, parameters);
            acceptChild(visitor, block);
            acceptChild(visitor, comment);
        }
        visitor.endVisit(this);
    }

    /** 返回对象持有的 parameters 集合，调用方取得的是同一个容器引用。 */
    public List<SQLParameter> getParameters() {
        return parameters;
    }

    /** 更新参数列表，后续读取使用当前字段 parameters。 */
    public void setParameters(List<SQLParameter> parameters) {
        this.parameters = parameters;
    }

    /** 取得名称节点对应的 SQLName 子结构。 */
    public SQLName getName() {
        return name;
    }

    /** 把传入的 SQLName 直接保存为名称节点。 */
    public void setName(SQLName name) {
        this.name = name;
    }

    /** 取得 block 对应的 SQLStatement 子结构。 */
    public SQLStatement getBlock() {
        return block;
    }

    /** 设置 block，并把传入子节点的父引用指向当前 SQLCreateProcedureStatement，使其能回溯所属语法结构。 */
    public void setBlock(SQLStatement block) {
        if (block != null) {
            block.setParent(this);
        }
        this.block = block;
    }

    /** 取得 authid 对应的 SQLName 子结构。 */
    public SQLName getAuthid() {
        return authid;
    }

    /** 设置 authid，并把传入子节点的父引用指向当前 SQLCreateProcedureStatement，使其能回溯所属语法结构。 */
    public void setAuthid(SQLName authid) {
        if (authid != null) {
            authid.setParent(this);
        }
        this.authid = authid;
    }

    /** 读取 SQLCreateProcedureStatement 上保存的 orReplace 标志。 */
    public boolean isOrReplace() {
        return orReplace;
    }

    /** 将 orReplace 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setOrReplace(boolean orReplace) {
        this.orReplace = orReplace;
    }

    /** 取得 definer 对应的 SQLName 子结构。 */
    public SQLName getDefiner() {
        return definer;
    }

    /** 把传入的 SQLName 直接保存为 definer。 */
    public void setDefiner(SQLName definer) {
        this.definer = definer;
    }

    /** 读取 SQLCreateProcedureStatement 上保存的 create 标志。 */
    public boolean isCreate() {
        return create;
    }

    /** 将 create 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setCreate(boolean create) {
        this.create = create;
    }

    public String getJavaCallSpec() {
        return javaCallSpec;
    }

    /** 将 javaCallSpec 文本保存在当前语法节点上，供访问该节点时读取。 */
    public void setJavaCallSpec(String javaCallSpec) {
        this.javaCallSpec = javaCallSpec;
    }

    /** 读取 SQLCreateProcedureStatement 上保存的 deterministic 标志。 */
    public boolean isDeterministic() {
        return deterministic;
    }

    /** 将 deterministic 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setDeterministic(boolean deterministic) {
        this.deterministic = deterministic;
    }

    /** 读取 SQLCreateProcedureStatement 上保存的 containsSql 标志。 */
    public boolean isContainsSql() {
        return containsSql;
    }

    /** 将 containsSql 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setContainsSql(boolean containsSql) {
        this.containsSql = containsSql;
    }

    /** 读取 SQLCreateProcedureStatement 上保存的 noSql 标志。 */
    public boolean isNoSql() {
        return noSql;
    }

    /** 将 noSql 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setNoSql(boolean noSql) {
        this.noSql = noSql;
    }

    /** 读取 SQLCreateProcedureStatement 上保存的 readSqlData 标志。 */
    public boolean isReadSqlData() {
        return readSqlData;
    }

    /** 将 readSqlData 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setReadSqlData(boolean readSqlData) {
        this.readSqlData = readSqlData;
    }

    /** 读取 SQLCreateProcedureStatement 上保存的 modifiesSqlData 标志。 */
    public boolean isModifiesSqlData() {
        return modifiesSqlData;
    }

    /** 将 modifiesSqlData 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setModifiesSqlData(boolean modifiesSqlData) {
        this.modifiesSqlData = modifiesSqlData;
    }

    public SQLParameter findParameter(long hash) {
        for (SQLParameter param : this.parameters) {
            if (param.getName().nameHashCode64() == hash) {
                return param;
            }
        }

        return null;
    }

    /** 读取 SQLCreateProcedureStatement 上保存的 languageSql 标志。 */
    public boolean isLanguageSql() {
        return languageSql;
    }

    /** 将 languageSql 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setLanguageSql(boolean languageSql) {
        this.languageSql = languageSql;
    }

    /** 取得注释对应的 SQLCharExpr 子结构。 */
    public SQLCharExpr getComment() {
        return comment;
    }

    /** 设置注释，并把传入子节点的父引用指向当前 SQLCreateProcedureStatement，使其能回溯所属语法结构。 */
    public void setComment(SQLCharExpr comment) {
        if (comment != null) {
            comment.setParent(this);
        }
        this.comment = comment;
    }

    public String getWrappedSource() {
        return wrappedSource;
    }

    /** 将 wrappedSource 文本保存在当前语法节点上，供访问该节点时读取。 */
    public void setWrappedSource(String wrappedSource) {
        this.wrappedSource = wrappedSource;
    }
}
