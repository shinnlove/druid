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

/** 通用 SQL 的 FETCH 语句节点，保存 cursorName、bulkCollect、INTO 目标等。 */
public class SQLFetchStatement extends SQLStatementImpl implements SQLReplaceable {
    private SQLName cursorName;
    private boolean bulkCollect;
    private List<SQLExpr> into = new ArrayList<SQLExpr>();
    private SQLLimit limit;

    /** 将当前 SQLFetchStatement 交给 SQLASTVisitor。访问器要求继续时，依次访问 cursorName、INTO 目标，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, cursorName);
            acceptChild(visitor, into);
        }
        visitor.endVisit(this);
    }

    /** 取得 cursorName 对应的 SQLName 子结构。 */
    public SQLName getCursorName() {
        return cursorName;
    }

    /** 设置 cursorName，并把传入子节点的父引用指向当前 SQLFetchStatement，使其能回溯所属语法结构。 */
    public void setCursorName(SQLName x) {
        if (x != null) {
            x.setParent(this);
        }
        this.cursorName = x;
    }

    /** 取得 LIMIT 结果集范围对应的 SQLLimit 子结构。 */
    public SQLLimit getLimit() {
        return limit;
    }

    /** 设置 LIMIT 结果集范围，并把传入子节点的父引用指向当前 SQLFetchStatement，使其能回溯所属语法结构。 */
    public void setLimit(SQLLimit x) {
        if (x != null) {
            x.setParent(this);
        }
        this.limit = x;
    }

    /** 返回对象持有的 into 集合，调用方取得的是同一个容器引用。 */
    public List<SQLExpr> getInto() {
        return into;
    }

    /** 更新 INTO 目标，后续读取使用当前字段 into。 */
    public void setInto(List<SQLExpr> into) {
        this.into = into;
    }

    /** 读取 SQLFetchStatement 上保存的 bulkCollect 标志。 */
    public boolean isBulkCollect() {
        return bulkCollect;
    }

    /** 将 bulkCollect 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setBulkCollect(boolean bulkCollect) {
        this.bulkCollect = bulkCollect;
    }

    /** 按原子节点引用定位可替换项，可更新 cursorName。 */
    public boolean replace(SQLExpr expr, SQLExpr target) {
        if (cursorName == expr) {
            setCursorName((SQLName) target);
            return true;
        }

        return false;
    }
}
