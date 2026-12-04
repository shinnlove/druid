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
package com.alibaba.druid.sql.dialect.odps.ast;

import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.statement.SQLTableSource;
import com.alibaba.druid.sql.dialect.odps.visitor.OdpsASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** odps 方言的 SET LABEL 语句节点，保存 label、project、用户标识等。 */
public class OdpsSetLabelStatement extends OdpsStatementImpl {
    private String label;

    private SQLExpr project;
    private SQLExpr user;

    private SQLTableSource table;

    private List<SQLName> columns = new ArrayList<SQLName>();

    /** 将当前 OdpsSetLabelStatement 交给 OdpsASTVisitor。访问器要求继续时，依次访问用户标识，最后回调 endVisit。 */
    @Override
    protected void accept0(OdpsASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, user);
        }
        visitor.endVisit(this);
    }

    public String getLabel() {
        return label;
    }

    /** 将 label 文本保存在当前语法节点上，供访问该节点时读取。 */
    public void setLabel(String label) {
        this.label = label;
    }

    /** 取得用户标识对应的 SQLExpr 子结构。 */
    public SQLExpr getUser() {
        return user;
    }

    /** 设置用户标识，并把传入子节点的父引用指向当前 OdpsSetLabelStatement，使其能回溯所属语法结构。 */
    public void setUser(SQLExpr user) {
        this.user = user;
        user.setParent(this);
    }

    /** 取得表节点对应的 SQLTableSource 子结构。 */
    public SQLTableSource getTable() {
        return table;
    }

    /** 设置表节点，并把传入子节点的父引用指向当前 OdpsSetLabelStatement，使其能回溯所属语法结构。 */
    public void setTable(SQLTableSource table) {
        this.table = table;
        table.setParent(this);
    }

    /** 取得 project 对应的 SQLExpr 子结构。 */
    public SQLExpr getProject() {
        return project;
    }

    /** 设置 project，并把传入子节点的父引用指向当前 OdpsSetLabelStatement，使其能回溯所属语法结构。 */
    public void setProject(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.project = x;
    }

    /** 返回对象持有的 columns 集合，调用方取得的是同一个容器引用。 */
    public List<SQLName> getColumns() {
        return columns;
    }

}
