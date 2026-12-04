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
package com.alibaba.druid.sql.dialect.postgresql.ast.stmt;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLStatementImpl;
import com.alibaba.druid.sql.ast.expr.SQLIdentifierExpr;
import com.alibaba.druid.sql.ast.statement.SQLAlterStatement;
import com.alibaba.druid.sql.dialect.postgresql.visitor.PGASTVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/**
 * postgresql 方言的 ALTER DATABASE 语句节点，保存 databaseName、renameToName、ownerToName 等。
 *
 * @author lizongbo
 * @see <a href="https://www.postgresql.org/docs/current/sql-alterdatabase.html">alter table</a>
 *
 */
public class PGAlterDatabaseStatement extends SQLStatementImpl implements PGSQLStatement, SQLAlterStatement {
    private SQLIdentifierExpr databaseName;
    private SQLIdentifierExpr renameToName;
    private SQLIdentifierExpr ownerToName;
    private SQLIdentifierExpr setTableSpaceName;
    private boolean refreshCollationVersion;
    private SQLIdentifierExpr setParameterName;
    private boolean useEquals;
    private SQLExpr setParameterValue;
    private boolean setFromCurrent;
    private SQLIdentifierExpr resetParameterName;
    private boolean haveWith;
    private Boolean allowConnections;
    private Boolean setTemplateMark;

    /** 取得 databaseName 对应的 SQLIdentifierExpr 子结构。 */
    public SQLIdentifierExpr getDatabaseName() {
        return databaseName;
    }

    /** 把传入的 SQLIdentifierExpr 直接保存为 databaseName。 */
    public void setDatabaseName(SQLIdentifierExpr databaseName) {
        this.databaseName = databaseName;
    }

    /** 取得 renameToName 对应的 SQLIdentifierExpr 子结构。 */
    public SQLIdentifierExpr getRenameToName() {
        return renameToName;
    }

    /** 把传入的 SQLIdentifierExpr 直接保存为 renameToName。 */
    public void setRenameToName(SQLIdentifierExpr renameToName) {
        this.renameToName = renameToName;
    }

    /** 取得 ownerToName 对应的 SQLIdentifierExpr 子结构。 */
    public SQLIdentifierExpr getOwnerToName() {
        return ownerToName;
    }

    /** 把传入的 SQLIdentifierExpr 直接保存为 ownerToName。 */
    public void setOwnerToName(SQLIdentifierExpr ownerToName) {
        this.ownerToName = ownerToName;
    }

    /** 取得 setTableSpaceName 对应的 SQLIdentifierExpr 子结构。 */
    public SQLIdentifierExpr getSetTableSpaceName() {
        return setTableSpaceName;
    }

    /** 把传入的 SQLIdentifierExpr 直接保存为 setTableSpaceName。 */
    public void setSetTableSpaceName(SQLIdentifierExpr setTableSpaceName) {
        this.setTableSpaceName = setTableSpaceName;
    }

    /** 读取 PGAlterDatabaseStatement 上保存的 refreshCollationVersion 标志。 */
    public boolean isRefreshCollationVersion() {
        return refreshCollationVersion;
    }

    /** 将 refreshCollationVersion 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setRefreshCollationVersion(boolean refreshCollationVersion) {
        this.refreshCollationVersion = refreshCollationVersion;
    }

    /** 取得 setParameterName 对应的 SQLIdentifierExpr 子结构。 */
    public SQLIdentifierExpr getSetParameterName() {
        return setParameterName;
    }

    /** 把传入的 SQLIdentifierExpr 直接保存为 setParameterName。 */
    public void setSetParameterName(SQLIdentifierExpr setParameterName) {
        this.setParameterName = setParameterName;
    }

    /** 读取 PGAlterDatabaseStatement 上保存的 useEquals 标志。 */
    public boolean isUseEquals() {
        return useEquals;
    }

    /** 将 useEquals 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setUseEquals(boolean useEquals) {
        this.useEquals = useEquals;
    }

    /** 取得 setParameterValue 对应的 SQLExpr 子结构。 */
    public SQLExpr getSetParameterValue() {
        return setParameterValue;
    }

    /** 把传入的 SQLExpr 直接保存为 setParameterValue。 */
    public void setSetParameterValue(SQLExpr setParameterValue) {
        this.setParameterValue = setParameterValue;
    }

    /** 读取 PGAlterDatabaseStatement 上保存的 setFromCurrent 标志。 */
    public boolean isSetFromCurrent() {
        return setFromCurrent;
    }

    /** 将 setFromCurrent 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setSetFromCurrent(boolean setFromCurrent) {
        this.setFromCurrent = setFromCurrent;
    }

    /** 取得 resetParameterName 对应的 SQLIdentifierExpr 子结构。 */
    public SQLIdentifierExpr getResetParameterName() {
        return resetParameterName;
    }

    /** 把传入的 SQLIdentifierExpr 直接保存为 resetParameterName。 */
    public void setResetParameterName(SQLIdentifierExpr resetParameterName) {
        this.resetParameterName = resetParameterName;
    }

    /** 读取 PGAlterDatabaseStatement 上保存的 haveWith 标志。 */
    public boolean isHaveWith() {
        return haveWith;
    }

    /** 将 haveWith 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setHaveWith(boolean haveWith) {
        this.haveWith = haveWith;
    }

    /** 读取 PGAlterDatabaseStatement 上保存的 allowConnections 标志。 */
    public Boolean getAllowConnections() {
        return allowConnections;
    }

    /** 将 allowConnections 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setAllowConnections(Boolean allowConnections) {
        this.allowConnections = allowConnections;
    }

    /** 读取 PGAlterDatabaseStatement 上保存的 setTemplateMark 标志。 */
    public Boolean getSetTemplateMark() {
        return setTemplateMark;
    }

    /** 将 setTemplateMark 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setSetTemplateMark(Boolean setTemplateMark) {
        this.setTemplateMark = setTemplateMark;
    }

    public PGAlterDatabaseStatement(DbType dbType) {
        super.dbType = dbType;
    }

    /** 返回 DDLObjectType.DATABASE 这一固定标识。 */
    @Override
    public DDLObjectType getDDLObjectType() {
        return DDLObjectType.DATABASE;
    }

    /**
     * 将当前 PGAlterDatabaseStatement 交给 PGASTVisitor。访问器要求继续时，依次访问 databaseName、renameToName、ownerToName、setTableSpaceName 等，最后回调 endVisit。
     */
    @Override
    public void accept0(PGASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, this.databaseName);
            acceptChild(visitor, this.renameToName);
            acceptChild(visitor, this.ownerToName);
            acceptChild(visitor, this.setTableSpaceName);
            acceptChild(visitor, this.setParameterName);
            acceptChild(visitor, this.setParameterValue);
            acceptChild(visitor, this.resetParameterName);
        }
        visitor.endVisit(this);
    }

    /** 将通用访问器分派到 PGASTVisitor 的重载，具体方言节点从该入口继续遍历。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor instanceof PGASTVisitor) {
            accept0((PGASTVisitor) visitor);
        } else {
            super.accept0(visitor);
        }
    }
}
