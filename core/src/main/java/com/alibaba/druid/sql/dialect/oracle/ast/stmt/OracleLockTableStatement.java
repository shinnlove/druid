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

import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.SQLObject;
import com.alibaba.druid.sql.ast.statement.SQLExprTableSource;
import com.alibaba.druid.sql.ast.statement.SQLLockTableStatement;
import com.alibaba.druid.sql.dialect.oracle.visitor.OracleASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** oracle 方言的 LOCK TABLE 语句节点，保存表节点、lockMode、noWait 等。 */
public class OracleLockTableStatement extends OracleStatementImpl implements SQLLockTableStatement {
    private SQLExprTableSource table;
    private LockMode lockMode;
    private boolean noWait;
    private SQLExpr wait;
    private SQLExpr partition;

    /** 读取 OracleLockTableStatement 上保存的 noWait 标志。 */
    public boolean isNoWait() {
        return noWait;
    }

    /** 将 noWait 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setNoWait(boolean noWait) {
        this.noWait = noWait;
    }

    /** 取得 wait 对应的 SQLExpr 子结构。 */
    public SQLExpr getWait() {
        return wait;
    }

    /** 把传入的 SQLExpr 直接保存为 wait。 */
    public void setWait(SQLExpr wait) {
        this.wait = wait;
    }

    /** 取得表节点对应的 SQLExprTableSource 子结构。 */
    public SQLExprTableSource getTable() {
        return table;
    }

    /** 设置表节点，并把传入子节点的父引用指向当前 OracleLockTableStatement，使其能回溯所属语法结构。 */
    public void setTable(SQLExprTableSource table) {
        if (table != null) {
            table.setParent(this);
        }
        this.table = table;
    }

    /** 设置表节点，并把传入子节点的父引用指向当前 OracleLockTableStatement，使其能回溯所属语法结构。 */
    public void setTable(SQLName table) {
        this.setTable(new SQLExprTableSource(table));
        this.table.setParent(this);
    }

    /** 取得 lockMode 的 LockMode 表示，供解析后的节点读取使用。 */
    public LockMode getLockMode() {
        return lockMode;
    }

    /** 用传入的 LockMode 替换当前 LockMode 属性引用。 */
    public void setLockMode(LockMode lockMode) {
        this.lockMode = lockMode;
    }

    /** 取得分区定义对应的 SQLExpr 子结构。 */
    public SQLExpr getPartition() {
        return partition;
    }

    /** 把传入的 SQLExpr 直接保存为分区定义。 */
    public void setPartition(SQLExpr partition) {
        this.partition = partition;
    }

    /** 将当前 OracleLockTableStatement 交给 OracleASTVisitor。访问器要求继续时，依次访问表节点、分区定义、wait，最后回调 endVisit。 */
    @Override
    public void accept0(OracleASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, table);
            acceptChild(visitor, partition);
            acceptChild(visitor, wait);
        }
        visitor.endVisit(this);
    }

    /** 以子节点列表形式暴露表节点、wait、分区定义，供外部统一遍历。 */
    public List<SQLObject> getChildren() {
        List<SQLObject> children = new ArrayList<SQLObject>();
        if (table != null) {
            children.add(table);
        }
        if (wait != null) {
            children.add(wait);
        }
        if (partition != null) {
            children.add(partition);
        }
        return children;
    }

    /** 列举 oracle 方言节点的 LockMode 取值，包括 ROW_SHARE、ROW_EXCLUSIVE、SHARE_UPDATE 等。 */
    public static enum LockMode {
        ROW_SHARE,
        ROW_EXCLUSIVE,
        SHARE_UPDATE,
        SHARE,
        SHARE_ROW_EXCLUSIVE,
        EXCLUSIVE;

        public String toString() {
            switch (this) {
                case ROW_SHARE:
                    return "ROW SHARE";
                case ROW_EXCLUSIVE:
                    return "ROW EXCLUSIVE";
                case SHARE_UPDATE:
                    return "SHARE UPDATE";
                case SHARE_ROW_EXCLUSIVE:
                    return "SHARE ROW EXCLUSIVE";
                default:
                    return this.name();
            }
        }
    }
}
