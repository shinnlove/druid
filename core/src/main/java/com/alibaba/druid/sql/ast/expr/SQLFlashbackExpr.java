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

import com.alibaba.druid.sql.ast.*;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.Collections;
import java.util.List;

/**
 * 通用 SQL 的 FLASHBACK 表达式节点，保存类型标记、表达式。
 *
 * Created by wenshao on 14/06/2017.
 */
public class SQLFlashbackExpr extends SQLExprImpl implements SQLReplaceable {
    private Type type;
    private SQLExpr expr;

    public SQLFlashbackExpr() {
    }

    /** 初始化 SQLFlashbackExpr，保存类型标记。 */
    public SQLFlashbackExpr(Type type, SQLExpr expr) {
        this.type = type;
        this.setExpr(expr);
    }

    /** 读取类型标记，结果来自当前对象的 type 字段。 */
    public Type getType() {
        return type;
    }

    /** 更新类型标记，后续读取使用当前字段 type。 */
    public void setType(Type type) {
        this.type = type;
    }

    /** 取得表达式对应的 SQLExpr 子结构。 */
    public SQLExpr getExpr() {
        return expr;
    }

    /** 设置表达式，并把传入子节点的父引用指向当前 SQLFlashbackExpr，使其能回溯所属语法结构。 */
    public void setExpr(SQLExpr expr) {
        if (expr != null) {
            expr.setParent(this);
        }
        this.expr = expr;
    }

    /** 按原子节点引用定位可替换项，可更新表达式。 */
    @Override
    public boolean replace(SQLExpr expr, SQLExpr target) {
        if (this.expr == expr) {
            setExpr((SQLName) target);
            return true;
        }
        return false;
    }

    /** 将当前 SQLFlashbackExpr 交给 SQLASTVisitor，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            if (this.expr != null) {
                this.expr.accept(visitor);
            }
        }
        visitor.endVisit(this);
    }

    /** 以子节点列表形式暴露表达式，供外部统一遍历。 */
    @Override
    public List<SQLObject> getChildren() {
        return Collections.<SQLObject>singletonList(expr);
    }

    /** 构造 SQLFlashbackExpr 的副本，表达式使用各自的 clone 复制。 */
    public SQLFlashbackExpr clone() {
        SQLFlashbackExpr x = new SQLFlashbackExpr();
        x.type = this.type;
        if (expr != null) {
            x.setExpr(expr.clone());
        }
        return x;
    }

    /** 比较节点时使用类型标记、表达式。 */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        SQLFlashbackExpr that = (SQLFlashbackExpr) o;

        if (type != that.type) {
            return false;
        }
        return expr != null ? expr.equals(that.expr) : that.expr == null;
    }

    /** 按类型标记、表达式组合哈希值，供基于哈希的集合使用。 */
    @Override
    public int hashCode() {
        int result = type != null ? type.hashCode() : 0;
        result = 31 * result + (expr != null ? expr.hashCode() : 0);
        return result;
    }

    /** 列举通用 SQL 节点的 Type 取值，包括 SCN、TIMESTAMP。 */
    public static enum Type {
        SCN, TIMESTAMP
    }
}
