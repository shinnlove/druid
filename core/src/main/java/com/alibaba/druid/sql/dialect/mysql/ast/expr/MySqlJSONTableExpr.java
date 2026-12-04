package com.alibaba.druid.sql.dialect.mysql.ast.expr;

import com.alibaba.druid.sql.ast.SQLDataType;
import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.SQLObject;
import com.alibaba.druid.sql.dialect.mysql.ast.MySqlObjectImpl;
import com.alibaba.druid.sql.dialect.mysql.visitor.MySqlASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** mysql 方言的 JSON TABLE 表达式节点，保存列清单、表达式、path。 */
public class MySqlJSONTableExpr extends MySqlExprImpl {
    private final List<Column> columns = new ArrayList<Column>();
    private SQLExpr expr;
    private SQLExpr path;

    /** 将当前 MySqlJSONTableExpr 交给 MySqlASTVisitor。访问器要求继续时，依次访问表达式、path、列清单，最后回调 endVisit。 */
    @Override
    public void accept0(MySqlASTVisitor v) {
        if (v.visit(this)) {
            acceptChild(v, expr);
            acceptChild(v, path);
            acceptChild(v, columns);
        }
        v.endVisit(this);
    }

    /** 按当前节点支持的结构返回子项，以便遍历者逐项处理。 */
    @Override
    public List<SQLObject> getChildren() {
        return null;
    }

    /** 取得表达式对应的 SQLExpr 子结构。 */
    public SQLExpr getExpr() {
        return expr;
    }

    /** 设置表达式，并把传入子节点的父引用指向当前 MySqlJSONTableExpr，使其能回溯所属语法结构。 */
    public void setExpr(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }

        this.expr = x;
    }

    /** 取得 path 对应的 SQLExpr 子结构。 */
    public SQLExpr getPath() {
        return path;
    }

    /** 设置 path，并把传入子节点的父引用指向当前 MySqlJSONTableExpr，使其能回溯所属语法结构。 */
    public void setPath(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.path = x;
    }

    /** 返回对象持有的 columns 集合，调用方取得的是同一个容器引用。 */
    public List<Column> getColumns() {
        return columns;
    }

    /** 追加列节点，并把传入子节点的父引用指向当前 MySqlJSONTableExpr，使其能回溯所属语法结构。 */
    public void addColumn(Column column) {
        column.setParent(this);
        this.columns.add(column);
    }

    /** mysql 方言的 COLUMN 语法节点，保存 nestedColumns、名称节点、SQL 数据类型等。 */
    public static class Column extends MySqlObjectImpl {
        private final List<Column> nestedColumns = new ArrayList<Column>();
        private SQLName name;
        private SQLDataType dataType;
        private SQLExpr path;
        private boolean ordinality;
        private boolean exists;
        private SQLExpr onError;
        private SQLExpr onEmpty;

        /** 将当前 Column 交给 MySqlASTVisitor。访问器要求继续时，依次访问名称节点、SQL 数据类型、path、onEmpty 等，最后回调 endVisit。 */
        @Override
        public void accept0(MySqlASTVisitor v) {
            if (v.visit(this)) {
                acceptChild(v, name);
                acceptChild(v, dataType);
                acceptChild(v, path);
                acceptChild(v, onEmpty);
                acceptChild(v, onError);
            }
            v.endVisit(this);
        }

        /** 取得名称节点对应的 SQLName 子结构。 */
        public SQLName getName() {
            return name;
        }

        /** 设置名称节点，并把传入子节点的父引用指向当前 Column，使其能回溯所属语法结构。 */
        public void setName(SQLName x) {
            if (x != null) {
                x.setParent(this);
            }
            this.name = x;
        }

        /** 取得 SQL 数据类型对应的 SQLDataType 子结构。 */
        public SQLDataType getDataType() {
            return dataType;
        }

        /** 设置 SQL 数据类型，并把传入子节点的父引用指向当前 Column，使其能回溯所属语法结构。 */
        public void setDataType(SQLDataType x) {
            if (x != null) {
                x.setParent(this);
            }
            this.dataType = x;
        }

        /** 取得 path 对应的 SQLExpr 子结构。 */
        public SQLExpr getPath() {
            return path;
        }

        /** 设置 path，并把传入子节点的父引用指向当前 Column，使其能回溯所属语法结构。 */
        public void setPath(SQLExpr x) {
            if (x != null) {
                x.setParent(this);
            }
            this.path = x;
        }

        /** 读取 Column 上保存的 ordinality 标志。 */
        public boolean isOrdinality() {
            return ordinality;
        }

        /** 将 ordinality 标志保存在当前语法节点上，供访问该节点时读取。 */
        public void setOrdinality(boolean ordinality) {
            this.ordinality = ordinality;
        }

        /** 读取 Column 上保存的 exists 标志。 */
        public boolean isExists() {
            return exists;
        }

        /** 将 exists 标志保存在当前语法节点上，供访问该节点时读取。 */
        public void setExists(boolean exists) {
            this.exists = exists;
        }

        /** 取得 onError 对应的 SQLExpr 子结构。 */
        public SQLExpr getOnError() {
            return onError;
        }

        /** 设置 onError，并把传入子节点的父引用指向当前 Column，使其能回溯所属语法结构。 */
        public void setOnError(SQLExpr x) {
            if (x != null) {
                x.setParent(this);
            }
            this.onError = x;
        }

        /** 取得 onEmpty 对应的 SQLExpr 子结构。 */
        public SQLExpr getOnEmpty() {
            return onEmpty;
        }

        /** 设置 onEmpty，并把传入子节点的父引用指向当前 Column，使其能回溯所属语法结构。 */
        public void setOnEmpty(SQLExpr x) {
            if (x != null) {
                x.setParent(this);
            }
            this.onEmpty = x;
        }

        /** 返回对象持有的 nestedColumns 集合，调用方取得的是同一个容器引用。 */
        public List<Column> getNestedColumns() {
            return nestedColumns;
        }

        /** 追加 nestedColumn，并把传入子节点的父引用指向当前 Column，使其能回溯所属语法结构。 */
        public void addNestedColumn(Column column) {
            column.setParent(this);
            this.nestedColumns.add(column);
        }
    }
}
