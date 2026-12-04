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

import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** 通用 SQL 的 PARAMETER 语法节点，保存名称节点、SQL 数据类型、默认值等。 */
public final class SQLParameter extends SQLObjectImpl implements SQLObjectWithDataType {
    private SQLName name;
    private SQLDataType dataType;
    private SQLExpr defaultValue;
    private ParameterType paramType;
    private boolean noCopy;
    private boolean constant;
    private boolean isNotNull;
    private SQLName cursorName;
    private final List<SQLParameter> cursorParameters = new ArrayList<>();
    private boolean order;
    private boolean map;
    private boolean member;

    public SQLParameter() {
    }

    public SQLParameter(SQLName name, SQLDataType dataType) {
        this.setName(name);
        this.setDataType(dataType);
    }

    public SQLParameter(SQLName name, SQLDataType dataType, SQLExpr defaultValue) {
        this.setName(name);
        this.setDataType(dataType);
        this.setDefaultValue(defaultValue);
    }

    /** 取得 SQL 数据类型对应的 SQLDataType 子结构。 */
    public SQLDataType computeDataType() {
        return dataType;
    }

    /** 取得默认值对应的 SQLExpr 子结构。 */
    public SQLExpr getDefaultValue() {
        return defaultValue;
    }

    /** 设置默认值，并把传入子节点的父引用指向当前 SQLParameter，使其能回溯所属语法结构。 */
    public void setDefaultValue(SQLExpr deaultValue) {
        if (deaultValue != null) {
            deaultValue.setParent(this);
        }
        this.defaultValue = deaultValue;
    }

    /** 取得名称节点对应的 SQLName 子结构。 */
    public SQLName getName() {
        return name;
    }

    /** 设置名称节点，并把传入子节点的父引用指向当前 SQLParameter，使其能回溯所属语法结构。 */
    public void setName(SQLName name) {
        if (name != null) {
            name.setParent(this);
        }
        this.name = name;
    }

    /** 取得 SQL 数据类型对应的 SQLDataType 子结构。 */
    public SQLDataType getDataType() {
        return dataType;
    }

    /** 设置 SQL 数据类型，并把传入子节点的父引用指向当前 SQLParameter，使其能回溯所属语法结构。 */
    public void setDataType(SQLDataType dataType) {
        if (dataType != null) {
            dataType.setParent(this);
        }
        this.dataType = dataType;
    }

    /** 取得 paramType 的 ParameterType 表示，供解析后的节点读取使用。 */
    public ParameterType getParamType() {
        return paramType;
    }

    /** 用传入的 ParameterType 替换当前 ParamType 属性引用。 */
    public void setParamType(ParameterType paramType) {
        this.paramType = paramType;
    }

    /** 将当前 SQLParameter 交给 SQLASTVisitor。访问器要求继续时，依次访问名称节点、SQL 数据类型、默认值，最后回调 endVisit。 */
    @Override
    public void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, name);
            acceptChild(visitor, dataType);
            acceptChild(visitor, defaultValue);
        }
        visitor.endVisit(this);
    }

    /** 更新 isNotNull，同一字段也在 isNotNull 中使用。 */
    public void setNotNull(boolean isNotNull) {
        this.isNotNull = isNotNull;
    }

    /** 读取 SQLParameter 上保存的 isNotNull 标志。 */
    public boolean isNotNull() {
        return this.isNotNull;
    }

    /** 列举通用 SQL 节点的 ParameterType 取值，包括 DEFAULT、IN、OUT 等。 */
    public static enum ParameterType {
        DEFAULT,
        IN, // in
        OUT, // out
        INOUT// inout
    }

    /** 读取 SQLParameter 上保存的 noCopy 标志。 */
    public boolean isNoCopy() {
        return noCopy;
    }

    /** 将 noCopy 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setNoCopy(boolean noCopy) {
        this.noCopy = noCopy;
    }

    /** 读取 SQLParameter 上保存的 constant 标志。 */
    public boolean isConstant() {
        return constant;
    }

    /** 将 constant 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setConstant(boolean constant) {
        this.constant = constant;
    }

    /** 返回对象持有的 cursorParameters 集合，调用方取得的是同一个容器引用。 */
    public List<SQLParameter> getCursorParameters() {
        return cursorParameters;
    }

    /** 取得 cursorName 对应的 SQLName 子结构。 */
    public SQLName getCursorName() {
        return cursorName;
    }

    /** 设置 cursorName，并把传入子节点的父引用指向当前 SQLParameter，使其能回溯所属语法结构。 */
    public void setCursorName(SQLName cursorName) {
        if (cursorName != null) {
            cursorName.setParent(this);
        }
        this.cursorName = cursorName;
    }

    /** 构造 SQLParameter 的副本，名称节点、SQL 数据类型、默认值等使用各自的 clone 复制。 */
    public SQLParameter clone() {
        SQLParameter x = new SQLParameter();
        if (name != null) {
            x.setName(name.clone());
        }
        if (dataType != null) {
            x.setDataType(dataType.clone());
        }
        if (defaultValue != null) {
            x.setDefaultValue(defaultValue.clone());
        }
        x.paramType = paramType;
        x.noCopy = noCopy;
        x.constant = constant;
        x.order = order;
        x.map = map;
        if (cursorName != null) {
            x.setCursorName(cursorName.clone());
        }
        for (SQLParameter p : cursorParameters) {
            SQLParameter p2 = p.clone();
            p2.setParent(x);
            x.cursorParameters.add(p2);
        }
        return x;
    }

    /** 读取 SQLParameter 上保存的 order 标志。 */
    public boolean isOrder() {
        return order;
    }

    /** 将 order 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setOrder(boolean order) {
        this.order = order;
    }

    /** 读取 SQLParameter 上保存的 map 标志。 */
    public boolean isMap() {
        return map;
    }

    /** 将 map 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setMap(boolean map) {
        this.map = map;
    }

    /** 读取 SQLParameter 上保存的 member 标志。 */
    public boolean isMember() {
        return member;
    }

    /** 将 member 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setMember(boolean member) {
        this.member = member;
    }
}
