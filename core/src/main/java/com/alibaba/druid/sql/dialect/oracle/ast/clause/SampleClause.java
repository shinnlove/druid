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
package com.alibaba.druid.sql.dialect.oracle.ast.clause;

import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLReplaceable;
import com.alibaba.druid.sql.dialect.oracle.ast.OracleSQLObjectImpl;
import com.alibaba.druid.sql.dialect.oracle.visitor.OracleASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** oracle 方言的 SAMPLE 语法节点，保存 block、percent、seedValue。 */
public class SampleClause extends OracleSQLObjectImpl implements SQLReplaceable {
    private boolean block;

    private final List<SQLExpr> percent = new ArrayList<SQLExpr>();

    private SQLExpr seedValue;

    /** 读取 SampleClause 上保存的 block 标志。 */
    public boolean isBlock() {
        return block;
    }

    /** 将 block 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setBlock(boolean block) {
        this.block = block;
    }

    /** 返回对象持有的 percent 集合，调用方取得的是同一个容器引用。 */
    public List<SQLExpr> getPercent() {
        return percent;
    }

    /** 追加 percent，并把传入子节点的父引用指向当前 SampleClause，使其能回溯所属语法结构。 */
    public void addPercent(SQLExpr x) {
        if (x == null) {
            return;
        }
        x.setParent(this);
        this.percent.add(x);
    }

    /** 取得 seedValue 对应的 SQLExpr 子结构。 */
    public SQLExpr getSeedValue() {
        return seedValue;
    }

    /** 设置 seedValue，并把传入子节点的父引用指向当前 SampleClause，使其能回溯所属语法结构。 */
    public void setSeedValue(SQLExpr seedValue) {
        if (seedValue != null) {
            seedValue.setParent(this);
        }
        this.seedValue = seedValue;
    }

    /** 将当前 SampleClause 交给 OracleASTVisitor。访问器要求继续时，依次访问 seedValue、percent，最后回调 endVisit。 */
    @Override
    public void accept0(OracleASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, seedValue);
            acceptChild(visitor, percent);
        }
        visitor.endVisit(this);
    }

    /** 构造 SampleClause 的副本，seedValue 使用各自的 clone 复制。 */
    @Override
    public SampleClause clone() {
        SampleClause x = new SampleClause();

        x.block = block;

        for (SQLExpr item : percent) {
            SQLExpr item1 = item.clone();
            item1.setParent(x);
            x.percent.add(item1);
        }

        if (seedValue != null) {
            x.setSeedValue(seedValue.clone());
        }

        return x;
    }

    /** 按原子节点引用定位可替换项，可更新 seedValue。 */
    @Override
    public boolean replace(SQLExpr expr, SQLExpr target) {
        for (int i = percent.size() - 1; i >= 0; i--) {
            if (percent.get(i) == expr) {
                percent.set(i, target);
                return true;
            }
        }

        if (expr == seedValue) {
            setSeedValue(target);
            return true;
        }

        return false;
    }
}
