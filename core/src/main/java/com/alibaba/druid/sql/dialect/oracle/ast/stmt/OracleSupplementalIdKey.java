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
package com.alibaba.druid.sql.dialect.oracle.ast.stmt;

import com.alibaba.druid.sql.ast.statement.SQLTableElement;
import com.alibaba.druid.sql.dialect.oracle.ast.OracleSQLObjectImpl;
import com.alibaba.druid.sql.dialect.oracle.visitor.OracleASTVisitor;

/**
 * oracle 方言的 SUPPLEMENTAL ID KEY 语法节点，保存 all、primaryKey、唯一性约束等。
 *
 * Created by wenshao on 20/05/2017.
 */
public class OracleSupplementalIdKey extends OracleSQLObjectImpl implements SQLTableElement {
    private boolean all;
    private boolean primaryKey;
    private boolean unique;
    private boolean uniqueIndex;
    private boolean foreignKey;

    /** 将当前 OracleSupplementalIdKey 交给 OracleASTVisitor，最后回调 endVisit。 */
    @Override
    public void accept0(OracleASTVisitor visitor) {
        visitor.visit(this);
        visitor.endVisit(this);
    }

    /** 读取 OracleSupplementalIdKey 上保存的 all 标志。 */
    public boolean isAll() {
        return all;
    }

    /** 将 all 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setAll(boolean all) {
        this.all = all;
    }

    /** 读取 OracleSupplementalIdKey 上保存的 primaryKey 标志。 */
    public boolean isPrimaryKey() {
        return primaryKey;
    }

    /** 将 primaryKey 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setPrimaryKey(boolean primaryKey) {
        this.primaryKey = primaryKey;
    }

    /** 读取唯一性约束，结果来自当前对象的 unique 字段。 */
    public boolean isUnique() {
        return unique;
    }

    /** 更新唯一性约束，后续读取使用当前字段 unique。 */
    public void setUnique(boolean unique) {
        this.unique = unique;
    }

    /** 读取 OracleSupplementalIdKey 上保存的 foreignKey 标志。 */
    public boolean isForeignKey() {
        return foreignKey;
    }

    /** 将 foreignKey 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setForeignKey(boolean foreignKey) {
        this.foreignKey = foreignKey;
    }

    /** 读取 OracleSupplementalIdKey 上保存的 uniqueIndex 标志。 */
    public boolean isUniqueIndex() {
        return uniqueIndex;
    }

    /** 将 uniqueIndex 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setUniqueIndex(boolean uniqueIndex) {
        this.uniqueIndex = uniqueIndex;
    }

    /** 构造 OracleSupplementalIdKey 的副本，将当前实现选择保留的内容带入返回节点。 */
    public OracleSupplementalIdKey clone() {
        OracleSupplementalIdKey x = new OracleSupplementalIdKey();
        x.all = all;
        x.primaryKey = primaryKey;
        x.unique = unique;
        x.uniqueIndex = uniqueIndex;
        x.foreignKey = foreignKey;
        return x;
    }
}
