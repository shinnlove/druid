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
package com.alibaba.druid.sql.dialect.db2.ast.stmt;

import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.statement.SQLCreateTableStatement;
import com.alibaba.druid.sql.dialect.db2.ast.DB2Statement;
import com.alibaba.druid.sql.dialect.db2.visitor.DB2ASTVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** db2 方言的 CREATE TABLE 语句节点，保存 dataCaptureNone、dataCaptureChanges、数据库名等。 */
public class DB2CreateTableStatement extends SQLCreateTableStatement implements DB2Statement {
    private boolean dataCaptureNone;
    private boolean dataCaptureChanges;

    protected SQLName database;
    protected SQLName validproc;
    protected SQLName indexIn;

    protected boolean withData;
    protected boolean withNoData;

    /** 读取 DB2CreateTableStatement 上保存的 dataCaptureNone 标志。 */
    public boolean isDataCaptureNone() {
        return dataCaptureNone;
    }

    /** 将 dataCaptureNone 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setDataCaptureNone(boolean dataCaptureNone) {
        this.dataCaptureNone = dataCaptureNone;
    }

    /** 读取 DB2CreateTableStatement 上保存的 dataCaptureChanges 标志。 */
    public boolean isDataCaptureChanges() {
        return dataCaptureChanges;
    }

    /** 将 dataCaptureChanges 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setDataCaptureChanges(boolean dataCaptureChanges) {
        this.dataCaptureChanges = dataCaptureChanges;
    }

    /** 取得数据库名对应的 SQLName 子结构。 */
    public SQLName getDatabase() {
        return database;
    }

    /** 设置数据库名，并把传入子节点的父引用指向当前 DB2CreateTableStatement，使其能回溯所属语法结构。 */
    public void setDatabase(SQLName database) {
        if (database != null) {
            database.setParent(this);
        }
        this.database = database;
    }

    /** 取得 validproc 对应的 SQLName 子结构。 */
    public SQLName getValidproc() {
        return validproc;
    }

    /** 设置 validproc，并把传入子节点的父引用指向当前 DB2CreateTableStatement，使其能回溯所属语法结构。 */
    public void setValidproc(SQLName x) {
        if (validproc != null) {
            x.setParent(this);
        }
        this.validproc = x;
    }

    /** 取得 indexIn 对应的 SQLName 子结构。 */
    public SQLName getIndexIn() {
        return indexIn;
    }

    /** 设置 indexIn，并把传入子节点的父引用指向当前 DB2CreateTableStatement，使其能回溯所属语法结构。 */
    public void setIndexIn(SQLName x) {
        if (validproc != null) {
            x.setParent(this);
        }
        this.indexIn = x;
    }

    /** 读取 DB2CreateTableStatement 上保存的 withData 标志。 */
    public boolean isWithData() {
        return withData;
    }

    /** 将 withData 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setWithData(boolean withData) {
        this.withData = withData;
    }

    /** 读取 DB2CreateTableStatement 上保存的 withNoData 标志。 */
    public boolean isWithNoData() {
        return withNoData;
    }

    /** 将 withNoData 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setWithNoData(boolean withNoData) {
        this.withNoData = withNoData;
    }

    /** 将通用访问器分派到 DB2ASTVisitor 的重载，具体方言节点从该入口继续遍历。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor instanceof DB2ASTVisitor) {
            accept0((DB2ASTVisitor) visitor);
            return;
        }

        super.accept0(visitor);
    }

    /** 将当前 DB2CreateTableStatement 交给 DB2ASTVisitor。访问器要求继续时，依次访问表来源、列与约束的定义列表、inherits、查询节点等，最后回调 endVisit。 */
    @Override
    public void accept0(DB2ASTVisitor visitor) {
        if (visitor.visit(this)) {
            this.acceptChild(visitor, tableSource);
            this.acceptChild(visitor, tableElementList);
            this.acceptChild(visitor, inherits);
            this.acceptChild(visitor, select);
            this.acceptChild(visitor, database);
            this.acceptChild(visitor, validproc);
            this.acceptChild(visitor, indexIn);
        }
        visitor.endVisit(this);
    }
}
