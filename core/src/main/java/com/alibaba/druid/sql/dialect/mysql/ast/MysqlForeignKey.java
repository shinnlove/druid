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
package com.alibaba.druid.sql.dialect.mysql.ast;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.statement.SQLForeignKeyImpl;
import com.alibaba.druid.sql.dialect.mysql.visitor.MySqlASTVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/**
 * mysql 方言的 FOREIGN KEY 语法节点，保存索引名、referenceMatch、onUpdate 等。
 *
 * @author kiki
 */
public class MysqlForeignKey extends SQLForeignKeyImpl {
    private SQLName indexName;
    private Match referenceMatch;
    protected Option onUpdate;
    protected Option onDelete;

    public MysqlForeignKey() {
        dbType = DbType.mysql;
    }

    /** 取得索引名对应的 SQLName 子结构。 */
    public SQLName getIndexName() {
        return indexName;
    }

    /** 把传入的 SQLName 直接保存为索引名。 */
    public void setIndexName(SQLName indexName) {
        this.indexName = indexName;
    }

    /** 将通用访问器分派到 MySqlASTVisitor 的重载，具体方言节点从该入口继续遍历。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor instanceof MySqlASTVisitor) {
            accept0((MySqlASTVisitor) visitor);
        }
    }

    /** 将当前 MysqlForeignKey 交给 MySqlASTVisitor。访问器要求继续时，依次访问索引名，最后回调 endVisit。 */
    protected void accept0(MySqlASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, this.getName());
            acceptChild(visitor, this.getReferencedTableName());
            acceptChild(visitor, this.getReferencingColumns());
            acceptChild(visitor, this.getReferencedColumns());

            acceptChild(visitor, indexName);
        }
        visitor.endVisit(this);
    }

    /** 构造 MysqlForeignKey 的副本，索引名使用各自的 clone 复制。 */
    public MysqlForeignKey clone() {
        MysqlForeignKey x = new MysqlForeignKey();
        cloneTo(x);

        if (indexName != null) {
            x.setIndexName(indexName.clone());
        }

        x.referenceMatch = referenceMatch;
        x.onUpdate = onUpdate;
        x.onDelete = onDelete;

        return x;
    }

    /** 取得 referenceMatch 的 Match 表示，供解析后的节点读取使用。 */
    public Match getReferenceMatch() {
        return referenceMatch;
    }

    /** 用传入的 Match 替换当前 ReferenceMatch 属性引用。 */
    public void setReferenceMatch(Match referenceMatch) {
        this.referenceMatch = referenceMatch;
    }

    /** 取得 onUpdate 的 Option 表示，供解析后的节点读取使用。 */
    public Option getOnUpdate() {
        return onUpdate;
    }

    /** 用传入的 Option 替换当前 OnUpdate 属性引用。 */
    public void setOnUpdate(Option onUpdate) {
        this.onUpdate = onUpdate;
    }

    /** 取得 onDelete 的 Option 表示，供解析后的节点读取使用。 */
    public Option getOnDelete() {
        return onDelete;
    }

    /** 用传入的 Option 替换当前 OnDelete 属性引用。 */
    public void setOnDelete(Option onDelete) {
        this.onDelete = onDelete;
    }

}
