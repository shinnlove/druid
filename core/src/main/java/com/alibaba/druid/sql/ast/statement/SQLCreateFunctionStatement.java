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

import com.alibaba.druid.sql.ast.*;
import com.alibaba.druid.sql.ast.expr.SQLPropertyExpr;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/**
 * 通用 SQL 的 CREATE FUNCTION 语句节点，保存 definer、create、orReplace 等。
 *
 * Created by wenshao on 23/05/2017.
 */
public class SQLCreateFunctionStatement extends SQLStatementImpl implements SQLCreateStatement, SQLObjectWithDataType {
    protected SQLName definer;

    protected boolean create = true;
    protected boolean orReplace;
    protected SQLName name;
    protected SQLStatement block;
    protected List<SQLParameter> parameters = new ArrayList<>();
    protected List<SQLAssignItem> options = new ArrayList<>();

    // for oracle
    private String javaCallSpec;

    private SQLName authid;

    SQLDataType returnDataType;

    // for mysql

    private String comment;
    private boolean deterministic;
    private boolean parallelEnable;
    private boolean aggregate;
    private SQLName using;
    private boolean pipelined;
    private boolean resultCache;
    private String wrappedSource;
    private String language;
    private boolean temporary;
    protected boolean ifNotExists;

    public SQLCreateFunctionStatement() {
    }

    /** 构造 SQLCreateFunctionStatement 的副本，definer、名称节点、block 等使用各自的 clone 复制。 */
    public SQLCreateFunctionStatement clone() {
        SQLCreateFunctionStatement x = new SQLCreateFunctionStatement();

        if (definer != null) {
            x.setDefiner(definer.clone());
        }
        x.create = create;
        x.orReplace = orReplace;
        if (name != null) {
            x.setName(name.clone());
        }
        if (block != null) {
            x.setBlock(block.clone());
        }
        for (SQLParameter p : parameters) {
            SQLParameter p2 = p.clone();
            p2.setParent(x);
            x.parameters.add(p2);
        }
        x.javaCallSpec = javaCallSpec;
        if (authid != null) {
            x.setAuthid(authid.clone());
        }
        if (returnDataType != null) {
            x.setReturnDataType(returnDataType.clone());
        }
        x.comment = comment;
        x.deterministic = deterministic;
        x.pipelined = pipelined;
        x.language = language;

        return x;
    }

