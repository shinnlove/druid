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
package com.alibaba.druid.sql.ast.expr;

import com.alibaba.druid.sql.ast.SQLDataType;
import com.alibaba.druid.sql.ast.SQLObject;
import com.alibaba.druid.sql.ast.statement.SQLCharacterDataType;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** 通用 SQL 的 N CHAR 表达式节点。 */
public class SQLNCharExpr extends SQLTextLiteralExpr {
    private static SQLDataType defaultDataType = new SQLCharacterDataType("nvarchar");

    public SQLNCharExpr() {
    }

    /** 初始化 SQLNCharExpr，保存文本。 */
    public SQLNCharExpr(String text) {
        this.text = text;
    }

    /** 初始化 SQLNCharExpr，保存文本、父节点。 */
    public SQLNCharExpr(String text, SQLObject parent) {
        this.text = text;
        this.parent = parent;
    }

    public void output(StringBuilder buf) {
        if ((this.text == null) || (this.text.length() == 0)) {
            buf.append("NULL");
            return;
        }

        buf.append("N'");
        buf.append(this.text.replaceAll("'", "''"));
        buf.append("'");
    }

    /** 将当前 SQLNCharExpr 交给 SQLASTVisitor，最后回调 endVisit。 */
    protected void accept0(SQLASTVisitor visitor) {
        visitor.visit(this);
        visitor.endVisit(this);
    }

    /** 构造 SQLNCharExpr 的副本，将当前实现选择保留的内容带入返回节点。 */
    public SQLNCharExpr clone() {
        return new SQLNCharExpr(text);
    }

    /** 取得 defaultDataType 对应的 SQLDataType 子结构。 */
    public SQLDataType computeDataType() {
        return defaultDataType;
    }
}
