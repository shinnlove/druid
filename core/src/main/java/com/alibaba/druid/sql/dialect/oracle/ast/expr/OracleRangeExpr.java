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
package com.alibaba.druid.sql.dialect.oracle.ast.expr;

import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLObject;
import com.alibaba.druid.sql.dialect.oracle.ast.OracleSQLObjectImpl;
import com.alibaba.druid.sql.dialect.oracle.visitor.OracleASTVisitor;

import java.util.Arrays;
import java.util.List;

/** oracle 方言的 RANGE 表达式节点，保存 lowBound、upBound。 */
public class OracleRangeExpr extends OracleSQLObjectImpl implements SQLExpr {
    private SQLExpr lowBound;
    private SQLExpr upBound;

    public OracleRangeExpr() {
    }

    public OracleRangeExpr(SQLExpr lowBound, SQLExpr upBound) {
        setLowBound(lowBound);
        setUpBound(upBound);
    }

    /** 将当前 OracleRangeExpr 交给 OracleASTVisitor。访问器要求继续时，依次访问 lowBound、upBound，最后回调 endVisit。 */
    @Override
    public void accept0(OracleASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, lowBound);
            acceptChild(visitor, upBound);
        }
        visitor.endVisit(this);
    }

    /** 以子节点列表形式暴露 lowBound，供外部统一遍历。 */
    public List<SQLObject> getChildren() {
        return Arrays.<SQLObject>asList(this.lowBound, this.upBound);
    }

    /** 取得 lowBound 对应的 SQLExpr 子结构。 */
    public SQLExpr getLowBound() {
        return lowBound;
    }

    /** 设置 lowBound，并把传入子节点的父引用指向当前 OracleRangeExpr，使其能回溯所属语法结构。 */
    public void setLowBound(SQLExpr lowBound) {
        if (lowBound != null) {
            lowBound.setParent(this);
        }
        this.lowBound = lowBound;
    }

    /** 取得 upBound 对应的 SQLExpr 子结构。 */
    public SQLExpr getUpBound() {
        return upBound;
    }

    /** 设置 upBound，并把传入子节点的父引用指向当前 OracleRangeExpr，使其能回溯所属语法结构。 */
    public void setUpBound(SQLExpr upBound) {
        if (upBound != null) {
            upBound.setParent(this);
        }
        this.upBound = upBound;
    }

    /** 构造 OracleRangeExpr 的副本，lowBound、upBound 使用各自的 clone 复制。 */
    public OracleRangeExpr clone() {
        OracleRangeExpr x = new OracleRangeExpr();

        if (lowBound != null) {
            x.setLowBound(lowBound.clone());
        }

        if (upBound != null) {
            x.setUpBound(upBound.clone());
        }

        return x;
    }
}
