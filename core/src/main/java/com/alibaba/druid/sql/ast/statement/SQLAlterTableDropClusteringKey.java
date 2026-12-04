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

/** 通用 SQL 的 ALTER TABLE DROP CLUSTERING KEY 语法节点，保存 keyName。 */
public class SQLAlterTableDropClusteringKey extends SQLObjectImpl implements SQLAlterTableItem {
    private SQLName keyName;

    /** 取得 keyName 对应的 SQLName 子结构。 */
    public SQLName getKeyName() {
        return keyName;
    }

    /** 把传入的 SQLName 直接保存为 keyName。 */
    public void setKeyName(SQLName keyName) {
        this.keyName = keyName;
    }

    /** 将当前 SQLAlterTableDropClusteringKey 交给 SQLASTVisitor。访问器要求继续时，依次访问 keyName，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, keyName);
        }
        visitor.endVisit(this);
    }

}
