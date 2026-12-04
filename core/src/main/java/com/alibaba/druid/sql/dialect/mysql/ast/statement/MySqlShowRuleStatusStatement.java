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
package com.alibaba.druid.sql.dialect.mysql.ast.statement;

import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLLimit;
import com.alibaba.druid.sql.ast.SQLOrderBy;
import com.alibaba.druid.sql.dialect.mysql.visitor.MySqlASTVisitor;

/** mysql 方言的 SHOW RULE STATUS 语句节点，保存 lite、ORDER BY 排序子句、WHERE 筛选条件等。 */
public class MySqlShowRuleStatusStatement extends MySqlStatementImpl implements MySqlShowStatement {
    private boolean lite = true;
    private SQLOrderBy orderBy;
    private SQLExpr where;
    private SQLLimit limit;
    private boolean full;
    private boolean version;

    /** 取得 LIMIT 结果集范围对应的 SQLLimit 子结构。 */
    public SQLLimit getLimit() {
        return limit;
    }

    /** 把传入的 SQLLimit 直接保存为 LIMIT 结果集范围。 */
    public void setLimit(SQLLimit limit) {
        this.limit = limit;
    }

    /** 取得 ORDER BY 排序子句对应的 SQLOrderBy 子结构。 */
    public SQLOrderBy getOrderBy() {
        return orderBy;
    }

    /** 把传入的 SQLOrderBy 直接保存为 ORDER BY 排序子句。 */
    public void setOrderBy(SQLOrderBy orderBy) {
        this.orderBy = orderBy;
    }

    /** 取得 WHERE 筛选条件对应的 SQLExpr 子结构。 */
    public SQLExpr getWhere() {
        return where;
    }

    /** 把传入的 SQLExpr 直接保存为 WHERE 筛选条件。 */
    public void setWhere(SQLExpr where) {
        this.where = where;
    }

    /** 读取 MySqlShowRuleStatusStatement 上保存的 lite 标志。 */
    public boolean isLite() {
        return lite;
    }

    /** 将 lite 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setLite(boolean lite) {
        this.lite = lite;
    }

    /** 读取 MySqlShowRuleStatusStatement 上保存的 full 标志。 */
    public boolean isFull() {
        return full;
    }

    /** 将 full 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setFull(boolean full) {
        this.full = full;
    }

    /**
     * 将当前 MySqlShowRuleStatusStatement 交给 MySqlASTVisitor。访问器要求继续时，依次访问 WHERE 筛选条件、ORDER BY 排序子句、LIMIT 结果集范围，最后回调 endVisit。
     */
    public void accept0(MySqlASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, where);
            acceptChild(visitor, orderBy);
            acceptChild(visitor, limit);
        }
        visitor.endVisit(this);
    }

    /** 读取 MySqlShowRuleStatusStatement 上保存的 version 标志。 */
    public boolean isVersion() {
        return version;
    }

    /** 将 version 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setVersion(boolean version) {
        this.version = version;
    }
}
