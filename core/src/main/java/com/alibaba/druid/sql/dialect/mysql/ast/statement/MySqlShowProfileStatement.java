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
import com.alibaba.druid.sql.dialect.mysql.visitor.MySqlASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** mysql 方言的 SHOW PROFILE 语句节点，保存 types、forQuery、LIMIT 结果集范围。 */
public class MySqlShowProfileStatement extends MySqlStatementImpl implements MySqlShowStatement {
    private List<Type> types = new ArrayList<Type>();

    private SQLExpr forQuery;

    private SQLLimit limit;

    /** 将当前 MySqlShowProfileStatement 交给 MySqlASTVisitor，最后回调 endVisit。 */
    public void accept0(MySqlASTVisitor visitor) {
        visitor.visit(this);
        visitor.endVisit(this);
    }

    /** 返回对象持有的 types 集合，调用方取得的是同一个容器引用。 */
    public List<Type> getTypes() {
        return types;
    }

    /** 取得 forQuery 对应的 SQLExpr 子结构。 */
    public SQLExpr getForQuery() {
        return forQuery;
    }

    /** 把传入的 SQLExpr 直接保存为 forQuery。 */
    public void setForQuery(SQLExpr forQuery) {
        this.forQuery = forQuery;
    }

    /** 取得 LIMIT 结果集范围对应的 SQLLimit 子结构。 */
    public SQLLimit getLimit() {
        return limit;
    }

    /** 把传入的 SQLLimit 直接保存为 LIMIT 结果集范围。 */
    public void setLimit(SQLLimit limit) {
        this.limit = limit;
    }

    /** 列举 mysql 方言节点的 Type 取值，包括 ALL、BLOCK_IO、CONTEXT_SWITCHES 等。 */
    public static enum Type {
        ALL("ALL"), BLOCK_IO("BLOCK IO"), CONTEXT_SWITCHES("CONTEXT SWITCHES"), CPU("CPU"), IPC("IPC"),
        MEMORY("MEMORY"), PAGE_FAULTS("PAGE FAULTS"), SOURCE("SOURCE"), SWAPS("SWAPS");

        public final String name;

        /** 初始化 Type，保存名称节点。 */
        Type(String name) {
            this.name = name;
        }
    }

}
