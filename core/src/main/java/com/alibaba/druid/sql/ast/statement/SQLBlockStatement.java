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

import com.alibaba.druid.sql.ast.SQLParameter;
import com.alibaba.druid.sql.ast.SQLStatement;
import com.alibaba.druid.sql.ast.SQLStatementImpl;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** 通用 SQL 的 BLOCK 语句节点，保存 isDollarQuoted、dollarQuoteTagName、labelName 等。 */
public class SQLBlockStatement extends SQLStatementImpl {
    private boolean isDollarQuoted;
    private String dollarQuoteTagName;
    private String labelName;
    private String endLabel;
    private List<SQLParameter> parameters = new ArrayList<SQLParameter>();
    private List<SQLStatement> statementList = new ArrayList<SQLStatement>();
    public SQLStatement exception;
    private boolean endOfCommit;
    private boolean haveBeginEnd;
    private String language;

    public SQLBlockStatement() {
        haveBeginEnd = true;
    }

    /** 返回对象持有的 statementList 集合，调用方取得的是同一个容器引用。 */
    public List<SQLStatement> getStatementList() {
        return statementList;
    }

    /** 更新语句列表，后续读取使用当前字段 statementList。 */
    public void setStatementList(List<SQLStatement> statementList) {
        this.statementList = statementList;
    }

    /** 读取 SQLBlockStatement 上保存的 isDollarQuoted 标志。 */
    public boolean isDollarQuoted() {
        return isDollarQuoted;
    }

    /** 将 isDollarQuoted 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setIsDollarQuoted(boolean isDollarQuoted) {
        this.isDollarQuoted = isDollarQuoted;
    }

    /** 读取 SQLBlockStatement 保存的 dollarQuoteTagName 字符串。 */
    public String getDollarQuoteTagName() {
        return dollarQuoteTagName;
    }

    /** 将 dollarQuoteTagName 文本保存在当前语法节点上，供访问该节点时读取。 */
    public void setDollarQuoteTagName(String dollarQuoteTagName) {
        this.dollarQuoteTagName = dollarQuoteTagName;
    }

    public String getLanguage() {
        return language;
    }

    /** 将 language 文本保存在当前语法节点上，供访问该节点时读取。 */
    public void setLanguage(String language) {
        this.language = language;
    }

    /** 读取 SQLBlockStatement 保存的 labelName 字符串。 */
    public String getLabelName() {
        return labelName;
    }

    /** 将 labelName 文本保存在当前语法节点上，供访问该节点时读取。 */
    public void setLabelName(String labelName) {
        this.labelName = labelName;
    }

    /** 读取 SQLBlockStatement 上保存的 haveBeginEnd 标志。 */
    public boolean isHaveBeginEnd() {
        return haveBeginEnd;
    }

    /** 将 haveBeginEnd 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setHaveBeginEnd(boolean haveBeginEnd) {
        this.haveBeginEnd = haveBeginEnd;
    }

    /** 将当前 SQLBlockStatement 交给 SQLASTVisitor。访问器要求继续时，依次访问参数列表、语句列表、exception，最后回调 endVisit。 */
    @Override
    public void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, parameters);
            acceptChild(visitor, statementList);
            acceptChild(visitor, exception);
        }
        visitor.endVisit(this);
    }

    /** 返回对象持有的 parameters 集合，调用方取得的是同一个容器引用。 */
    public List<SQLParameter> getParameters() {
        return parameters;
    }

    /** 更新参数列表，后续读取使用当前字段 parameters。 */
    public void setParameters(List<SQLParameter> parameters) {
        this.parameters = parameters;
    }

    /** 取得 exception 对应的 SQLStatement 子结构。 */
    public SQLStatement getException() {
        return exception;
    }

    /** 设置 exception，并把传入子节点的父引用指向当前 SQLBlockStatement，使其能回溯所属语法结构。 */
    public void setException(SQLStatement exception) {
        if (exception != null) {
            exception.setParent(this);
        }
        this.exception = exception;
    }

    public String getEndLabel() {
        return endLabel;
    }

    /** 将 endLabel 文本保存在当前语法节点上，供访问该节点时读取。 */
    public void setEndLabel(String endLabel) {
        this.endLabel = endLabel;
    }

    /** 构造 SQLBlockStatement 的副本，p、stmt、exception 使用各自的 clone 复制。 */
    public SQLBlockStatement clone() {
        SQLBlockStatement x = new SQLBlockStatement();
        x.labelName = labelName;
        x.endLabel = endLabel;

        for (SQLParameter p : parameters) {
            SQLParameter p2 = p.clone();
            p2.setParent(x);
            x.parameters.add(p2);
        }

        for (SQLStatement stmt : statementList) {
            SQLStatement stmt2 = stmt.clone();
            stmt2.setParent(x);
            x.statementList.add(stmt2);
        }

        if (exception != null) {
            x.setException(exception.clone());
        }

        return x;
    }

    public SQLParameter findParameter(long hash) {
        for (SQLParameter param : this.parameters) {
            if (param.getName().nameHashCode64() == hash) {
                return param;
            }
        }

        return null;
    }

    /** 读取 SQLBlockStatement 上保存的 endOfCommit 标志。 */
    public boolean isEndOfCommit() {
        return endOfCommit;
    }

    /** 将 endOfCommit 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setEndOfCommit(boolean value) {
        this.endOfCommit = value;
    }

    public boolean replace(SQLStatement cmp, SQLStatement target) {
        for (int i = 0; i < statementList.size(); i++) {
            if (statementList.get(i) == cmp) {
                statementList.set(i, target);
                return true;
            }
        }

        return false;
    }
}
