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

import com.alibaba.druid.sql.ast.SQLDataType;
import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.SQLParameter;
import com.alibaba.druid.sql.ast.statement.SQLCreateStatement;
import com.alibaba.druid.sql.dialect.oracle.visitor.OracleASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** oracle 方言的 CREATE TYPE 语句节点，保存 orReplace、名称节点、authId 等。 */
public class OracleCreateTypeStatement extends OracleStatementImpl implements SQLCreateStatement {
    private boolean orReplace;
    private SQLName name;
    private SQLName authId;
    private boolean force;
    private SQLName oid;
    private boolean body;
    private boolean object;
    private boolean paren;
    private Boolean isFinal;
    private Boolean instantiable;

    private SQLName under;

    private List<SQLParameter> parameters = new ArrayList<SQLParameter>();

    private SQLDataType tableOf;
    private SQLDataType indexBy;

    private SQLExpr varraySizeLimit;
    private SQLDataType varrayDataType;

    private String wrappedSource;

    /** 将当前 OracleCreateTypeStatement 交给 OracleASTVisitor。访问器要求继续时，依次访问名称节点、authId、oid、under 等，最后回调 endVisit。 */
    @Override
    public void accept0(OracleASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, name);
            acceptChild(visitor, authId);
            acceptChild(visitor, oid);
            acceptChild(visitor, under);
            acceptChild(visitor, parameters);
            acceptChild(visitor, tableOf);
            acceptChild(visitor, varraySizeLimit);
            acceptChild(visitor, varrayDataType);
        }
        visitor.endVisit(this);
    }

    /** 取得名称节点对应的 SQLName 子结构。 */
    public SQLName getName() {
        return name;
    }

    /** 设置名称节点，并把传入子节点的父引用指向当前 OracleCreateTypeStatement，使其能回溯所属语法结构。 */
    public void setName(SQLName name) {
        if (name != null) {
            name.setParent(this);
        }
        this.name = name;
    }

    /** 读取 OracleCreateTypeStatement 上保存的 orReplace 标志。 */
    public boolean isOrReplace() {
        return orReplace;
    }

    /** 将 orReplace 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setOrReplace(boolean orReplace) {
        this.orReplace = orReplace;
    }

    /** 读取 OracleCreateTypeStatement 上保存的 force 标志。 */
    public boolean isForce() {
        return force;
    }

    /** 将 force 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setForce(boolean force) {
        this.force = force;
    }

    /** 取得 oid 对应的 SQLName 子结构。 */
    public SQLName getOid() {
        return oid;
    }

    /** 设置 oid，并把传入子节点的父引用指向当前 OracleCreateTypeStatement，使其能回溯所属语法结构。 */
    public void setOid(SQLName x) {
        if (x != null) {
            x.setParent(this);
        }
        this.oid = x;
    }

    /** 取得 authId 对应的 SQLName 子结构。 */
    public SQLName getAuthId() {
        return authId;
    }

    /** 设置 authId，并把传入子节点的父引用指向当前 OracleCreateTypeStatement，使其能回溯所属语法结构。 */
    public void setAuthId(SQLName x) {
        if (x != null) {
            x.setParent(this);
        }
        this.authId = x;
    }

    /** 返回对象持有的 parameters 集合，调用方取得的是同一个容器引用。 */
    public List<SQLParameter> getParameters() {
        return parameters;
    }

    /** 读取主体，结果来自当前对象的 body 字段。 */
    public boolean isBody() {
        return body;
    }

    /** 更新主体，后续读取使用当前字段 body。 */
    public void setBody(boolean body) {
        this.body = body;
    }

    /** 读取 OracleCreateTypeStatement 上保存的 isFinal 标志。 */
    public Boolean getFinal() {
        return isFinal;
    }

    /** 将 isFinal 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setFinal(boolean aFinal) {
        isFinal = aFinal;
    }

    /** 读取 OracleCreateTypeStatement 上保存的 instantiable 标志。 */
    public Boolean getInstantiable() {
        return instantiable;
    }

    /** 将 instantiable 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setInstantiable(boolean instantiable) {
        this.instantiable = instantiable;
    }

    /** 取得 tableOf 对应的 SQLDataType 子结构。 */
    public SQLDataType getTableOf() {
        return tableOf;
    }

    /** 设置 tableOf，并把传入子节点的父引用指向当前 OracleCreateTypeStatement，使其能回溯所属语法结构。 */
    public void setTableOf(SQLDataType x) {
        if (x != null) {
            x.setParent(this);
        }
        this.tableOf = x;
    }

    /** 取得 indexBy 对应的 SQLDataType 子结构。 */
    public SQLDataType getIndexBy() {
        return indexBy;
    }

    /** 设置 indexBy，并把传入子节点的父引用指向当前 OracleCreateTypeStatement，使其能回溯所属语法结构。 */
    public void setIndexBy(SQLDataType x) {
        if (x != null) {
            x.setParent(this);
        }
        this.indexBy = x;
    }

    /** 取得 varraySizeLimit 对应的 SQLExpr 子结构。 */
    public SQLExpr getVarraySizeLimit() {
        return varraySizeLimit;
    }

    /** 设置 varraySizeLimit，并把传入子节点的父引用指向当前 OracleCreateTypeStatement，使其能回溯所属语法结构。 */
    public void setVarraySizeLimit(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.varraySizeLimit = x;
    }

    /** 取得 varrayDataType 对应的 SQLDataType 子结构。 */
    public SQLDataType getVarrayDataType() {
        return varrayDataType;
    }

    /** 设置 varrayDataType，并把传入子节点的父引用指向当前 OracleCreateTypeStatement，使其能回溯所属语法结构。 */
    public void setVarrayDataType(SQLDataType x) {
        if (x != null) {
            x.setParent(this);
        }
        this.varrayDataType = x;
    }

    /** 取得 under 对应的 SQLName 子结构。 */
    public SQLName getUnder() {
        return under;
    }

    /** 设置 under，并把传入子节点的父引用指向当前 OracleCreateTypeStatement，使其能回溯所属语法结构。 */
    public void setUnder(SQLName x) {
        if (x != null) {
            x.setParent(this);
        }
        this.under = x;
    }

    /** 读取 OracleCreateTypeStatement 上保存的 object 标志。 */
    public boolean isObject() {
        return object;
    }

    /** 将 object 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setObject(boolean object) {
        this.object = object;
    }

    /** 读取 OracleCreateTypeStatement 上保存的 paren 标志。 */
    public boolean isParen() {
        return paren;
    }

    /** 将 paren 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setParen(boolean paren) {
        this.paren = paren;
    }

    public String getWrappedSource() {
        return wrappedSource;
    }

    /** 将 wrappedSource 文本保存在当前语法节点上，供访问该节点时读取。 */
    public void setWrappedSource(String wrappedSource) {
        this.wrappedSource = wrappedSource;
    }
}
