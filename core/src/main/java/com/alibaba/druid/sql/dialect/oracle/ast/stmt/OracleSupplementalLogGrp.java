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
import com.alibaba.druid.sql.ast.statement.SQLTableElement;
import com.alibaba.druid.sql.dialect.oracle.ast.OracleSQLObjectImpl;
import com.alibaba.druid.sql.dialect.oracle.visitor.OracleASTVisitor;

import java.util.ArrayList;
import java.util.List;

/**
 * oracle 方言的 SUPPLEMENTAL LOG GRP 语法节点，保存分组子句、列清单、always。
 *
 * Created by wenshao on 20/05/2017.
 */
public class OracleSupplementalLogGrp extends OracleSQLObjectImpl implements SQLTableElement {
    private SQLName group;
    private List<SQLName> columns = new ArrayList<SQLName>();
    private boolean always;

    /** 将当前 OracleSupplementalLogGrp 交给 OracleASTVisitor。访问器要求继续时，依次访问分组子句、列清单，最后回调 endVisit。 */
    @Override
    public void accept0(OracleASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, group);
            acceptChild(visitor, columns);
        }
        visitor.endVisit(this);
    }

    /** 取得分组子句对应的 SQLName 子结构。 */
    public SQLName getGroup() {
        return group;
    }

    /** 设置分组子句，并把传入子节点的父引用指向当前 OracleSupplementalLogGrp，使其能回溯所属语法结构。 */
    public void setGroup(SQLName group) {
        if (group != null) {
            group.setParent(this);
        }
        this.group = group;
    }

    /** 返回对象持有的 columns 集合，调用方取得的是同一个容器引用。 */
    public List<SQLName> getColumns() {
        return columns;
    }

    /** 追加列节点，并把传入子节点的父引用指向当前 OracleSupplementalLogGrp，使其能回溯所属语法结构。 */
    public void addColumn(SQLName column) {
        if (column != null) {
            column.setParent(this);
        }
        this.columns.add(column);
    }

    /** 读取 OracleSupplementalLogGrp 上保存的 always 标志。 */
    public boolean isAlways() {
        return always;
    }

    /** 将 always 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setAlways(boolean always) {
        this.always = always;
    }

    /** 构造 OracleSupplementalLogGrp 的副本，分组子句、列节点使用各自的 clone 复制。 */
    public OracleSupplementalLogGrp clone() {
        OracleSupplementalLogGrp x = new OracleSupplementalLogGrp();
        if (group != null) {
            x.setGroup(group.clone());
        }
        for (SQLName column : columns) {
            SQLName c2 = column.clone();
            c2.setParent(x);
            x.columns.add(c2);
        }
        x.always = always;
        return x;
    }
}
