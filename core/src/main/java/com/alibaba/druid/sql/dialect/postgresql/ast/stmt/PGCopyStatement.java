package com.alibaba.druid.sql.dialect.postgresql.ast.stmt;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.SQLStatementImpl;
import com.alibaba.druid.sql.ast.statement.SQLAssignItem;
import com.alibaba.druid.sql.ast.statement.SQLExprTableSource;
import com.alibaba.druid.sql.ast.statement.SQLSelect;
import com.alibaba.druid.sql.dialect.postgresql.visitor.PGASTVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** postgresql 方言的 COPY 语句节点，保存表节点、列清单、查询主体等。 */
public class PGCopyStatement extends SQLStatementImpl implements PGSQLStatement {
    private SQLExprTableSource table;
    private final List<SQLName> columns = new ArrayList<SQLName>();
    private SQLSelect query;
    private boolean directionTo;
    private SQLExpr target; // file path, STDIN, STDOUT
    private boolean program;
    private final List<SQLAssignItem> options = new ArrayList<SQLAssignItem>();
    private SQLExpr where;

    /** 构造时将 postgresql 方言传给父类作为解析或输出上下文。 */
    public PGCopyStatement() {
        super(DbType.postgresql);
    }

    /** 取得表节点对应的 SQLExprTableSource 子结构。 */
    public SQLExprTableSource getTable() {
        return table;
    }

    /** 设置表节点，并把传入子节点的父引用指向当前 PGCopyStatement，使其能回溯所属语法结构。 */
    public void setTable(SQLExprTableSource x) {
        if (x != null) {
            x.setParent(this);
        }
        this.table = x;
    }

    /** 返回对象持有的 columns 集合，调用方取得的是同一个容器引用。 */
    public List<SQLName> getColumns() {
        return columns;
    }

    /** 取得查询主体对应的 SQLSelect 子结构。 */
    public SQLSelect getQuery() {
        return query;
    }

    /** 设置查询主体，并把传入子节点的父引用指向当前 PGCopyStatement，使其能回溯所属语法结构。 */
    public void setQuery(SQLSelect x) {
        if (x != null) {
            x.setParent(this);
        }
        this.query = x;
    }

    /** 读取 PGCopyStatement 上保存的 directionTo 标志。 */
    public boolean isDirectionTo() {
        return directionTo;
    }

    /** 将 directionTo 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setDirectionTo(boolean directionTo) {
        this.directionTo = directionTo;
    }

    /** 取得目标节点对应的 SQLExpr 子结构。 */
    public SQLExpr getTarget() {
        return target;
    }

    /** 设置目标节点，并把传入子节点的父引用指向当前 PGCopyStatement，使其能回溯所属语法结构。 */
    public void setTarget(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.target = x;
    }

    /** 读取 PGCopyStatement 上保存的 program 标志。 */
    public boolean isProgram() {
        return program;
    }

    /** 将 program 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setProgram(boolean program) {
        this.program = program;
    }

    /** 返回对象持有的 options 集合，调用方取得的是同一个容器引用。 */
    public List<SQLAssignItem> getOptions() {
        return options;
    }

    /** 取得 WHERE 筛选条件对应的 SQLExpr 子结构。 */
    public SQLExpr getWhere() {
        return where;
    }

    /** 设置 WHERE 筛选条件，并把传入子节点的父引用指向当前 PGCopyStatement，使其能回溯所属语法结构。 */
    public void setWhere(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.where = x;
    }

    /** 将通用访问器分派到 PGASTVisitor 的重载，具体方言节点从该入口继续遍历。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor instanceof PGASTVisitor) {
            accept0((PGASTVisitor) visitor);
        }
    }

    /** 将当前 PGCopyStatement 交给 PGASTVisitor。访问器要求继续时，依次访问表节点、列清单、查询主体、目标节点等，最后回调 endVisit。 */
    @Override
    public void accept0(PGASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, table);
            acceptChild(visitor, columns);
            acceptChild(visitor, query);
            acceptChild(visitor, target);
            acceptChild(visitor, options);
            acceptChild(visitor, where);
        }
        visitor.endVisit(this);
    }
}
