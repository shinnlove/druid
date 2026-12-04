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
package com.alibaba.druid.sql.dialect.oracle.ast;

import com.alibaba.druid.sql.ast.SQLDataTypeImpl;
import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.dialect.oracle.visitor.OracleASTVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** oracle 方言的 DATA TYPE INTERVAL DAY 语法节点，保存 toSecond、fractionalSeconds。 */
public class OracleDataTypeIntervalDay extends SQLDataTypeImpl implements OracleSQLObject {
    private boolean toSecond;

    protected final List<SQLExpr> fractionalSeconds = new ArrayList<SQLExpr>();

    public OracleDataTypeIntervalDay() {
        this.setName("INTERVAL DAY");
    }

    /** 将通用访问器分派到 OracleASTVisitor 的重载，具体方言节点从该入口继续遍历。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        this.accept0((OracleASTVisitor) visitor);
    }

    /** 将当前 OracleDataTypeIntervalDay 交给 OracleASTVisitor，子节点的遍历由 acceptChild 负责，最后回调 endVisit。 */
    @Override
    public void accept0(OracleASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, getArguments());
        }
        visitor.endVisit(this);
    }

    /** 读取 OracleDataTypeIntervalDay 上保存的 toSecond 标志。 */
    public boolean isToSecond() {
        return toSecond;
    }

    /** 将 toSecond 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setToSecond(boolean toSecond) {
        this.toSecond = toSecond;
    }

    /** 返回对象持有的 fractionalSeconds 集合，调用方取得的是同一个容器引用。 */
    public List<SQLExpr> getFractionalSeconds() {
        return fractionalSeconds;
    }

    /** 新建 OracleDataTypeIntervalDay，交给 cloneTo 复制节点内容后返回。 */
    public OracleDataTypeIntervalDay clone() {
        OracleDataTypeIntervalDay x = new OracleDataTypeIntervalDay();

        super.cloneTo(x);

        for (SQLExpr arg : fractionalSeconds) {
            arg.setParent(x);
            x.fractionalSeconds.add(arg);
        }

        return x;
    }

}
