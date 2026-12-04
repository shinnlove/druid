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

import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.SQLStatementImpl;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** 通用 SQL 的 ALTER MATERIALIZED VIEW 语句节点，保存名称节点、refreshFast、refreshComplete 等。 */
public class SQLAlterMaterializedViewStatement extends SQLStatementImpl implements SQLAlterStatement {
    private SQLName name;

    private boolean refreshFast;
    private boolean refreshComplete;
    private boolean refreshForce;
    private boolean refreshOnCommit;
    private boolean refreshOnDemand;
    private boolean refreshStartWith;
    private boolean refreshNext;
    private final List<SQLExpr> partitions = new ArrayList<SQLExpr>(); // odps

    private Boolean enableQueryRewrite;

    private SQLExpr startWith;
    private SQLExpr next;

    // for ADB
    protected boolean refreshOnOverWrite;
    private boolean rebuild;

    /** 取得名称节点对应的 SQLName 子结构。 */
    public SQLName getName() {
        return name;
    }

    /** 设置名称节点，并把传入子节点的父引用指向当前 SQLAlterMaterializedViewStatement，使其能回溯所属语法结构。 */
    public void setName(SQLName name) {
        if (name != null) {
            name.setParent(this);
        }
        this.name = name;
    }

    public boolean isRefresh() {
        return refreshFast || refreshComplete || refreshForce || refreshOnDemand || refreshOnCommit || refreshStartWith || refreshNext || refreshOnOverWrite;
    }

    /** 读取 SQLAlterMaterializedViewStatement 上保存的 refreshFast 标志。 */
    public boolean isRefreshFast() {
        return refreshFast;
    }

    /** 将 refreshFast 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setRefreshFast(boolean refreshFast) {
        this.refreshFast = refreshFast;
    }

    /** 读取 SQLAlterMaterializedViewStatement 上保存的 refreshComplete 标志。 */
    public boolean isRefreshComplete() {
        return refreshComplete;
    }

    /** 将 refreshComplete 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setRefreshComplete(boolean refreshComplete) {
        this.refreshComplete = refreshComplete;
    }

    /** 读取 SQLAlterMaterializedViewStatement 上保存的 refreshForce 标志。 */
    public boolean isRefreshForce() {
        return refreshForce;
    }

    /** 将 refreshForce 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setRefreshForce(boolean refreshForce) {
        this.refreshForce = refreshForce;
    }

    /** 读取 SQLAlterMaterializedViewStatement 上保存的 refreshOnCommit 标志。 */
    public boolean isRefreshOnCommit() {
        return refreshOnCommit;
    }

    /** 将 refreshOnCommit 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setRefreshOnCommit(boolean refreshOnCommit) {
        this.refreshOnCommit = refreshOnCommit;
    }

    /** 读取 SQLAlterMaterializedViewStatement 上保存的 refreshOnDemand 标志。 */
    public boolean isRefreshOnDemand() {
        return refreshOnDemand;
    }

    /** 将 refreshOnDemand 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setRefreshOnDemand(boolean refreshOnDemand) {
        this.refreshOnDemand = refreshOnDemand;
    }

    /** 读取 SQLAlterMaterializedViewStatement 上保存的 refreshOnOverWrite 标志。 */
    public boolean isRefreshOnOverWrite() {
        return refreshOnOverWrite;
    }

    /** 将 refreshOnOverWrite 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setRefreshOnOverWrite(boolean refreshOnOverWrite) {
        this.refreshOnOverWrite = refreshOnOverWrite;
    }

    /** 读取 SQLAlterMaterializedViewStatement 上保存的 refreshStartWith 标志。 */
    public boolean isRefreshStartWith() {
        return refreshStartWith;
    }

    /** 将 refreshStartWith 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setRefreshStartWith(boolean refreshStartWith) {
        this.refreshStartWith = refreshStartWith;
    }

    /** 读取 SQLAlterMaterializedViewStatement 上保存的 refreshNext 标志。 */
    public boolean isRefreshNext() {
        return refreshNext;
    }

    /** 将 refreshNext 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setRefreshNext(boolean refreshNext) {
        this.refreshNext = refreshNext;
    }

    /** 读取 SQLAlterMaterializedViewStatement 上保存的 enableQueryRewrite 标志。 */
    public Boolean getEnableQueryRewrite() {
        return enableQueryRewrite;
    }

    /** 将 enableQueryRewrite 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setEnableQueryRewrite(Boolean enableQueryRewrite) {
        this.enableQueryRewrite = enableQueryRewrite;
    }

    /** 取得 startWith 对应的 SQLExpr 子结构。 */
    public SQLExpr getStartWith() {
        return startWith;
    }

    /** 设置 startWith，并把传入子节点的父引用指向当前 SQLAlterMaterializedViewStatement，使其能回溯所属语法结构。 */
    public void setStartWith(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.startWith = x;
    }

    /** 取得 next 对应的 SQLExpr 子结构。 */
    public SQLExpr getNext() {
        return next;
    }

    /** 设置 next，并把传入子节点的父引用指向当前 SQLAlterMaterializedViewStatement，使其能回溯所属语法结构。 */
    public void setNext(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.next = x;
    }

    /** 读取 SQLAlterMaterializedViewStatement 上保存的 rebuild 标志。 */
    public boolean isRebuild() {
        return rebuild;
    }

    /** 将 rebuild 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setRebuild(boolean rebuild) {
        this.rebuild = rebuild;
    }

    /** 返回对象持有的 partitions 集合，调用方取得的是同一个容器引用。 */
    public List<SQLExpr> getPartitions() {
        return partitions;
    }

    /** 将当前 SQLAlterMaterializedViewStatement 交给 SQLASTVisitor。访问器要求继续时，依次访问名称节点、startWith、next、分区清单，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, name);
            acceptChild(visitor, startWith);
            acceptChild(visitor, next);
            acceptChild(visitor, partitions);
        }
        visitor.endVisit(this);
    }

    /** 返回 DDLObjectType.MATERIALIZED_VIEW 这一固定标识。 */
    @Override
    public DDLObjectType getDDLObjectType() {
        return DDLObjectType.MATERIALIZED_VIEW;
    }
}