    /** 将当前 SQLCreateFunctionStatement 交给 SQLASTVisitor。访问器要求继续时，依次访问 definer、名称节点、参数列表、returnDataType 等，最后回调 endVisit。 */
    @Override
    public void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, definer);
            acceptChild(visitor, name);
            acceptChild(visitor, parameters);
            acceptChild(visitor, returnDataType);
            acceptChild(visitor, block);
        }
        visitor.endVisit(this);
    }

    /** 返回对象持有的 parameters 集合，调用方取得的是同一个容器引用。 */
    public List<SQLParameter> getParameters() {
        return parameters;
    }

    public SQLParameter getParameter(String name) {
        if (name == null) {
            return null;
        }
        for (SQLParameter parameter : parameters) {
            if (name.equals(parameter.getName().getSimpleName())) {
                return parameter;
            }
        }
        return null;
    }

    /** 更新参数列表，后续读取使用当前字段 parameters。 */
    public void setParameters(List<SQLParameter> parameters) {
        this.parameters = parameters;
    }

    /** 取得名称节点对应的 SQLName 子结构。 */
    public SQLName getName() {
        return name;
    }

    /** 设置名称节点，并把传入子节点的父引用指向当前 SQLCreateFunctionStatement，使其能回溯所属语法结构。 */
    public void setName(SQLName x) {
        if (x != null) {
            x.setParent(this);
        }
        this.name = x;
    }

    /** 取得 block 对应的 SQLStatement 子结构。 */
    public SQLStatement getBlock() {
        return block;
    }

    /** 设置 block，并把传入子节点的父引用指向当前 SQLCreateFunctionStatement，使其能回溯所属语法结构。 */
    public void setBlock(SQLStatement block) {
        if (block != null) {
            block.setParent(this);
        }
        this.block = block;
    }

    /** 取得 authid 对应的 SQLName 子结构。 */
    public SQLName getAuthid() {
        return authid;
    }

    /** 设置 authid，并把传入子节点的父引用指向当前 SQLCreateFunctionStatement，使其能回溯所属语法结构。 */
    public void setAuthid(SQLName authid) {
        if (authid != null) {
            authid.setParent(this);
        }
        this.authid = authid;
    }

    /** 返回对象持有的 options 集合，调用方取得的是同一个容器引用。 */
    public List<SQLAssignItem> getOptions() {
        return options;
    }

    public String getLanguage() {
        return language;
    }

    /** 将 language 文本保存在当前语法节点上，供访问该节点时读取。 */
    public void setLanguage(String language) {
        this.language = language;
    }

    /** 读取 SQLCreateFunctionStatement 上保存的 orReplace 标志。 */
    public boolean isOrReplace() {
        return orReplace;
    }

    /** 将 orReplace 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setOrReplace(boolean orReplace) {
        this.orReplace = orReplace;
    }

    /** 取得 definer 对应的 SQLName 子结构。 */
    public SQLName getDefiner() {
        return definer;
    }

    /** 把传入的 SQLName 直接保存为 definer。 */
    public void setDefiner(SQLName definer) {
        this.definer = definer;
    }

    /** 读取 SQLCreateFunctionStatement 上保存的 create 标志。 */
    public boolean isCreate() {
        return create;
    }

    /** 将 create 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setCreate(boolean create) {
        this.create = create;
    }

    public String getJavaCallSpec() {
        return javaCallSpec;
    }

    /** 将 javaCallSpec 文本保存在当前语法节点上，供访问该节点时读取。 */
    public void setJavaCallSpec(String javaCallSpec) {
        this.javaCallSpec = javaCallSpec;
    }

    /** 取得 returnDataType 对应的 SQLDataType 子结构。 */
    public SQLDataType getReturnDataType() {
        return returnDataType;
    }

    /** 设置 returnDataType，并把传入子节点的父引用指向当前 SQLCreateFunctionStatement，使其能回溯所属语法结构。 */
    public void setReturnDataType(SQLDataType returnDataType) {
        if (returnDataType != null) {
            returnDataType.setParent(this);
        }
        this.returnDataType = returnDataType;
    }

    /** 读取注释，结果来自当前对象的 comment 字段。 */
    public String getComment() {
        return comment;
    }

    /** 更新注释，后续读取使用当前字段 comment。 */
    public void setComment(String comment) {
        this.comment = comment;
    }

    /** 读取 SQLCreateFunctionStatement 上保存的 deterministic 标志。 */
    public boolean isDeterministic() {
        return deterministic;
    }

    /** 将 deterministic 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setDeterministic(boolean deterministic) {
        this.deterministic = deterministic;
    }

    /** 根据运行时类型分别处理 SQLPropertyExpr，对应分支可在此方法中定位。 */
    public String getSchema() {
        SQLName name = getName();
        if (name == null) {
            return null;
        }

        if (name instanceof SQLPropertyExpr) {
            return ((SQLPropertyExpr) name).getOwnernName();
        }

        return null;
    }

    /** 取得 returnDataType 对应的 SQLDataType 子结构。 */
    @Override
    public SQLDataType getDataType() {
        return returnDataType;
    }

    /** 由 this.setReturnDataType 完成当前操作。 */
    @Override
    public void setDataType(SQLDataType dataType) {
        this.setReturnDataType(dataType);
    }

    /** 读取 parallelEnable 开关，结果来自当前对象的 parallelEnable 字段。 */
    public boolean isParallelEnable() {
        return parallelEnable;
    }

    /** 更新 parallelEnable 开关，后续读取使用当前字段 parallelEnable。 */
    public void setParallelEnable(boolean parallel_enable) {
        this.parallelEnable = parallel_enable;
    }

    /** 读取 SQLCreateFunctionStatement 上保存的 aggregate 标志。 */
    public boolean isAggregate() {
        return aggregate;
    }

    /** 将 aggregate 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setAggregate(boolean aggregate) {
        this.aggregate = aggregate;
    }

    /** 取得 USING 子句对应的 SQLName 子结构。 */
    public SQLName getUsing() {
        return using;
    }

    /** 把传入的 SQLName 直接保存为 USING 子句。 */
    public void setUsing(SQLName using) {
        this.using = using;
    }

    /** 读取 SQLCreateFunctionStatement 上保存的 pipelined 标志。 */
    public boolean isPipelined() {
        return pipelined;
    }

    /** 将 pipelined 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setPipelined(boolean pipelined) {
        this.pipelined = pipelined;
    }

    /** 读取 SQLCreateFunctionStatement 上保存的 resultCache 标志。 */
    public boolean isResultCache() {
        return resultCache;
    }

    /** 将 resultCache 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setResultCache(boolean resultCache) {
        this.resultCache = resultCache;
    }

    public String getWrappedSource() {
        return wrappedSource;
    }

    /** 将 wrappedSource 文本保存在当前语法节点上，供访问该节点时读取。 */
    public void setWrappedSource(String wrappedSource) {
        this.wrappedSource = wrappedSource;
    }

    /** 读取临时对象标志，结果来自当前对象的 temporary 字段。 */
    public boolean isTemporary() {
        return temporary;
    }

    /** 更新临时对象标志，后续读取使用当前字段 temporary。 */
    public void setTemporary(boolean temporary) {
        this.temporary = temporary;
    }

    /** 读取 IF NOT EXISTS 标志，结果来自当前对象的 ifNotExists 字段。 */
    public boolean isIfNotExists() {
        return ifNotExists;
    }

    /** 更新 IF NOT EXISTS 标志，后续读取使用当前字段 ifNotExists。 */
    public void setIfNotExists(boolean ifNotExists) {
        this.ifNotExists = ifNotExists;
    }
}
