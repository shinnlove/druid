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
package com.alibaba.druid.sql.dialect.oracle.ast.clause;

import com.alibaba.druid.sql.ast.*;
import com.alibaba.druid.sql.ast.statement.SQLSelect;
import com.alibaba.druid.sql.dialect.oracle.ast.OracleSQLObjectImpl;
import com.alibaba.druid.sql.dialect.oracle.ast.expr.OracleExpr;
import com.alibaba.druid.sql.dialect.oracle.visitor.OracleASTVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** oracle 方言的 MODEL 语法节点，保存 cellReferenceOptions、returnRowsClause、referenceModelClauses 等。 */
public class ModelClause extends OracleSQLObjectImpl {
    private final List<CellReferenceOption> cellReferenceOptions = new ArrayList<CellReferenceOption>();
    private ReturnRowsClause returnRowsClause;
    private final List<ReferenceModelClause> referenceModelClauses = new ArrayList<ReferenceModelClause>();
    private MainModelClause mainModel;

    /**
     * 将当前 ModelClause 交给 OracleASTVisitor。访问器要求继续时，依次访问 returnRowsClause、referenceModelClauses、mainModel，最后回调 endVisit。
     */
    @Override
    public void accept0(OracleASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, returnRowsClause);
            acceptChild(visitor, referenceModelClauses);
            acceptChild(visitor, mainModel);
        }
        visitor.endVisit(this);
    }

    /** 取得 mainModel 的 MainModelClause 表示，供解析后的节点读取使用。 */
    public MainModelClause getMainModel() {
        return mainModel;
    }

    /** 用传入的 MainModelClause 替换当前 MainModel 属性引用。 */
    public void setMainModel(MainModelClause mainModel) {
        this.mainModel = mainModel;
    }

    /** 取得 returnRowsClause 的 ReturnRowsClause 表示，供解析后的节点读取使用。 */
    public ReturnRowsClause getReturnRowsClause() {
        return returnRowsClause;
    }

    /** 用传入的 ReturnRowsClause 替换当前 ReturnRowsClause 属性引用。 */
    public void setReturnRowsClause(ReturnRowsClause returnRowsClause) {
        this.returnRowsClause = returnRowsClause;
    }

    /** 返回对象持有的 referenceModelClauses 集合，调用方取得的是同一个容器引用。 */
    public List<ReferenceModelClause> getReferenceModelClauses() {
        return referenceModelClauses;
    }

    /** 返回对象持有的 cellReferenceOptions 集合，调用方取得的是同一个容器引用。 */
    public List<CellReferenceOption> getCellReferenceOptions() {
        return cellReferenceOptions;
    }

    /** 列举 oracle 方言节点的 CellReferenceOption 取值，包括 IgnoreNav、KeepNav、UniqueDimension 等。 */
    public static enum CellReferenceOption {
        IgnoreNav("IGNORE NAV"), KeepNav("KEEP NAV"), UniqueDimension("UNIQUE DIMENSION"),
        UniqueSingleReference("UNIQUE SINGLE REFERENCE");

        public final String name;

        /** 以 null 委托给同类构造入口，复用其初始化逻辑。 */
        CellReferenceOption() {
            this(null);
        }

        /** 初始化 CellReferenceOption，保存名称节点。 */
        CellReferenceOption(String name) {
            this.name = name;
        }

        /** 读取名称节点，结果来自当前对象的 name 字段。 */
        public String toString() {
            return name;
        }

    }

    /** oracle 方言的 RETURN ROWS 语法节点，保存 all。 */
    public static class ReturnRowsClause extends OracleSQLObjectImpl {
        private boolean all;

        /** 读取 ReturnRowsClause 上保存的 all 标志。 */
        public boolean isAll() {
            return all;
        }

        /** 将 all 标志保存在当前语法节点上，供访问该节点时读取。 */
        public void setAll(boolean all) {
            this.all = all;
        }

        /** 将当前 ReturnRowsClause 交给 OracleASTVisitor，最后回调 endVisit。 */
        @Override
        public void accept0(OracleASTVisitor visitor) {
            visitor.visit(this);
            visitor.endVisit(this);
        }
    }

    /** oracle 方言的 REFERENCE MODEL 语法节点，保存名称节点、子查询、cellReferenceOptions。 */
    public static class ReferenceModelClause extends OracleSQLObjectImpl {
        private SQLExpr name;
        private SQLSelect subQuery;
        private final List<CellReferenceOption> cellReferenceOptions = new ArrayList<CellReferenceOption>();

        /** 返回对象持有的 cellReferenceOptions 集合，调用方取得的是同一个容器引用。 */
        public List<CellReferenceOption> getCellReferenceOptions() {
            return cellReferenceOptions;
        }

        /** 取得名称节点对应的 SQLExpr 子结构。 */
        public SQLExpr getName() {
            return name;
        }

        /** 把传入的 SQLExpr 直接保存为名称节点。 */
        public void setName(SQLExpr name) {
            this.name = name;
        }

        /** 取得子查询对应的 SQLSelect 子结构。 */
        public SQLSelect getSubQuery() {
            return subQuery;
        }

        /** 把传入的 SQLSelect 直接保存为子查询。 */
        public void setSubQuery(SQLSelect subQuery) {
            this.subQuery = subQuery;
        }

        @Override
        public void accept0(OracleASTVisitor visitor) {
        }
    }

    /** oracle 方言的 MODEL COLUMN 语法节点，保存 queryPartitionClause、别名、dimensionByColumns 等。 */
    public static class ModelColumnClause extends OracleSQLObjectImpl {
        private QueryPartitionClause queryPartitionClause;
        private String alias;
        private final List<ModelColumn> dimensionByColumns = new ArrayList<ModelColumn>();
        private final List<ModelColumn> measuresColumns = new ArrayList<ModelColumn>();

        /** 返回对象持有的 dimensionByColumns 集合，调用方取得的是同一个容器引用。 */
        public List<ModelColumn> getDimensionByColumns() {
            return dimensionByColumns;
        }

        /** 返回对象持有的 measuresColumns 集合，调用方取得的是同一个容器引用。 */
        public List<ModelColumn> getMeasuresColumns() {
            return measuresColumns;
        }

        /** 取得 queryPartitionClause 的 QueryPartitionClause 表示，供解析后的节点读取使用。 */
        public QueryPartitionClause getQueryPartitionClause() {
            return queryPartitionClause;
        }

        /** 用传入的 QueryPartitionClause 替换当前 QueryPartitionClause 属性引用。 */
        public void setQueryPartitionClause(QueryPartitionClause queryPartitionClause) {
            this.queryPartitionClause = queryPartitionClause;
        }

        /** 读取别名，结果来自当前对象的 alias 字段。 */
        public String getAlias() {
            return alias;
        }

        /** 更新别名，后续读取使用当前字段 alias。 */
        public void setAlias(String alias) {
            this.alias = alias;
        }

        /**
         * 将当前 ModelColumnClause 交给 OracleASTVisitor。访问器要求继续时，依次访问 queryPartitionClause、dimensionByColumns、measuresColumns，最后回调 endVisit。
         */
        @Override
        public void accept0(OracleASTVisitor visitor) {
            if (visitor.visit(this)) {
                acceptChild(visitor, queryPartitionClause);
                acceptChild(visitor, dimensionByColumns);
                acceptChild(visitor, measuresColumns);
            }
            visitor.endVisit(this);
        }

    }

    /** oracle 方言的 MODEL COLUMN 语法节点，保存表达式、别名。 */
    public static class ModelColumn extends OracleSQLObjectImpl {
        private SQLExpr expr;
        private String alias;

        /** 取得表达式对应的 SQLExpr 子结构。 */
        public SQLExpr getExpr() {
            return expr;
        }

        /** 把传入的 SQLExpr 直接保存为表达式。 */
        public void setExpr(SQLExpr expr) {
            this.expr = expr;
        }

        /** 读取别名，结果来自当前对象的 alias 字段。 */
        public String getAlias() {
            return alias;
        }

        /** 更新别名，后续读取使用当前字段 alias。 */
        public void setAlias(String alias) {
            this.alias = alias;
        }

        /** 将当前 ModelColumn 交给 OracleASTVisitor。访问器要求继续时，依次访问表达式，最后回调 endVisit。 */
        @Override
        public void accept0(OracleASTVisitor visitor) {
            if (visitor.visit(this)) {
                acceptChild(visitor, expr);
            }
            visitor.endVisit(this);
        }

    }

    /** oracle 方言的 QUERY PARTITION 语法节点，保存 exprList 列表。 */
    public static class QueryPartitionClause extends OracleSQLObjectImpl {
        private List<SQLExpr> exprList = new ArrayList<SQLExpr>();

        /** 返回对象持有的 exprList 集合，调用方取得的是同一个容器引用。 */
        public List<SQLExpr> getExprList() {
            return exprList;
        }

        /** 更新 exprList 列表，后续读取使用当前字段 exprList。 */
        public void setExprList(List<SQLExpr> exprList) {
            this.exprList = exprList;
        }

        /** 将当前 QueryPartitionClause 交给 OracleASTVisitor。访问器要求继续时，依次访问 exprList 列表。 */
        @Override
        public void accept0(OracleASTVisitor visitor) {
            if (visitor.visit(this)) {
                acceptChild(visitor, exprList);
            }
        }

    }

    /** oracle 方言的 MAIN MODEL 语法节点，保存 mainModelName、modelColumnClause、cellReferenceOptions 等。 */
    public static class MainModelClause extends OracleSQLObjectImpl {
        private SQLExpr mainModelName;
        private ModelColumnClause modelColumnClause;

        private final List<CellReferenceOption> cellReferenceOptions = new ArrayList<CellReferenceOption>();
        private ModelRulesClause modelRulesClause;

        /** 取得 modelRulesClause 的 ModelRulesClause 表示，供解析后的节点读取使用。 */
        public ModelRulesClause getModelRulesClause() {
            return modelRulesClause;
        }

        /** 用传入的 ModelRulesClause 替换当前 ModelRulesClause 属性引用。 */
        public void setModelRulesClause(ModelRulesClause modelRulesClause) {
            this.modelRulesClause = modelRulesClause;
        }

        /** 返回对象持有的 cellReferenceOptions 集合，调用方取得的是同一个容器引用。 */
        public List<CellReferenceOption> getCellReferenceOptions() {
            return cellReferenceOptions;
        }

        /** 取得 modelColumnClause 的 ModelColumnClause 表示，供解析后的节点读取使用。 */
        public ModelColumnClause getModelColumnClause() {
            return modelColumnClause;
        }

        /** 用传入的 ModelColumnClause 替换当前 ModelColumnClause 属性引用。 */
        public void setModelColumnClause(ModelColumnClause modelColumnClause) {
            this.modelColumnClause = modelColumnClause;
        }

        /** 取得 mainModelName 对应的 SQLExpr 子结构。 */
        public SQLExpr getMainModelName() {
            return mainModelName;
        }

        /** 把传入的 SQLExpr 直接保存为 mainModelName。 */
        public void setMainModelName(SQLExpr mainModelName) {
            this.mainModelName = mainModelName;
        }

        /**
         * 将当前 MainModelClause 交给 OracleASTVisitor。访问器要求继续时，依次访问 mainModelName、modelColumnClause、modelRulesClause，最后回调 endVisit。
         */
        @Override
        public void accept0(OracleASTVisitor visitor) {
            if (visitor.visit(this)) {
                acceptChild(visitor, mainModelName);
                acceptChild(visitor, modelColumnClause);
                acceptChild(visitor, modelRulesClause);
            }
            visitor.endVisit(this);
        }

    }

    /** oracle 方言的 MODEL RULES 语法节点，保存选项集合、iterate、until 等。 */
    public static class ModelRulesClause extends OracleSQLObjectImpl {
        private final List<ModelRuleOption> options = new ArrayList<ModelRuleOption>();
        private SQLExpr iterate;
        private SQLExpr until;
        private final List<CellAssignmentItem> cellAssignmentItems = new ArrayList<CellAssignmentItem>();

        /** 取得 until 对应的 SQLExpr 子结构。 */
        public SQLExpr getUntil() {
            return until;
        }

        /** 把传入的 SQLExpr 直接保存为 until。 */
        public void setUntil(SQLExpr until) {
            this.until = until;
        }

        /** 取得 iterate 对应的 SQLExpr 子结构。 */
        public SQLExpr getIterate() {
            return iterate;
        }

        /** 把传入的 SQLExpr 直接保存为 iterate。 */
        public void setIterate(SQLExpr iterate) {
            this.iterate = iterate;
        }

        /** 返回对象持有的 options 集合，调用方取得的是同一个容器引用。 */
        public List<ModelRuleOption> getOptions() {
            return options;
        }

        /** 返回对象持有的 cellAssignmentItems 集合，调用方取得的是同一个容器引用。 */
        public List<CellAssignmentItem> getCellAssignmentItems() {
            return cellAssignmentItems;
        }

        /** 将当前 ModelRulesClause 交给 OracleASTVisitor。访问器要求继续时，依次访问 iterate、until、cellAssignmentItems，最后回调 endVisit。 */
        @Override
        public void accept0(OracleASTVisitor visitor) {
            if (visitor.visit(this)) {
                acceptChild(visitor, iterate);
                acceptChild(visitor, until);
                acceptChild(visitor, cellAssignmentItems);
            }
            visitor.endVisit(this);
        }

    }

    /** 列举 oracle 方言节点的 ModelRuleOption 取值，包括 UPSERT、UPDATE、AUTOMATIC_ORDER 等。 */
    public static enum ModelRuleOption {
        UPSERT("UPSERT"), UPDATE("UPDATE"), AUTOMATIC_ORDER("AUTOMATIC ORDER"), SEQUENTIAL_ORDER("SEQUENTIAL ORDER");

        public final String name;

        /** 初始化 ModelRuleOption，保存名称节点。 */
        ModelRuleOption(String name) {
            this.name = name;
        }

        /** 读取名称节点，结果来自当前对象的 name 字段。 */
        public String toString() {
            return name;
        }
    }

    /** oracle 方言的 CELL ASSIGNMENT ITEM 语法节点，保存选项、cellAssignment、ORDER BY 排序子句等。 */
    public static class CellAssignmentItem extends OracleSQLObjectImpl {
        private ModelRuleOption option;
        private CellAssignment cellAssignment;
        private SQLOrderBy orderBy;
        private SQLExpr expr;

        /** 读取选项，结果来自当前对象的 option 字段。 */
        public ModelRuleOption getOption() {
            return option;
        }

        /** 更新选项，后续读取使用当前字段 option。 */
        public void setOption(ModelRuleOption option) {
            this.option = option;
        }

        /** 取得 cellAssignment 的 CellAssignment 表示，供解析后的节点读取使用。 */
        public CellAssignment getCellAssignment() {
            return cellAssignment;
        }

        /** 用传入的 CellAssignment 替换当前 CellAssignment 属性引用。 */
        public void setCellAssignment(CellAssignment cellAssignment) {
            this.cellAssignment = cellAssignment;
        }

        /** 取得 ORDER BY 排序子句对应的 SQLOrderBy 子结构。 */
        public SQLOrderBy getOrderBy() {
            return orderBy;
        }

        /** 把传入的 SQLOrderBy 直接保存为 ORDER BY 排序子句。 */
        public void setOrderBy(SQLOrderBy orderBy) {
            this.orderBy = orderBy;
        }

        /** 取得表达式对应的 SQLExpr 子结构。 */
        public SQLExpr getExpr() {
            return expr;
        }

        /** 把传入的 SQLExpr 直接保存为表达式。 */
        public void setExpr(SQLExpr expr) {
            this.expr = expr;
        }

        /** 将当前 CellAssignmentItem 交给 OracleASTVisitor。访问器要求继续时，依次访问 cellAssignment、ORDER BY 排序子句、表达式，最后回调 endVisit。 */
        @Override
        public void accept0(OracleASTVisitor visitor) {
            if (visitor.visit(this)) {
                acceptChild(visitor, cellAssignment);
                acceptChild(visitor, orderBy);
                acceptChild(visitor, expr);
            }
            visitor.endVisit(this);
        }

    }

    /** oracle 方言的 CELL ASSIGNMENT 语法节点，保存 measureColumn、conditions。 */
    public static class CellAssignment extends SQLExprImpl implements OracleExpr, SQLReplaceable {
        private SQLExpr measureColumn;
        private final List<SQLExpr> conditions = new ArrayList<SQLExpr>();

        /** 返回对象持有的 conditions 集合，调用方取得的是同一个容器引用。 */
        public List<SQLExpr> getConditions() {
            return conditions;
        }

        /** 取得 measureColumn 对应的 SQLExpr 子结构。 */
        public SQLExpr getMeasureColumn() {
            return measureColumn;
        }

        /** 设置 measureColumn，并把传入子节点的父引用指向当前 CellAssignment，使其能回溯所属语法结构。 */
        public void setMeasureColumn(SQLExpr e) {
            if (e != null) {
                e.setParent(this);
            }
            this.measureColumn = e;
        }

        /** 按原子节点引用定位可替换项，可更新 measureColumn、父节点。 */
        @Override
        public boolean replace(SQLExpr expr, SQLExpr target) {
            if (this.measureColumn == expr) {
                setMeasureColumn(target);
                return true;
            }

            for (int i = 0; i < conditions.size(); i++) {
                if (conditions.get(i) == expr) {
                    target.setParent(this);
                    conditions.set(i, target);
                    return true;
                }
            }

            return false;
        }

        /** 将当前 CellAssignment 交给 OracleASTVisitor。访问器要求继续时，依次访问 measureColumn、conditions，最后回调 endVisit。 */
        @Override
        public void accept0(OracleASTVisitor visitor) {
            if (visitor.visit(this)) {
                acceptChild(visitor, measureColumn);
                acceptChild(visitor, conditions);
            }
            visitor.endVisit(this);
        }

        /** 比较节点时使用 measureColumn、conditions。 */
        @Override
        public boolean equals(Object o) {
            if (this == o) {
                return true;
            }
            if (o == null || getClass() != o.getClass()) {
                return false;
            }

            CellAssignment that = (CellAssignment) o;

            if (measureColumn != null ? !measureColumn.equals(that.measureColumn) : that.measureColumn != null) {
                return false;
            }
            return conditions.equals(that.conditions);
        }

        /** 按 measureColumn、conditions 组合哈希值，供基于哈希的集合使用。 */
        @Override
        public int hashCode() {
            int result = measureColumn != null ? measureColumn.hashCode() : 0;
            result = 31 * result + conditions.hashCode();
            return result;
        }

        /** 将通用访问器分派到 OracleASTVisitor 的重载，具体方言节点从该入口继续遍历。 */
        @Override
        protected void accept0(SQLASTVisitor visitor) {
            accept0((OracleASTVisitor) visitor);
        }

        /** 构造 CellAssignment 的副本，measureColumn 使用各自的 clone 复制。 */
        @Override
        public SQLExpr clone() {
            CellAssignment x = new CellAssignment();
            if (measureColumn != null) {
                x.setMeasureColumn(measureColumn.clone());
            }
            return null;
        }

        /** 以子节点列表形式暴露 measureColumn、conditions，供外部统一遍历。 */
        @Override
        public List<SQLObject> getChildren() {
            List children = new ArrayList();
            children.add(measureColumn);
            children.addAll(conditions);
            return children;
        }
    }

    /** 此实现没有提供该操作，调用 clone 会抛出 UnsupportedOperationException。 */
    public ModelClause clone() {
        throw new UnsupportedOperationException();
    }
}
