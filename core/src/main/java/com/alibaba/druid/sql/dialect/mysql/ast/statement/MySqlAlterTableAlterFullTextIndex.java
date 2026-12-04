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

import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.statement.SQLAlterTableItem;
import com.alibaba.druid.sql.dialect.mysql.ast.AnalyzerIndexType;
import com.alibaba.druid.sql.dialect.mysql.ast.MySqlObjectImpl;
import com.alibaba.druid.sql.dialect.mysql.visitor.MySqlASTVisitor;

/** mysql 方言的 ALTER TABLE ALTER FULL TEXT INDEX 语法节点，保存索引名、analyzerType、analyzerName。 */
public class MySqlAlterTableAlterFullTextIndex extends MySqlObjectImpl implements SQLAlterTableItem {
    private SQLName indexName;

    private AnalyzerIndexType analyzerType;
    private SQLName analyzerName;

    /** 将当前 MySqlAlterTableAlterFullTextIndex 交给 MySqlASTVisitor。访问器要求继续时，依次访问索引名、analyzerName，最后回调 endVisit。 */
    @Override
    public void accept0(MySqlASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, indexName);
            acceptChild(visitor, analyzerName);
        }
        visitor.endVisit(this);
    }

    /** 取得索引名对应的 SQLName 子结构。 */
    public SQLName getIndexName() {
        return indexName;
    }

    /** 把传入的 SQLName 直接保存为索引名。 */
    public void setIndexName(SQLName indexName) {
        this.indexName = indexName;
    }

    /** 取得 analyzerName 对应的 SQLName 子结构。 */
    public SQLName getAnalyzerName() {
        return analyzerName;
    }

    /** 把传入的 SQLName 直接保存为 analyzerName。 */
    public void setAnalyzerName(SQLName analyzerName) {
        this.analyzerName = analyzerName;
    }

    /** 取得 analyzerType 的 AnalyzerIndexType 表示，供解析后的节点读取使用。 */
    public AnalyzerIndexType getAnalyzerType() {
        return analyzerType;
    }

    /** 用传入的 AnalyzerIndexType 替换当前 AnalyzerType 属性引用。 */
    public void setAnalyzerType(AnalyzerIndexType analyzerType) {
        this.analyzerType = analyzerType;
    }
}
