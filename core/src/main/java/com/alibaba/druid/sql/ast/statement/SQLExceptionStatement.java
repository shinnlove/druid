package com.alibaba.druid.sql.ast.statement;

import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLObjectImpl;
import com.alibaba.druid.sql.ast.SQLStatement;
import com.alibaba.druid.sql.ast.SQLStatementImpl;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** 通用 SQL 的 EXCEPTION 语句节点，保存子项列表。 */
public class SQLExceptionStatement extends SQLStatementImpl {
    // TODO: merge with OracleExceptionStatement
    private List<Item> items = new ArrayList<>();

    /** 返回对象持有的 items 集合，调用方取得的是同一个容器引用。 */
    public List<Item> getItems() {
        return items;
    }

    /** 追加子项，并把传入子节点的父引用指向当前 SQLExceptionStatement，使其能回溯所属语法结构。 */
    public void addItem(Item item) {
        if (item != null) {
            item.setParent(this);
            this.items.add(item);
        }
    }

    /** 将当前 SQLExceptionStatement 交给 SQLASTVisitor。访问器要求继续时，依次访问子项列表，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor v) {
        if (v.visit(this)) {
            acceptChild(v, items);
        }
        v.endVisit(this);
    }

    /** 通用 SQL 的 ITEM 语法节点，保存 WHEN 条件、语句列表。 */
    public static class Item extends SQLObjectImpl {
        private SQLExpr when;
        private List<SQLStatement> statements = new ArrayList<SQLStatement>();

        /** 取得 WHEN 条件对应的 SQLExpr 子结构。 */
        public SQLExpr getWhen() {
            return when;
        }

        /** 把传入的 SQLExpr 直接保存为 WHEN 条件。 */
        public void setWhen(SQLExpr when) {
            this.when = when;
        }

        /** 返回对象持有的 statements 集合，调用方取得的是同一个容器引用。 */
        public List<SQLStatement> getStatements() {
            return statements;
        }

        /** 设置语句对象，并把传入子节点的父引用指向当前 Item，使其能回溯所属语法结构。 */
        public void setStatement(SQLStatement statement) {
            if (statement != null) {
                statement.setParent(this);
                this.statements.add(statement);
            }
        }

        /** 将当前 Item 交给 SQLASTVisitor。访问器要求继续时，依次访问 WHEN 条件、语句列表，最后回调 endVisit。 */
        @Override
        public void accept0(SQLASTVisitor visitor) {
            if (visitor.visit(this)) {
                acceptChild(visitor, when);
                acceptChild(visitor, statements);
            }
            visitor.endVisit(this);
        }

        /** 构造 Item 的副本，WHEN 条件、stmt 使用各自的 clone 复制。 */
        public Item clone() {
            Item x = new Item();
            if (when != null) {
                x.setWhen(when.clone());
            }
            for (SQLStatement stmt : statements) {
                SQLStatement stmt2 = stmt.clone();
                stmt2.setParent(x);
                x.statements.add(stmt2);
            }
            return x;
        }
    }
}
