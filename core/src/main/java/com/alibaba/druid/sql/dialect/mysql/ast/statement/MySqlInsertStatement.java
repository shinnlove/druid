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

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.ast.SQLCommentHint;
import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.statement.SQLInsertStatement;
import com.alibaba.druid.sql.dialect.mysql.visitor.MySqlASTVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** mysql 方言的 INSERT 语句节点，保存 lowPriority、delayed、highPriority 等。 */
public class MySqlInsertStatement extends SQLInsertStatement {
    private boolean lowPriority;
    private boolean delayed;
    private boolean highPriority;
    private boolean ignore;
    private boolean rollbackOnFail;
    private boolean fulltextDictionary; // for adb
    private boolean overwrite; // for adb
    private boolean ifNotExists; //for adb

    protected List<SQLCommentHint> hints;

    private final List<SQLExpr> duplicateKeyUpdate = new ArrayList<SQLExpr>();

    public MySqlInsertStatement() {
        dbType = DbType.mysql;
    }

    /** 新建 void，交给 cloneTo 复制节点内容后返回。 */
    public void cloneTo(MySqlInsertStatement x) {
        super.cloneTo(x);
        x.lowPriority = lowPriority;
        x.delayed = delayed;
        x.highPriority = highPriority;
        x.ignore = ignore;
        x.rollbackOnFail = rollbackOnFail;
        x.fulltextDictionary = fulltextDictionary;
        x.overwrite = overwrite;
        x.ifNotExists = ifNotExists;

        for (SQLExpr e : duplicateKeyUpdate) {
            SQLExpr e2 = e.clone();
            e2.setParent(x);
            x.duplicateKeyUpdate.add(e2);
        }
    }

    /** 返回对象持有的 duplicateKeyUpdate 集合，调用方取得的是同一个容器引用。 */
    public List<SQLExpr> getDuplicateKeyUpdate() {
        return duplicateKeyUpdate;
    }

    /** 读取 MySqlInsertStatement 上保存的 lowPriority 标志。 */
    public boolean isLowPriority() {
        return lowPriority;
    }

    /** 将 lowPriority 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setLowPriority(boolean lowPriority) {
        this.lowPriority = lowPriority;
    }

    /** 读取 MySqlInsertStatement 上保存的 delayed 标志。 */
    public boolean isDelayed() {
        return delayed;
    }

    /** 将 delayed 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setDelayed(boolean delayed) {
        this.delayed = delayed;
    }

    /** 读取 MySqlInsertStatement 上保存的 highPriority 标志。 */
    public boolean isHighPriority() {
        return highPriority;
    }

    /** 将 highPriority 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setHighPriority(boolean highPriority) {
        this.highPriority = highPriority;
    }

    /** 读取 MySqlInsertStatement 上保存的 ignore 标志。 */
    public boolean isIgnore() {
        return ignore;
    }

    /** 将 ignore 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setIgnore(boolean ignore) {
        this.ignore = ignore;
    }

    /** 读取 MySqlInsertStatement 上保存的 rollbackOnFail 标志。 */
    public boolean isRollbackOnFail() {
        return rollbackOnFail;
    }

    /** 将 rollbackOnFail 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setRollbackOnFail(boolean rollbackOnFail) {
        this.rollbackOnFail = rollbackOnFail;
    }

    /** 读取 MySqlInsertStatement 上保存的 fulltextDictionary 标志。 */
    public boolean isFulltextDictionary() {
        return fulltextDictionary;
    }

    /** 将 fulltextDictionary 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setFulltextDictionary(boolean fulltextDictionary) {
        this.fulltextDictionary = fulltextDictionary;
    }

    /** 读取 IF NOT EXISTS 标志，结果来自当前对象的 ifNotExists 字段。 */
    public boolean isIfNotExists() {
        return ifNotExists;
    }

    /** 更新 IF NOT EXISTS 标志，后续读取使用当前字段 ifNotExists。 */
    public void setIfNotExists(boolean ifNotExists) {
        this.ifNotExists = ifNotExists;
    }

    /** 将通用访问器分派到 MySqlASTVisitor 的重载，具体方言节点从该入口继续遍历。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor instanceof MySqlASTVisitor) {
            accept0((MySqlASTVisitor) visitor);
        } else {
            super.accept0(visitor);
        }
    }

    /** 将当前 MySqlInsertStatement 交给 MySqlASTVisitor，最后回调 endVisit。 */
    protected void accept0(MySqlASTVisitor visitor) {
        if (visitor.visit(this)) {
            if (tableSource != null) {
                tableSource.accept(visitor);
            }

            if (columns != null) {
                for (SQLExpr column : columns) {
                    if (column != null) {
                        column.accept(visitor);
                    }
                }
            }

            if (valuesList != null) {
                for (ValuesClause values : valuesList) {
                    if (values != null) {
                        values.accept(visitor);
                    }
                }
            }

            if (query != null) {
                query.accept(visitor);
            }

            if (duplicateKeyUpdate != null) {
                for (SQLExpr item : duplicateKeyUpdate) {
                    if (item != null) {
                        item.accept(visitor);
                    }
                }
            }
        }

        visitor.endVisit(this);
    }

    public int getHintsSize() {
        if (hints == null) {
            return 0;
        }
        return hints.size();
    }

    /** 返回对象持有的 hints 集合，调用方取得的是同一个容器引用。 */
    public List<SQLCommentHint> getHints() {
        return hints;
    }

    /** 设置提示列表，并把传入子节点的父引用指向当前 MySqlInsertStatement，使其能回溯所属语法结构。 */
    public void setHints(List<SQLCommentHint> x) {
        if (x != null) {
            for (int i = 0; i < x.size(); i++) {
                x.get(i).setParent(this);
            }
        }
        this.hints = x;
    }

    /** 新建 SQLInsertStatement，交给 cloneTo 复制节点内容后返回。 */
    public SQLInsertStatement clone() {
        MySqlInsertStatement x = new MySqlInsertStatement();
        cloneTo(x);
        return x;
    }

    /** 读取 MySqlInsertStatement 上保存的 overwrite 标志。 */
    @Override
    public boolean isOverwrite() {
        return overwrite;
    }

    /** 将 overwrite 标志保存在当前语法节点上，供访问该节点时读取。 */
    @Override
    public void setOverwrite(boolean overwrite) {
        this.overwrite = overwrite;
    }
}
