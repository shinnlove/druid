/*
 * Copyright 1999-2023 Alibaba Group Holding Ltd.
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

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.SQLObject;
import com.alibaba.druid.sql.ast.SQLReplaceable;
import com.alibaba.druid.sql.ast.SQLStatementImpl;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.Collections;
import java.util.List;

/**
 * 通用 SQL 的 BEGIN 语句节点，保存 tidbTxnMode。
 *
 * @author lizongbo
 * @see <a href="https://docs.pingcap.com/tidb/stable/sql-statement-begin">BEGIN | TiDB SQL Statement Reference</a>
 */
public class SQLBeginStatement extends SQLStatementImpl implements SQLReplaceable {
    //tidb
    private SQLName tidbTxnMode;

    public SQLBeginStatement() {
    }

    /** 通过父类构造入口传递 dbType。 */
    public SQLBeginStatement(DbType dbType) {
        super(dbType);
    }

    /** 取得 tidbTxnMode 对应的 SQLName 子结构。 */
    public SQLName getTidbTxnMode() {
        return tidbTxnMode;
    }

    /** 设置 tidbTxnMode，并把传入子节点的父引用指向当前 SQLBeginStatement，使其能回溯所属语法结构。 */
    public void setTidbTxnMode(SQLName x) {
        if (x != null) {
            x.setParent(this);
        }
        this.tidbTxnMode = x;
    }

    /** 将当前 SQLBeginStatement 交给 SQLASTVisitor。访问器要求继续时，依次访问 tidbTxnMode，最后回调 endVisit。 */
    @Override
    public void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, tidbTxnMode);
        }
        visitor.endVisit(this);
    }

    /** 按原子节点引用定位可替换项，可更新 tidbTxnMode。 */
    @Override
    public boolean replace(SQLExpr expr, SQLExpr target) {
        if (this.tidbTxnMode == expr) {
            setTidbTxnMode((SQLName) target);
            return true;
        }

        return false;
    }

    /** 以子节点列表形式暴露 tidbTxnMode，供外部统一遍历。 */
    @Override
    public List<SQLObject> getChildren() {
        return Collections.singletonList(tidbTxnMode);
    }
}
