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
package com.alibaba.druid.sql.ast;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.SQLUtils;
import com.alibaba.druid.sql.visitor.ParameterizedOutputVisitorUtils;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;
import com.alibaba.druid.sql.visitor.VisitorFeature;

import java.util.List;

/** 通用 SQL 的 STATEMENT 语句节点，保存数据库方言、afterSemi、headHints。 */
public abstract class SQLStatementImpl extends SQLObjectImpl implements SQLStatement {
    protected DbType dbType;
    protected boolean afterSemi;
    protected List<SQLCommentHint> headHints;

    public SQLStatementImpl() {
    }

    /** 初始化 SQLStatementImpl，保存数据库方言。 */
    public SQLStatementImpl(DbType dbType) {
        this.dbType = dbType;
    }

    /** 读取数据库方言，结果来自当前对象的 dbType 字段。 */
    public DbType getDbType() {
        return dbType;
    }

    /** 更新数据库方言，后续读取使用当前字段 dbType。 */
    public void setDbType(DbType dbType) {
        this.dbType = dbType;
    }

    /** 由 SQLUtils.toSQLString 完成返回值计算。 */
    public String toString() {
        return SQLUtils.toSQLString(this, dbType);
    }

    /** 由 SQLUtils.toSQLString 完成返回值计算。 */
    public String toString(VisitorFeature... features) {
        return SQLUtils.toSQLString(this, dbType, null, features);
    }

    /** 由 SQLUtils.toSQLString 完成返回值计算。 */
    public String toLowerCaseString() {
        return SQLUtils.toSQLString(this, dbType, SQLUtils.DEFAULT_LCASE_FORMAT_OPTION);
    }

    /** 由 SQLUtils.toSQLString 完成返回值计算。 */
    public String toUnformattedString() {
        return SQLUtils.toSQLString(this, dbType, new SQLUtils.FormatOption(true, false));
    }

    /** 由 ParameterizedOutputVisitorUtils.parameterize 完成返回值计算。 */
    public String toParameterizedString() {
        return ParameterizedOutputVisitorUtils.parameterize(this, dbType);
    }

    /** 此实现没有提供该操作，调用 accept0 会抛出 UnsupportedOperationException。 */
    @Override
    protected void accept0(SQLASTVisitor v) {
        throw new UnsupportedOperationException(this.getClass().getName());
    }

    /** 此实现没有提供该操作，调用 getChildren 会抛出 UnsupportedOperationException。 */
    public List<SQLObject> getChildren() {
        throw new UnsupportedOperationException(this.getClass().getName());
    }

    /** 读取 SQLStatementImpl 上保存的 afterSemi 标志。 */
    public boolean isAfterSemi() {
        return afterSemi;
    }

    /** 将 afterSemi 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setAfterSemi(boolean afterSemi) {
        this.afterSemi = afterSemi;
    }

    /** 此实现没有提供该操作，调用 clone 会抛出 UnsupportedOperationException。 */
    public SQLStatement clone() {
        throw new UnsupportedOperationException(this.getClass().getName());
    }

    /** 新建 void，交给 cloneTo 复制节点内容后返回。 */
    protected void cloneTo(SQLStatementImpl x) {
        super.cloneTo(x);
        x.dbType = dbType;
        x.afterSemi = afterSemi;
        x.headHints = headHints;
    }

    /** 返回对象持有的 headHints 集合，调用方取得的是同一个容器引用。 */
    public List<SQLCommentHint> getHeadHintsDirect() {
        return headHints;
    }

    /** 将 headHints 切换为传入的集合引用，元素沿用调用方传入的实例。 */
    public void setHeadHints(List<SQLCommentHint> headHints) {
        this.headHints = headHints;
    }
}
