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
package com.alibaba.druid.sql.dialect.mysql.visitor;

import com.alibaba.druid.sql.ast.expr.*;
import com.alibaba.druid.sql.visitor.SQLEvalVisitor;
import com.alibaba.druid.sql.visitor.SQLEvalVisitorUtils;
import com.alibaba.druid.sql.visitor.functions.Function;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** 接收 mysql 方言语法树的节点回调。visit 的参数类型决定具体分派，跟踪单个语法节点时可直接定位到对应重载。 */
public class MySqlEvalVisitorImpl extends MySqlASTVisitorAdapter implements SQLEvalVisitor {
    private Map<String, Function> functions = new HashMap<String, Function>();
    private List<Object> parameters = new ArrayList<Object>();

    private int variantIndex = -1;

    private boolean markVariantIndex = true;

    /** 以 new ArrayList&lt;Object&gt;(1) 委托给同类构造入口，复用其初始化逻辑。 */
    public MySqlEvalVisitorImpl() {
        this(new ArrayList<Object>(1));
    }

    /** 初始化 MySqlEvalVisitorImpl，保存参数列表。 */
    public MySqlEvalVisitorImpl(List<Object> parameters) {
        this.parameters = parameters;
    }

    /** 返回对象持有的 parameters 集合，调用方取得的是同一个容器引用。 */
    public List<Object> getParameters() {
        return parameters;
    }

    /** 更新参数列表，后续读取使用当前字段 parameters。 */
    public void setParameters(List<Object> parameters) {
        this.parameters = parameters;
    }

    /** 由 SQLEvalVisitorUtils.visit 完成返回值计算。 */
    public boolean visit(SQLCharExpr x) {
        return SQLEvalVisitorUtils.visit(this, x);
    }

    /** 累计 return，更新 MySqlEvalVisitorImpl 上的本次统计。 */
    public int incrementAndGetVariantIndex() {
        return ++variantIndex;
    }

    /** 读取 MySqlEvalVisitorImpl 保存的 variantIndex 数值。 */
    public int getVariantIndex() {
        return variantIndex;
    }

    /** 由 SQLEvalVisitorUtils.visit 完成返回值计算。 */
    public boolean visit(SQLVariantRefExpr x) {
        return SQLEvalVisitorUtils.visit(this, x);
    }

    /** 由 SQLEvalVisitorUtils.visit 完成返回值计算。 */
    public boolean visit(SQLBinaryOpExpr x) {
        return SQLEvalVisitorUtils.visit(this, x);
    }

    /** 由 SQLEvalVisitorUtils.visit 完成返回值计算。 */
    public boolean visit(SQLUnaryExpr x) {
        return SQLEvalVisitorUtils.visit(this, x);
    }

    /** 由 SQLEvalVisitorUtils.visit 完成返回值计算。 */
    public boolean visit(SQLIntegerExpr x) {
        return SQLEvalVisitorUtils.visit(this, x);
    }

    /** 由 SQLEvalVisitorUtils.visit 完成返回值计算。 */
    public boolean visit(SQLNumberExpr x) {
        return SQLEvalVisitorUtils.visit(this, x);
    }

    /** 由 SQLEvalVisitorUtils.visit 完成返回值计算。 */
    public boolean visit(SQLHexExpr x) {
        return SQLEvalVisitorUtils.visit(this, x);
    }

    /** 由 SQLEvalVisitorUtils.visit 完成返回值计算。 */
    @Override
    public boolean visit(SQLBinaryExpr x) {
        return SQLEvalVisitorUtils.visit(this, x);
    }

    /** 由 SQLEvalVisitorUtils.visit 完成返回值计算。 */
    @Override
    public boolean visit(SQLCaseExpr x) {
        return SQLEvalVisitorUtils.visit(this, x);
    }

    /** 由 SQLEvalVisitorUtils.visit 完成返回值计算。 */
    @Override
    public boolean visit(SQLBetweenExpr x) {
        return SQLEvalVisitorUtils.visit(this, x);
    }

    /** 由 SQLEvalVisitorUtils.visit 完成返回值计算。 */
    @Override
    public boolean visit(SQLInListExpr x) {
        return SQLEvalVisitorUtils.visit(this, x);
    }

    /** 由 SQLEvalVisitorUtils.visit 完成返回值计算。 */
    @Override
    public boolean visit(SQLNullExpr x) {
        return SQLEvalVisitorUtils.visit(this, x);
    }

    /** 由 SQLEvalVisitorUtils.visit 完成返回值计算。 */
    @Override
    public boolean visit(SQLMethodInvokeExpr x) {
        return SQLEvalVisitorUtils.visit(this, x);
    }

    /** 由 SQLEvalVisitorUtils.visit 完成返回值计算。 */
    @Override
    public boolean visit(SQLQueryExpr x) {
        return SQLEvalVisitorUtils.visit(this, x);
    }

    /** 读取 MySqlEvalVisitorImpl 上保存的 markVariantIndex 标志。 */
    public boolean isMarkVariantIndex() {
        return markVariantIndex;
    }

    /** 将 markVariantIndex 标志写入当前 MySqlEvalVisitorImpl 实例。 */
    public void setMarkVariantIndex(boolean markVariantIndex) {
        this.markVariantIndex = markVariantIndex;
    }

    /** 由 functions.get 完成返回值计算。 */
    @Override
    public Function getFunction(String funcName) {
        return functions.get(funcName);
    }

    /** 通过 functions.put 更新内部集合，本次使用 funcName, function。 */
    @Override
    public void registerFunction(String funcName, Function function) {
        functions.put(funcName, function);
    }

    /** 由 SQLEvalVisitorUtils.visit 完成返回值计算。 */
    public boolean visit(SQLIdentifierExpr x) {
        return SQLEvalVisitorUtils.visit(this, x);
    }

    /** 通过 functions.remove 更新内部集合，本次使用 funcName。 */
    @Override
    public void unregisterFunction(String funcName) {
        functions.remove(funcName);
    }

    /** 访问 SQLBooleanExpr 时读取附加属性、booleanValue，由此处理该语法分支。 */
    @Override
    public boolean visit(SQLBooleanExpr x) {
        x.getAttributes().put(EVAL_VALUE, x.getBooleanValue());
        return false;
    }
}
