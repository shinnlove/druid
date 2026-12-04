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

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.statement.SQLGrantStatement;
import com.alibaba.druid.sql.ast.statement.SQLObjectType;
import com.alibaba.druid.sql.dialect.odps.visitor.OdpsASTVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** odps 方言的 GRANT STMT 语法节点，保存 subjectType、isSuper、isLabel 等。 */
public class OdpsGrantStmt extends SQLGrantStatement {
    private SQLObjectType subjectType;

    private boolean isSuper;

    private boolean isLabel;
    private SQLExpr label;
    private List<SQLName> columns = new ArrayList<SQLName>();
    private SQLExpr expire;

    /** 构造时将 odps 方言传给父类作为解析或输出上下文。 */
    public OdpsGrantStmt() {
        super(DbType.odps);
    }

    /** 将通用访问器分派到 OdpsASTVisitor 的重载，具体方言节点从该入口继续遍历。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        accept0((OdpsASTVisitor) visitor);
    }

    /** 将当前 OdpsGrantStmt 交给 OdpsASTVisitor。访问器要求继续时，依次访问 resource、users，最后回调 endVisit。 */
    protected void accept0(OdpsASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, resource);
            acceptChild(visitor, users);
        }
        visitor.endVisit(this);
    }

    /** 取得 subjectType 对应的 SQLObjectType 子结构。 */
    public SQLObjectType getSubjectType() {
        return subjectType;
    }

    /** 把传入的 SQLObjectType 直接保存为 subjectType。 */
    public void setSubjectType(SQLObjectType subjectType) {
        this.subjectType = subjectType;
    }

    /** 读取 OdpsGrantStmt 上保存的 isSuper 标志。 */
    public boolean isSuper() {
        return isSuper;
    }

    /** 将 isSuper 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setSuper(boolean isSuper) {
        this.isSuper = isSuper;
    }

    /** 读取 OdpsGrantStmt 上保存的 isLabel 标志。 */
    public boolean isLabel() {
        return isLabel;
    }

    /** 将 isLabel 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setLabel(boolean isLabel) {
        this.isLabel = isLabel;
    }

    /** 取得 label 对应的 SQLExpr 子结构。 */
    public SQLExpr getLabel() {
        return label;
    }

    /** 把传入的 SQLExpr 直接保存为 label。 */
    public void setLabel(SQLExpr label) {
        this.label = label;
    }

    /** 返回对象持有的 columns 集合，调用方取得的是同一个容器引用。 */
    public List<SQLName> getColumns() {
        return columns;
    }

    /** 更新列清单，后续读取使用当前字段 columns。 */
    public void setColumnList(List<SQLName> columns) {
        this.columns = columns;
    }

    /** 取得 expire 对应的 SQLExpr 子结构。 */
    public SQLExpr getExpire() {
        return expire;
    }

    /** 把传入的 SQLExpr 直接保存为 expire。 */
    public void setExpire(SQLExpr expire) {
        this.expire = expire;
    }

}
