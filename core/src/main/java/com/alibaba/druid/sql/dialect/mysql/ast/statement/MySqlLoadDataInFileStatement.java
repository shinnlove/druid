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
import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.SQLObject;
import com.alibaba.druid.sql.ast.expr.SQLLiteralExpr;
import com.alibaba.druid.sql.dialect.mysql.visitor.MySqlASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** mysql 方言的 LOAD DATA IN FILE 语句节点，保存 lowPriority、concurrent、local 等。 */
public class MySqlLoadDataInFileStatement extends MySqlStatementImpl {
    private boolean lowPriority;
    private boolean concurrent;
    private boolean local;

    private SQLLiteralExpr fileName;

    private boolean replicate;
    private boolean ignore;

    private SQLName tableName;

    private String charset;

    private SQLLiteralExpr columnsTerminatedBy;
    private boolean columnsEnclosedOptionally;
    private SQLLiteralExpr columnsEnclosedBy;
    private SQLLiteralExpr columnsEscaped;

    private SQLLiteralExpr linesStartingBy;
    private SQLLiteralExpr linesTerminatedBy;

    private SQLExpr ignoreLinesNumber;

    private List<SQLExpr> setList = new ArrayList<SQLExpr>();

    private List<SQLExpr> columns = new ArrayList<SQLExpr>();

    /** 读取 MySqlLoadDataInFileStatement 上保存的 lowPriority 标志。 */
    public boolean isLowPriority() {
        return lowPriority;
    }

    /** 将 lowPriority 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setLowPriority(boolean lowPriority) {
        this.lowPriority = lowPriority;
    }

    /** 读取 MySqlLoadDataInFileStatement 上保存的 concurrent 标志。 */
    public boolean isConcurrent() {
        return concurrent;
    }

    /** 将 concurrent 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setConcurrent(boolean concurrent) {
        this.concurrent = concurrent;
    }

    /** 读取 MySqlLoadDataInFileStatement 上保存的 local 标志。 */
    public boolean isLocal() {
        return local;
    }

    /** 将 local 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setLocal(boolean local) {
        this.local = local;
    }

    /** 取得 fileName 对应的 SQLLiteralExpr 子结构。 */
    public SQLLiteralExpr getFileName() {
        return fileName;
    }

    /** 把传入的 SQLLiteralExpr 直接保存为 fileName。 */
    public void setFileName(SQLLiteralExpr fileName) {
        this.fileName = fileName;
    }

    /** 读取 MySqlLoadDataInFileStatement 上保存的 replicate 标志。 */
    public boolean isReplicate() {
        return replicate;
    }

    /** 将 replicate 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setReplicate(boolean replicate) {
        this.replicate = replicate;
    }

    /** 读取 MySqlLoadDataInFileStatement 上保存的 ignore 标志。 */
    public boolean isIgnore() {
        return ignore;
    }

    /** 将 ignore 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setIgnore(boolean ignore) {
        this.ignore = ignore;
    }

    /** 取得表名对应的 SQLName 子结构。 */
    public SQLName getTableName() {
        return tableName;
    }

    /** 把传入的 SQLName 直接保存为表名。 */
    public void setTableName(SQLName tableName) {
        this.tableName = tableName;
    }

    /** 读取字符集，结果来自当前对象的 charset 字段。 */
    public String getCharset() {
        return charset;
    }

    /** 更新字符集，后续读取使用当前字段 charset。 */
    public void setCharset(String charset) {
        this.charset = charset;
    }

    /** 取得 columnsTerminatedBy 对应的 SQLLiteralExpr 子结构。 */
    public SQLLiteralExpr getColumnsTerminatedBy() {
        return columnsTerminatedBy;
    }

    /** 把传入的 SQLLiteralExpr 直接保存为 columnsTerminatedBy。 */
    public void setColumnsTerminatedBy(SQLLiteralExpr columnsTerminatedBy) {
        this.columnsTerminatedBy = columnsTerminatedBy;
    }

    /** 读取 MySqlLoadDataInFileStatement 上保存的 columnsEnclosedOptionally 标志。 */
    public boolean isColumnsEnclosedOptionally() {
        return columnsEnclosedOptionally;
    }

    /** 将 columnsEnclosedOptionally 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setColumnsEnclosedOptionally(boolean columnsEnclosedOptionally) {
        this.columnsEnclosedOptionally = columnsEnclosedOptionally;
    }

    /** 取得 columnsEnclosedBy 对应的 SQLLiteralExpr 子结构。 */
    public SQLLiteralExpr getColumnsEnclosedBy() {
        return columnsEnclosedBy;
    }

