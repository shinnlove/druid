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
import com.alibaba.druid.sql.ast.SQLObject;
import com.alibaba.druid.sql.dialect.mysql.visitor.MySqlASTVisitor;

import java.util.Arrays;
import java.util.List;

/** mysql 方言的 SHOW CHARACTER SET 语句节点，保存 WHERE 筛选条件、匹配模式。 */
public class MySqlShowCharacterSetStatement extends MySqlStatementImpl implements MySqlShowStatement {
    private SQLExpr where;
    private SQLExpr pattern;

    /** 将当前 MySqlShowCharacterSetStatement 交给 MySqlASTVisitor。访问器要求继续时，依次访问 WHERE 筛选条件、匹配模式，最后回调 endVisit。 */
    public void accept0(MySqlASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, where);
            acceptChild(visitor, pattern);
        }
        visitor.endVisit(this);
    }

    /** 取得 WHERE 筛选条件对应的 SQLExpr 子结构。 */
    public SQLExpr getWhere() {
        return where;
    }

    /** 把传入的 SQLExpr 直接保存为 WHERE 筛选条件。 */
    public void setWhere(SQLExpr where) {
        this.where = where;
    }

    /** 取得匹配模式对应的 SQLExpr 子结构。 */
    public SQLExpr getPattern() {
        return pattern;
    }

    /** 把传入的 SQLExpr 直接保存为匹配模式。 */
    public void setPattern(SQLExpr pattern) {
        this.pattern = pattern;
    }

    /** 以子节点列表形式暴露 WHERE 筛选条件，供外部统一遍历。 */
    @Override
    public List<SQLObject> getChildren() {
        return Arrays.<SQLObject>asList(this.where, pattern);
    }

}
