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
package com.alibaba.druid.sql.ast.statement;

import com.alibaba.druid.sql.ast.*;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** 通用 SQL 的 ALTER INDEX 语句节点，保存名称节点、renameTo、表节点等。 */
public class SQLAlterIndexStatement extends SQLStatementImpl implements SQLAlterStatement {
    private SQLName name;
    private SQLName renameTo;
    private SQLExprTableSource table;
    private boolean compile;
    private Boolean enable;
    protected boolean unusable;
    private Boolean monitoringUsage;
    private Rebuild rebuild;
    private SQLExpr parallel;
    private List<SQLAssignItem> partitions = new ArrayList<SQLAssignItem>();
    protected SQLPartitionBy dbPartitionBy;

    /** 将当前 SQLAlterIndexStatement 交给 SQLASTVisitor。访问器要求继续时，依次访问名称节点、renameTo、表节点、分区清单等，最后回调 endVisit。 */
    @Override
    public void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, name);
            acceptChild(visitor, renameTo);
            acceptChild(visitor, table);
            acceptChild(visitor, partitions);
            acceptChild(visitor, rebuild);
            acceptChild(visitor, parallel);
        }
        visitor.endVisit(this);
    }

    /** 取得 renameTo 对应的 SQLName 子结构。 */
    public SQLName getRenameTo() {
        return renameTo;
    }

    /** 把传入的 SQLName 直接保存为 renameTo。 */
    public void setRenameTo(SQLName renameTo) {
        this.renameTo = renameTo;
    }

    /** 取得 parallel 对应的 SQLExpr 子结构。 */
    public SQLExpr getParallel() {
        return parallel;
    }

    /** 把传入的 SQLExpr 直接保存为 parallel。 */
    public void setParallel(SQLExpr parallel) {
        this.parallel = parallel;
    }

    /** 读取 SQLAlterIndexStatement 上保存的 monitoringUsage 标志。 */
    public Boolean getMonitoringUsage() {
        return monitoringUsage;
    }

    /** 将 monitoringUsage 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setMonitoringUsage(Boolean monitoringUsage) {
        this.monitoringUsage = monitoringUsage;
    }

    /** 取得 rebuild 的 Rebuild 表示，供解析后的节点读取使用。 */
    public Rebuild getRebuild() {
        return rebuild;
    }

    /** 用传入的 Rebuild 替换当前 Rebuild 属性引用。 */
    public void setRebuild(Rebuild rebuild) {
        this.rebuild = rebuild;
    }

    /** 取得名称节点对应的 SQLName 子结构。 */
    public SQLName getName() {
        return name;
    }

    /** 把传入的 SQLName 直接保存为名称节点。 */
    public void setName(SQLName name) {
        this.name = name;
    }

    /** 读取 SQLAlterIndexStatement 上保存的 compile 标志。 */
    public boolean isCompile() {
        return compile;
    }

    /** 将 compile 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setCompile(boolean compile) {
        this.compile = compile;
    }

    /** 读取 SQLAlterIndexStatement 上保存的 enable 标志。 */
    public Boolean getEnable() {
        return enable;
    }

    /** 将 enable 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setEnable(Boolean enable) {
        this.enable = enable;
    }

    /** 读取 SQLAlterIndexStatement 上保存的 unusable 标志。 */
    public boolean isUnusable() {
        return unusable;
    }

    /** 将 unusable 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setUnusable(boolean unusable) {
        this.unusable = unusable;
    }

    /** 通用 SQL 的 REBUILD 语法节点，保存选项。 */
    public static class Rebuild extends SQLObjectImpl {
        private SQLObject option;

        /** 取得选项对应的 SQLObject 子结构。 */
        public SQLObject getOption() {
            return option;
        }

        /** 把传入的 SQLObject 直接保存为选项。 */
        public void setOption(SQLObject option) {
            this.option = option;
        }

        /** 将当前 Rebuild 交给 SQLASTVisitor。访问器要求继续时，依次访问选项，最后回调 endVisit。 */
        @Override
        public void accept0(SQLASTVisitor visitor) {
            if (visitor.visit(this)) {
                acceptChild(visitor, option);
            }
            visitor.endVisit(this);
        }

    }

    /** 取得表节点对应的 SQLExprTableSource 子结构。 */
    public SQLExprTableSource getTable() {
        return table;
    }

    /** 复用同名重载，实际传入 new SQLExprTableSource(x)。 */
    public void setTable(SQLName x) {
        setTable(new SQLExprTableSource(x));
    }

    /** 设置表节点，并把传入子节点的父引用指向当前 SQLAlterIndexStatement，使其能回溯所属语法结构。 */
    public void setTable(SQLExprTableSource x) {
        if (x != null) {
            x.setParent(this);
        }
        this.table = x;
    }

    /** 返回对象持有的 partitions 集合，调用方取得的是同一个容器引用。 */
    public List<SQLAssignItem> getPartitions() {
        return partitions;
    }

    /** 取得 dbPartitionBy 对应的 SQLPartitionBy 子结构。 */
    public SQLPartitionBy getDbPartitionBy() {
        return dbPartitionBy;
    }

    /** 设置 dbPartitionBy，并把传入子节点的父引用指向当前 SQLAlterIndexStatement，使其能回溯所属语法结构。 */
    public void setDbPartitionBy(SQLPartitionBy x) {
        if (x != null) {
            x.setParent(this);
        }
        this.dbPartitionBy = x;
    }

    /** 返回 DDLObjectType.INDEX 这一固定标识。 */
    @Override
    public DDLObjectType getDDLObjectType() {
        return DDLObjectType.INDEX;
    }
}
