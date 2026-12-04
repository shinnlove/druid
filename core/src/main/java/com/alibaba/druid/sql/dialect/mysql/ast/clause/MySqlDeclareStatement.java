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
package com.alibaba.druid.sql.dialect.mysql.ast.clause;

import com.alibaba.druid.sql.ast.SQLDeclareItem;
import com.alibaba.druid.sql.dialect.mysql.ast.statement.MySqlStatementImpl;
import com.alibaba.druid.sql.dialect.mysql.visitor.MySqlASTVisitor;

import java.util.ArrayList;
import java.util.List;

/**
 * mysql 方言的 DECLARE 语句节点，保存 varList 列表。
 *
 * @author zz [455910092@qq.com]
 */
public class MySqlDeclareStatement extends MySqlStatementImpl {
    private List<SQLDeclareItem> varList = new ArrayList<SQLDeclareItem>();

    /** 返回对象持有的 varList 集合，调用方取得的是同一个容器引用。 */
    public List<SQLDeclareItem> getVarList() {
        return varList;
    }

    /** 通过 varList.add 更新内部集合，本次使用 expr。 */
    public void addVar(SQLDeclareItem expr) {
        varList.add(expr);
    }

    /** 更新 varList 列表，后续读取使用当前字段 varList。 */
    public void setVarList(List<SQLDeclareItem> varList) {
        this.varList = varList;
    }

    /** 将当前 MySqlDeclareStatement 交给 MySqlASTVisitor。访问器要求继续时，依次访问 varList 列表，最后回调 endVisit。 */
    @Override
    public void accept0(MySqlASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, varList);
        }
        visitor.endVisit(this);
    }

    /** 返回对象持有的 varList 集合，调用方取得的是同一个容器引用。 */
    @Override
    public List getChildren() {
        return varList;
    }
}
