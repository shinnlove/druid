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
package com.alibaba.druid.sql.dialect.mysql.ast.expr;

import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.expr.SQLLiteralExpr;
import com.alibaba.druid.sql.dialect.mysql.ast.MySqlObjectImpl;
import com.alibaba.druid.sql.dialect.mysql.visitor.MySqlASTVisitor;

import java.util.Collections;
import java.util.List;

/** mysql 方言的 OUT FILE 表达式节点，保存 file、字符集、columnsTerminatedBy 等。 */
public class MySqlOutFileExpr extends MySqlObjectImpl implements SQLExpr {
    private SQLExpr file;
    private String charset;

    private SQLExpr columnsTerminatedBy;
    private boolean columnsEnclosedOptionally;
    private SQLLiteralExpr columnsEnclosedBy;
    private SQLLiteralExpr columnsEscaped;

    private SQLLiteralExpr linesStartingBy;
    private SQLLiteralExpr linesTerminatedBy;

    private SQLExpr ignoreLinesNumber;

    public MySqlOutFileExpr() {
    }

    /** 初始化 MySqlOutFileExpr，保存 file。 */
    public MySqlOutFileExpr(SQLExpr file) {
        this.file = file;
    }

    /** 将当前 MySqlOutFileExpr 交给 MySqlASTVisitor。访问器要求继续时，依次访问 file，最后回调 endVisit。 */
    @Override
    public void accept0(MySqlASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, file);
        }
        visitor.endVisit(this);
    }

    /** 以子节点列表形式暴露 file，供外部统一遍历。 */
    @Override
    public List getChildren() {
        return Collections.singletonList(file);
    }

    /** 取得 file 对应的 SQLExpr 子结构。 */
    public SQLExpr getFile() {
        return file;
    }

    /** 把传入的 SQLExpr 直接保存为 file。 */
    public void setFile(SQLExpr file) {
        this.file = file;
    }

    /** 读取字符集，结果来自当前对象的 charset 字段。 */
    public String getCharset() {
        return charset;
    }

    /** 更新字符集，后续读取使用当前字段 charset。 */
    public void setCharset(String charset) {
        this.charset = charset;
    }

    /** 取得 columnsTerminatedBy 对应的 SQLExpr 子结构。 */
    public SQLExpr getColumnsTerminatedBy() {
        return columnsTerminatedBy;
    }

    /** 把传入的 SQLExpr 直接保存为 columnsTerminatedBy。 */
    public void setColumnsTerminatedBy(SQLExpr columnsTerminatedBy) {
        this.columnsTerminatedBy = columnsTerminatedBy;
    }

    /** 读取 MySqlOutFileExpr 上保存的 columnsEnclosedOptionally 标志。 */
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

    /** 构造 MySqlOutFileExpr 的副本，file、columnsTerminatedBy、columnsEnclosedBy 等使用各自的 clone 复制。 */
    public SQLExpr clone() {
        MySqlOutFileExpr x = new MySqlOutFileExpr();

        if (file != null) {
            x.setFile(file.clone());
        }

        x.charset = charset;

        if (columnsTerminatedBy != null) {
            x.setColumnsTerminatedBy(columnsTerminatedBy.clone());
        }

        x.columnsEnclosedOptionally = columnsEnclosedOptionally;

        if (columnsEnclosedBy != null) {
            x.setColumnsEnclosedBy(columnsEnclosedBy.clone());
        }

        if (columnsEscaped != null) {
            x.setColumnsEscaped(columnsEscaped.clone());
        }

        if (linesStartingBy != null) {
            x.setLinesStartingBy(linesStartingBy.clone());
        }

        if (linesTerminatedBy != null) {
            x.setLinesTerminatedBy(linesTerminatedBy.clone());
        }

        if (ignoreLinesNumber != null) {
            x.setIgnoreLinesNumber(ignoreLinesNumber.clone());
        }

        return x;
    }

}
