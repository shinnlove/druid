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

import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.dialect.oracle.ast.OracleSQLObjectImpl;
import com.alibaba.druid.sql.dialect.oracle.visitor.OracleASTVisitor;

/** oracle 方言的 SELECT RESTRICTION 语法节点，保存约束。 */
public abstract class OracleSelectRestriction extends OracleSQLObjectImpl {
    protected SQLName constraint;

    public OracleSelectRestriction() {
    }

    /** 取得约束对应的 SQLName 子结构。 */
    public SQLName getConstraint() {
        return constraint;
    }

    /** 设置约束，并把传入子节点的父引用指向当前 OracleSelectRestriction，使其能回溯所属语法结构。 */
    public void setConstraint(SQLName constraint) {
        if (constraint != null) {
            constraint.setParent(this);
        }
        this.constraint = constraint;
    }

    /** oracle 方言的 CHECK OPTION 语法节点。 */
    public static class CheckOption extends OracleSelectRestriction {
        public CheckOption() {
        }

        /** 将当前 CheckOption 交给 OracleASTVisitor。访问器要求继续时，依次访问约束，最后回调 endVisit。 */
        @Override
        public void accept0(OracleASTVisitor visitor) {
            if (visitor.visit(this)) {
                acceptChild(visitor, this.constraint);
            }

            visitor.endVisit(this);
        }

        /** 构造 CheckOption 的副本，约束使用各自的 clone 复制。 */
        @Override
        public CheckOption clone() {
            CheckOption x = new CheckOption();
            if (constraint != null) {
                x.setConstraint(constraint.clone());
            }
            return x;
        }
    }

    /** oracle 方言的 READ ONLY 语法节点。 */
    public static class ReadOnly extends OracleSelectRestriction {
        public ReadOnly() {
        }

        /** 将当前 ReadOnly 交给 OracleASTVisitor，最后回调 endVisit。 */
        @Override
        public void accept0(OracleASTVisitor visitor) {
            visitor.visit(this);

            visitor.endVisit(this);
        }

        /** 构造 ReadOnly 的副本，将当前实现选择保留的内容带入返回节点。 */
        @Override
        public ReadOnly clone() {
            ReadOnly x = new ReadOnly();
            return x;
        }
    }

}
