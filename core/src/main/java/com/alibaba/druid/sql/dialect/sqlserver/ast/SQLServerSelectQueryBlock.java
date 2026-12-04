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
package com.alibaba.druid.sql.dialect.sqlserver.ast;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.ast.SQLTop;
import com.alibaba.druid.sql.ast.expr.SQLIntegerExpr;
import com.alibaba.druid.sql.ast.statement.SQLAssignItem;
import com.alibaba.druid.sql.ast.statement.SQLSelectQueryBlock;
import com.alibaba.druid.sql.dialect.sqlserver.visitor.SQLServerASTVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** sqlserver 方言的 SERVER SELECT QUERY BLOCK 语法节点，保存 top、选项集合。 */
public class SQLServerSelectQueryBlock extends SQLSelectQueryBlock {
    private SQLTop top;
    private List<SQLAssignItem> options = new ArrayList<>();

    public SQLServerSelectQueryBlock() {
        dbType = DbType.sqlserver;
    }

    /** 取得 top 对应的 SQLTop 子结构。 */
    public SQLTop getTop() {
        return top;
    }

    /** 返回对象持有的 options 集合，调用方取得的是同一个容器引用。 */
    public List<SQLAssignItem> getOptions() {
        return options;
    }

    /** 设置 top，并把传入子节点的父引用指向当前 SQLServerSelectQueryBlock，使其能回溯所属语法结构。 */
    public void setTop(SQLTop top) {
        if (top != null) {
            top.setParent(this);
        }
        this.top = top;
    }

    /** 复用同名重载，实际传入 new SQLTop(new SQLIntegerExpr(rowCount))。 */
    public void setTop(int rowCount) {
        setTop(new SQLTop(new SQLIntegerExpr(rowCount)));
    }

    /** 将通用访问器分派到 SQLServerASTVisitor 的重载，具体方言节点从该入口继续遍历。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor instanceof SQLServerASTVisitor) {
            accept0((SQLServerASTVisitor) visitor);
        } else {
            super.accept0(visitor);
        }
    }

    /**
     * 将当前 SQLServerSelectQueryBlock 交给 SQLServerASTVisitor。访问器要求继续时，依次访问 top、投影列清单、FROM 子句中的数据来源、WHERE 筛选条件等，最后回调 endVisit。
     */
    protected void accept0(SQLServerASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, this.top);
            acceptChild(visitor, this.selectList);
            acceptChild(visitor, this.from);
            acceptChild(visitor, this.where);
            acceptChild(visitor, this.groupBy);
        }
        visitor.endVisit(this);
    }

    /** 此实现没有提供该操作，调用 limit 会抛出 UnsupportedOperationException。 */
    public void limit(int rowCount, int offset) {
        if (offset <= 0) {
            setTop(rowCount);
        } else {
            throw new UnsupportedOperationException("not support offset");
        }
    }
}
