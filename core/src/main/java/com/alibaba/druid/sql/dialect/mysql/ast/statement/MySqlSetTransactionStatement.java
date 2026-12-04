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
package com.alibaba.druid.sql.dialect.mysql.ast.statement;

import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.dialect.mysql.visitor.MySqlASTVisitor;

/** mysql 方言的 SET TRANSACTION 语句节点，保存全局标志、会话标志、local 等。 */
public class MySqlSetTransactionStatement extends MySqlStatementImpl {
    private Boolean global;

    private Boolean session;
    private boolean local;

    private String isolationLevel;
    private String accessModel;

    private SQLExpr policy;

    /** 将当前 MySqlSetTransactionStatement 交给 MySqlASTVisitor，最后回调 endVisit。 */
    public void accept0(MySqlASTVisitor visitor) {
        visitor.visit(this);
        visitor.endVisit(this);
    }

    /** 读取全局标志，结果来自当前对象的 global 字段。 */
    public Boolean getGlobal() {
        return global;
    }

    /** 更新全局标志，后续读取使用当前字段 global。 */
    public void setGlobal(Boolean global) {
        this.global = global;
    }

    /** 读取 MySqlSetTransactionStatement 保存的 isolationLevel 字符串。 */
    public String getIsolationLevel() {
        return isolationLevel;
    }

    /** 将 isolationLevel 文本保存在当前语法节点上，供访问该节点时读取。 */
    public void setIsolationLevel(String isolationLevel) {
        this.isolationLevel = isolationLevel;
    }

    /** 读取 MySqlSetTransactionStatement 保存的 accessModel 字符串。 */
    public String getAccessModel() {
        return accessModel;
    }

    /** 将 accessModel 文本保存在当前语法节点上，供访问该节点时读取。 */
    public void setAccessModel(String accessModel) {
        this.accessModel = accessModel;
    }

    /** 读取会话标志，结果来自当前对象的 session 字段。 */
    public Boolean getSession() {
        return session;
    }

    /** 更新会话标志，后续读取使用当前字段 session。 */
    public void setSession(Boolean session) {
        this.session = session;
    }

    /** 读取 MySqlSetTransactionStatement 上保存的 local 标志。 */
    public boolean isLocal() {
        return local;
    }

    /** 将 local 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setLocal(boolean local) {
        this.local = local;
    }

    /** 取得 policy 对应的 SQLExpr 子结构。 */
    public SQLExpr getPolicy() {
        return policy;
    }

    /** 设置 policy，并把传入子节点的父引用指向当前 MySqlSetTransactionStatement，使其能回溯所属语法结构。 */
    public void setPolicy(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.policy = x;
    }
}
