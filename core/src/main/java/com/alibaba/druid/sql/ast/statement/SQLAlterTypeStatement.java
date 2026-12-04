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
import com.alibaba.druid.sql.ast.SQLObject;
import com.alibaba.druid.sql.ast.SQLStatementImpl;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.Collections;
import java.util.List;

/** 通用 SQL 的 ALTER TYPE 语句节点，保存名称节点、compile、debug 等。 */
public class SQLAlterTypeStatement extends SQLStatementImpl {
    private SQLName name;

    private boolean compile;
    private boolean debug;
    private boolean body;
    private boolean reuseSettings;

    /** 取得名称节点对应的 SQLName 子结构。 */
    public SQLName getName() {
        return name;
    }

    /** 设置名称节点，并把传入子节点的父引用指向当前 SQLAlterTypeStatement，使其能回溯所属语法结构。 */
    public void setName(SQLName name) {
        if (name != null) {
            name.setParent(this);
        }
        this.name = name;
    }

    /** 读取 SQLAlterTypeStatement 上保存的 compile 标志。 */
    public boolean isCompile() {
        return compile;
    }

    /** 将 compile 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setCompile(boolean compile) {
        this.compile = compile;
    }

    /** 读取 SQLAlterTypeStatement 上保存的 debug 标志。 */
    public boolean isDebug() {
        return debug;
    }

    /** 将 debug 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setDebug(boolean debug) {
        this.debug = debug;
    }

    /** 读取主体，结果来自当前对象的 body 字段。 */
    public boolean isBody() {
        return body;
    }

    /** 更新主体，后续读取使用当前字段 body。 */
    public void setBody(boolean body) {
        this.body = body;
    }

    /** 读取 SQLAlterTypeStatement 上保存的 reuseSettings 标志。 */
    public boolean isReuseSettings() {
        return reuseSettings;
    }

    /** 将 reuseSettings 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setReuseSettings(boolean reuseSettings) {
        this.reuseSettings = reuseSettings;
    }

    /** 将当前 SQLAlterTypeStatement 交给 SQLASTVisitor。访问器要求继续时，依次访问名称节点，最后回调 endVisit。 */
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, name);
        }
        visitor.endVisit(this);
    }

    /** 以子节点列表形式暴露名称节点，供外部统一遍历。 */
    @Override
    public List<SQLObject> getChildren() {
        return Collections.<SQLObject>singletonList(this.name);
    }
}
