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

/** 通用 SQL 的 SEQUENCE 表达式节点，保存序列名、函数节点。 */
public class SQLSequenceExpr extends SQLExprImpl implements SQLReplaceable {
    private SQLName sequence;
    private Function function;

    public SQLSequenceExpr() {
    }

    /** 初始化 SQLSequenceExpr，保存序列名、函数节点。 */
    public SQLSequenceExpr(SQLName sequence, Function function) {
        this.sequence = sequence;
        this.function = function;
    }

    /** 构造 SQLSequenceExpr 的副本，序列名使用各自的 clone 复制。 */
    public SQLSequenceExpr clone() {
        SQLSequenceExpr x = new SQLSequenceExpr();
        if (sequence != null) {
            x.setSequence(sequence.clone());
        }
        x.function = function;
        return x;
    }

    /** 将当前 SQLSequenceExpr 交给 SQLASTVisitor，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            if (this.sequence != null) {
                this.sequence.accept(visitor);
            }
        }
        visitor.endVisit(this);
    }

    /** 按原子节点引用定位可替换项，可更新序列名。 */
    @Override
    public boolean replace(SQLExpr expr, SQLExpr target) {
        if (this.sequence == expr) {
            setSequence((SQLName) target);
            return true;
        }
        return false;
    }

    /** 列举通用 SQL 节点的 Function 取值，包括 NextVal、CurrVal、PrevVal。 */
    public static enum Function {
        NextVal("NEXTVAL"), CurrVal("CURRVAL"), PrevVal("PREVVAL");

        public final String name;
        public final String nameLCase;

        /** 初始化 Function，保存名称节点。 */
        private Function(String name) {
            this.name = name;
            this.nameLCase = name.toLowerCase();
        }
    }

    /** 以子节点列表形式暴露序列名，供外部统一遍历。 */
    public List<SQLObject> getChildren() {
        return Collections.<SQLObject>singletonList(sequence);
    }

    /** 取得序列名对应的 SQLName 子结构。 */
    public SQLName getSequence() {
        return sequence;
    }

    /** 把传入的 SQLName 直接保存为序列名。 */
    public void setSequence(SQLName sequence) {
        this.sequence = sequence;
    }

    /** 读取函数节点，结果来自当前对象的 function 字段。 */
    public Function getFunction() {
        return function;
    }

    /** 更新函数节点，后续读取使用当前字段 function。 */
    public void setFunction(Function function) {
        this.function = function;
    }

    /** 按函数节点、序列名组合哈希值，供基于哈希的集合使用。 */
    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((function == null) ? 0 : function.hashCode());
        result = prime * result + ((sequence == null) ? 0 : sequence.hashCode());
        return result;
    }

    /** 比较节点时使用函数节点、序列名。 */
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
        SQLSequenceExpr other = (SQLSequenceExpr) obj;
        if (function != other.function) {
            return false;
        }
        if (sequence == null) {
            if (other.sequence != null) {
                return false;
            }
        } else if (!sequence.equals(other.sequence)) {
            return false;
        }
        return true;
    }

}