    /** 把传入的 SQLLiteralExpr 直接保存为 columnsEnclosedBy。 */
    public void setColumnsEnclosedBy(SQLLiteralExpr columnsEnclosedBy) {
        this.columnsEnclosedBy = columnsEnclosedBy;
    }

    /** 取得 columnsEscaped 对应的 SQLLiteralExpr 子结构。 */
    public SQLLiteralExpr getColumnsEscaped() {
        return columnsEscaped;
    }

    /** 把传入的 SQLLiteralExpr 直接保存为 columnsEscaped。 */
    public void setColumnsEscaped(SQLLiteralExpr columnsEscaped) {
        this.columnsEscaped = columnsEscaped;
    }

    /** 取得 linesStartingBy 对应的 SQLLiteralExpr 子结构。 */
    public SQLLiteralExpr getLinesStartingBy() {
        return linesStartingBy;
    }

    /** 把传入的 SQLLiteralExpr 直接保存为 linesStartingBy。 */
    public void setLinesStartingBy(SQLLiteralExpr linesStartingBy) {
        this.linesStartingBy = linesStartingBy;
    }

    /** 取得 linesTerminatedBy 对应的 SQLLiteralExpr 子结构。 */
    public SQLLiteralExpr getLinesTerminatedBy() {
        return linesTerminatedBy;
    }

    /** 把传入的 SQLLiteralExpr 直接保存为 linesTerminatedBy。 */
    public void setLinesTerminatedBy(SQLLiteralExpr linesTerminatedBy) {
        this.linesTerminatedBy = linesTerminatedBy;
    }

    /** 取得 ignoreLinesNumber 对应的 SQLExpr 子结构。 */
    public SQLExpr getIgnoreLinesNumber() {
        return ignoreLinesNumber;
    }

    /** 把传入的 SQLExpr 直接保存为 ignoreLinesNumber。 */
    public void setIgnoreLinesNumber(SQLExpr ignoreLinesNumber) {
        this.ignoreLinesNumber = ignoreLinesNumber;
    }

    /** 返回对象持有的 setList 集合，调用方取得的是同一个容器引用。 */
    public List<SQLExpr> getSetList() {
        return setList;
    }

    /**
     * 将当前 MySqlLoadDataInFileStatement 交给 MySqlASTVisitor。访问器要求继续时，依次访问 fileName、表名、columnsTerminatedBy、columnsEnclosedBy 等，最后回调 endVisit。
     */
    public void accept0(MySqlASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, fileName);
            acceptChild(visitor, tableName);
            acceptChild(visitor, columnsTerminatedBy);
            acceptChild(visitor, columnsEnclosedBy);
            acceptChild(visitor, columnsEscaped);
            acceptChild(visitor, linesStartingBy);
            acceptChild(visitor, linesTerminatedBy);
            acceptChild(visitor, ignoreLinesNumber);
            acceptChild(visitor, setList);
        }
        visitor.endVisit(this);
    }

    /** 以子节点列表形式暴露 fileName、表名、columnsTerminatedBy、columnsEnclosedBy 等，供外部统一遍历。 */
    @Override
    public List<SQLObject> getChildren() {
        List<SQLObject> children = new ArrayList<SQLObject>();
        if (fileName != null) {
            children.add(fileName);
        }
        if (tableName != null) {
            children.add(tableName);
        }
        if (columnsTerminatedBy != null) {
            children.add(columnsTerminatedBy);
        }
        if (columnsEnclosedBy != null) {
            children.add(columnsEnclosedBy);
        }
        if (columnsEscaped != null) {
            children.add(columnsEscaped);
        }
        if (linesStartingBy != null) {
            children.add(linesStartingBy);
        }
        if (linesTerminatedBy != null) {
            children.add(linesTerminatedBy);
        }
        if (ignoreLinesNumber != null) {
            children.add(ignoreLinesNumber);
        }
        return children;
    }

    /** 返回对象持有的 columns 集合，调用方取得的是同一个容器引用。 */
    public List<SQLExpr> getColumns() {
        return columns;
    }

    /** 更新列清单，后续读取使用当前字段 columns。 */
    public void setColumns(List<SQLExpr> columns) {
        this.columns = columns;
    }

    /** 更新 setList 列表，后续读取使用当前字段 setList。 */
    public void setSetList(List<SQLExpr> setList) {
        this.setList = setList;
    }
}
