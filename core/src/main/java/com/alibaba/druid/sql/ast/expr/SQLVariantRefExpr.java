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
package com.alibaba.druid.sql.ast.expr;

import com.alibaba.druid.sql.ast.SQLExprImpl;
import com.alibaba.druid.sql.ast.SQLObject;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** 通用 SQL 的 VARIANT REF 表达式节点，保存名称节点、全局标志、会话标志等。 */
public class SQLVariantRefExpr extends SQLExprImpl {
    private String name;

    private boolean global;
    private boolean session;
    private boolean templateParameter;
    private boolean hasPrefixComma;

    private int index = -1;

    /** 初始化 SQLVariantRefExpr，保存名称节点、templateParameter、hasPrefixComma。 */
    public SQLVariantRefExpr(String name) {
        this.name = name;
        if (name.startsWith("${") && name.endsWith("}")) {
            this.templateParameter = true;
        } else {
            this.templateParameter = false;
        }
        this.hasPrefixComma = true;
    }

    /** 初始化 SQLVariantRefExpr，保存名称节点、父节点、templateParameter 等。 */
    public SQLVariantRefExpr(String name, SQLObject parent) {
        this.name = name;
        this.parent = parent;
        if (name.startsWith("${") && name.endsWith("}")) {
            this.templateParameter = true;
        } else {
            this.templateParameter = false;
        }
        this.hasPrefixComma = true;
    }

    /** 以 name, global, false 委托给同类构造入口，复用其初始化逻辑。 */
    public SQLVariantRefExpr(String name, boolean global) {
        this(name, global, false);
    }

    /** 初始化 SQLVariantRefExpr，保存名称节点、全局标志、会话标志。 */
    public SQLVariantRefExpr(String name, boolean global, boolean session) {
        this.name = name;
        this.global = global;
        this.session = session;
    }

    public SQLVariantRefExpr() {
    }

    /** 读取索引，结果来自当前对象的 index 字段。 */
    public int getIndex() {
        return index;
    }

    /** 更新索引，后续读取使用当前字段 index。 */
    public void setIndex(int index) {
        this.index = index;
    }

    /** 读取名称节点，结果来自当前对象的 name 字段。 */
    public String getName() {
        return this.name;
    }

    /** 更新名称节点，后续读取使用当前字段 name。 */
    public void setName(String name) {
        this.name = name;
    }

    /** 读取 SQLVariantRefExpr 上保存的 templateParameter 标志。 */
    public boolean isTemplateParameter() {
        return templateParameter;
    }

    /** 更新 templateParameter，同一字段也在 SQLVariantRefExpr 中使用。 */
    public void setTemplateParameter(boolean templateParameter) {
        this.templateParameter = templateParameter;
    }

    /** 读取 SQLVariantRefExpr 上保存的 hasPrefixComma 标志。 */
    public boolean isHasPrefixComma() {
        return hasPrefixComma;
    }

    /** 更新 hasPrefixComma，同一字段也在 SQLVariantRefExpr 中使用。 */
    public void setHasPrefixComma(boolean hasPrefixComma) {
        this.hasPrefixComma = hasPrefixComma;
    }

    /** 由 buf.append 完成当前操作。 */
    public void output(StringBuilder buf) {
        buf.append(this.name);
    }

    /** 将当前 SQLVariantRefExpr 交给 SQLASTVisitor，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        visitor.visit(this);

        visitor.endVisit(this);
    }

    /** 按名称节点组合哈希值，供基于哈希的集合使用。 */
    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((name == null) ? 0 : name.hashCode());
        return result;
    }

    /** 比较节点时使用名称节点。 */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null) {
            return false;
        }
        if (!(obj instanceof SQLVariantRefExpr)) {
            return false;
        }
        SQLVariantRefExpr other = (SQLVariantRefExpr) obj;
        if (name == null) {
            if (other.name != null) {
                return false;
            }
        } else if (!name.equals(other.name)) {
            return false;
        }
        return true;
    }

    /** 读取全局标志，结果来自当前对象的 global 字段。 */
    public boolean isGlobal() {
        return global;
    }

    /** 更新全局标志，后续读取使用当前字段 global。 */
    public void setGlobal(boolean global) {
        this.global = global;
    }

    /** 读取会话标志，结果来自当前对象的 session 字段。 */
    public boolean isSession() {
        return session;
    }

    /** 更新会话标志，后续读取使用当前字段 session。 */
    public void setSession(boolean session) {
        this.session = session;
    }

    /** 构造 SQLVariantRefExpr 的副本，将当前实现选择保留的内容带入返回节点。 */
    public SQLVariantRefExpr clone() {
        SQLVariantRefExpr var = new SQLVariantRefExpr(name, global, session);

        if (attributes != null) {
            var.attributes = new HashMap<String, Object>(attributes.size());
            for (Map.Entry<String, Object> entry : attributes.entrySet()) {
                String k = entry.getKey();
                Object v = entry.getValue();

                if (v instanceof SQLObject) {
                    var.attributes.put(k, ((SQLObject) v).clone());
                } else {
                    var.attributes.put(k, v);
                }
            }
        }

        var.index = index;
        return var;
    }

    /** 由 Collections.emptyList 完成返回值计算。 */
    @Override
    public List<SQLObject> getChildren() {
        return Collections.emptyList();
    }
}
