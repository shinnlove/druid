package com.alibaba.druid.sql.dialect.sqlite.visitor;

import com.alibaba.druid.sql.ast.expr.*;
import com.alibaba.druid.sql.visitor.SQLEvalVisitor;
import com.alibaba.druid.sql.visitor.SQLEvalVisitorUtils;
import com.alibaba.druid.sql.visitor.functions.Function;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** 接收 sqlite 方言语法树的节点回调。visit 的参数类型决定具体分派，跟踪单个语法节点时可直接定位到对应重载。 */
public class SQLiteEvalVisitor extends SQLiteASTVisitorAdapter implements SQLEvalVisitor {
    private Map<String, Function> functions = new HashMap<String, Function>();
    private List<Object> parameters = new ArrayList<Object>();

    private int variantIndex = -1;

    private boolean markVariantIndex = true;

    /** 以 new ArrayList&lt;Object&gt;(1) 委托给同类构造入口，复用其初始化逻辑。 */
    public SQLiteEvalVisitor() {
        this(new ArrayList<Object>(1));
    }

    /** 初始化 SQLiteEvalVisitor，保存参数列表。 */
    public SQLiteEvalVisitor(List<Object> parameters) {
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

    /** 累计 return，更新 SQLiteEvalVisitor 上的本次统计。 */
    public int incrementAndGetVariantIndex() {
        return ++variantIndex;
    }

    /** 读取 SQLiteEvalVisitor 保存的 variantIndex 数值。 */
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
    @Override
    public boolean visit(SQLCaseExpr x) {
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

    /** 读取 SQLiteEvalVisitor 上保存的 markVariantIndex 标志。 */
    public boolean isMarkVariantIndex() {
        return markVariantIndex;
    }

    /** 将 markVariantIndex 标志写入当前 SQLiteEvalVisitor 实例。 */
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

    /** 通过 functions.remove 更新内部集合，本次使用 funcName。 */
    @Override
    public void unregisterFunction(String funcName) {
        functions.remove(funcName);
    }

    /** 由 SQLEvalVisitorUtils.visit 完成返回值计算。 */
    public boolean visit(SQLIdentifierExpr x) {
        return SQLEvalVisitorUtils.visit(this, x);
    }
}
