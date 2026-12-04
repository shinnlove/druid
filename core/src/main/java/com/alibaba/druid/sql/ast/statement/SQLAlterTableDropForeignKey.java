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

import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.SQLObjectImpl;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** 通用 SQL 的 ALTER TABLE DROP FOREIGN KEY 语法节点，保存索引名。 */
public class SQLAlterTableDropForeignKey extends SQLObjectImpl implements SQLAlterTableItem {
    private SQLName indexName;

    /** 取得索引名对应的 SQLName 子结构。 */
    public SQLName getIndexName() {
        return indexName;
    }

    /** 把传入的 SQLName 直接保存为索引名。 */
    public void setIndexName(SQLName indexName) {
        this.indexName = indexName;
    }

    /** 将当前 SQLAlterTableDropForeignKey 交给 SQLASTVisitor。访问器要求继续时，依次访问索引名，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, indexName);
        }
        visitor.endVisit(this);
    }

}
