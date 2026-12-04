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
import com.alibaba.druid.sql.ast.SQLReplaceable;
import com.alibaba.druid.sql.ast.SQLStatementImpl;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** 通用 SQL 的 SHOW CREATE TABLE 语句节点，保存名称节点、all、likeMapping。 */
public class SQLShowCreateTableStatement extends SQLStatementImpl implements SQLShowStatement, SQLReplaceable {
    private SQLName name;
    private boolean all;

    private SQLName likeMapping; // for DLA

    /** 将当前 SQLShowCreateTableStatement 交给 SQLASTVisitor。访问器要求继续时，依次访问名称节点、likeMapping，最后回调 endVisit。 */
    public void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, name);
            acceptChild(visitor, likeMapping);
        }
        visitor.endVisit(this);
    }

    /** 取得名称节点对应的 SQLName 子结构。 */
    public SQLName getName() {
        return name;
    }

    /** 设置名称节点，并把传入子节点的父引用指向当前 SQLShowCreateTableStatement，使其能回溯所属语法结构。 */
    public void setName(SQLName name) {
        if (name != null) {
            name.setParent(this);
        }
        this.name = name;
    }

    /** 取得 likeMapping 对应的 SQLName 子结构。 */
    public SQLName getLikeMapping() {
        return likeMapping;
    }

    /** 把传入的 SQLName 直接保存为 likeMapping。 */
    public void setLikeMapping(SQLName likeMapping) {
        this.likeMapping = likeMapping;
    }

    /** 读取 SQLShowCreateTableStatement 上保存的 all 标志。 */
    public boolean isAll() {
        return all;
    }

    /** 将 all 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setAll(boolean all) {
        this.all = all;
    }

    /** 按原子节点引用定位可替换项，可更新名称节点、likeMapping。 */
    @Override
    public boolean replace(SQLExpr expr, SQLExpr target) {
        if (name == expr) {
            setName((SQLName) target);
            return true;
        }
        if (likeMapping == expr) {
            setLikeMapping((SQLName) target);
            return true;
        }
        return false;
    }
}
