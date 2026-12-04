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

import java.io.Serializable;
import java.util.Arrays;
import java.util.List;

/** 通用 SQL 的 BETWEEN 表达式节点，保存 testExpr、否定标志、beginExpr 等。 */
public class SQLBetweenExpr extends SQLExprImpl implements SQLReplaceable, Serializable {
    private static final long serialVersionUID = 1L;
    public SQLExpr testExpr;
    private boolean not;
    public SQLExpr beginExpr;
    public SQLExpr endExpr;
    public SQLBetweenExpr() {
    }

    /** 构造 SQLBetweenExpr 的副本，testExpr、beginExpr、endExpr 使用各自的 clone 复制。 */
    public SQLBetweenExpr clone() {
        SQLBetweenExpr x = new SQLBetweenExpr();
        if (testExpr != null) {
            x.setTestExpr(testExpr.clone());
        }
        x.not = not;
        if (beginExpr != null) {
            x.setBeginExpr(beginExpr.clone());
        }
        if (endExpr != null) {
            x.setEndExpr(endExpr.clone());
        }
        x.setParenthesized(parenthesized);
        return x;
    }

    public SQLBetweenExpr(SQLExpr testExpr, SQLExpr beginExpr, SQLExpr endExpr) {
        setTestExpr(testExpr);
        setBeginExpr(beginExpr);
        setEndExpr(endExpr);
    }

    /** 初始化 SQLBetweenExpr，保存否定标志。 */
    public SQLBetweenExpr(SQLExpr testExpr, boolean not, SQLExpr beginExpr, SQLExpr endExpr) {
        this(testExpr, beginExpr, endExpr);
        this.not = not;
    }

    /** 将当前 SQLBetweenExpr 交给 SQLASTVisitor，最后回调 endVisit。 */
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            if (this.testExpr != null) {
                this.testExpr.accept(visitor);
            }

            if (this.beginExpr != null) {
                this.beginExpr.accept(visitor);
            }

            if (this.endExpr != null) {
                this.endExpr.accept(visitor);
            }
        }
        visitor.endVisit(this);
    }

    /** 以子节点列表形式暴露 testExpr，供外部统一遍历。 */
    public List<SQLObject> getChildren() {
        return Arrays.<SQLObject>asList(this.testExpr, beginExpr, this.endExpr);
    }

    /** 取得 testExpr 对应的 SQLExpr 子结构。 */
    public SQLExpr getTestExpr() {
        return this.testExpr;
    }

    /** 设置 testExpr，并把传入子节点的父引用指向当前 SQLBetweenExpr，使其能回溯所属语法结构。 */
    public void setTestExpr(SQLExpr testExpr) {
        if (testExpr != null) {
            testExpr.setParent(this);
        }
        this.testExpr = testExpr;
    }

    /** 读取否定标志，结果来自当前对象的 not 字段。 */
    public boolean isNot() {
        return this.not;
    }

    /** 更新否定标志，后续读取使用当前字段 not。 */
    public void setNot(boolean not) {
        this.not = not;
    }

    /** 取得 beginExpr 对应的 SQLExpr 子结构。 */
    public SQLExpr getBeginExpr() {
        return this.beginExpr;
    }

    /** 设置 beginExpr，并把传入子节点的父引用指向当前 SQLBetweenExpr，使其能回溯所属语法结构。 */
    public void setBeginExpr(SQLExpr beginExpr) {
        if (beginExpr != null) {
            beginExpr.setParent(this);
        }
        this.beginExpr = beginExpr;
    }

    /** 取得 endExpr 对应的 SQLExpr 子结构。 */
    public SQLExpr getEndExpr() {
        return this.endExpr;
    }

    /** 设置 endExpr，并把传入子节点的父引用指向当前 SQLBetweenExpr，使其能回溯所属语法结构。 */
    public void setEndExpr(SQLExpr endExpr) {
        if (endExpr != null) {
            endExpr.setParent(this);
        }
        this.endExpr = endExpr;
    }

    /** 按 beginExpr、endExpr、testExpr 组合哈希值，供基于哈希的集合使用。 */
    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((beginExpr == null) ? 0 : beginExpr.hashCode());
        result = prime * result + ((endExpr == null) ? 0 : endExpr.hashCode());
        result = prime * result + (not ? 1231 : 1237);
        result = prime * result + ((testExpr == null) ? 0 : testExpr.hashCode());
        return result;
    }

    /** 比较节点时使用 beginExpr、endExpr、否定标志等。 */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null) {
            return false;
        }
        if (getClass() != obj.getClass()) {
            return false;
        }
        SQLBetweenExpr other = (SQLBetweenExpr) obj;
        if (beginExpr == null) {
            if (other.beginExpr != null) {
                return false;
            }
        } else if (!beginExpr.equals(other.beginExpr)) {
            return false;
        }
        if (endExpr == null) {
            if (other.endExpr != null) {
                return false;
            }
        } else if (!endExpr.equals(other.endExpr)) {
            return false;
        }
        if (not != other.not) {
            return false;
        }
        if (testExpr == null) {
            if (other.testExpr != null) {
                return false;
            }
        } else if (!testExpr.equals(other.testExpr)) {
            return false;
        }
        return true;
    }

    @Override
    public SQLDataType computeDataType() {
        return SQLBooleanExpr.DATA_TYPE;
    }

    /** 按原子节点引用定位可替换项，可更新 testExpr、beginExpr、endExpr。 */
    @Override
    public boolean replace(SQLExpr expr, SQLExpr target) {
        if (expr == testExpr) {
            setTestExpr(target);
            return true;
        }

        if (expr == beginExpr) {
            setBeginExpr(target);
            return true;
        }

        if (expr == endExpr) {
            setEndExpr(target);
            return true;
        }

        return false;
    }
}
