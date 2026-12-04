package com.alibaba.druid.sql.ast.statement;

import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.SQLStatement;
import com.alibaba.druid.sql.ast.SQLStatementImpl;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** 通用 SQL 的 FOR 语句节点，保存索引、isReverse、range 等。 */
public class SQLForStatement extends SQLStatementImpl {
    protected SQLName index;
    protected boolean isReverse;
    protected SQLExpr range;

    protected List<SQLStatement> statements = new ArrayList<SQLStatement>();

    public SQLForStatement() {
    }

    /** 取得索引对应的 SQLName 子结构。 */
    public SQLName getIndex() {
        return index;
    }

    /** 把传入的 SQLName 直接保存为索引。 */
    public void setIndex(SQLName index) {
        this.index = index;
    }

    /** 将 isReverse 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setReverse(boolean isReverse) {
        this.isReverse = isReverse;
    }

    /** 读取 SQLForStatement 上保存的 isReverse 标志。 */
    public boolean isReverse() {
        return isReverse;
    }

    /** 取得 range 对应的 SQLExpr 子结构。 */
    public SQLExpr getRange() {
        return range;
    }

    /** 设置 range，并把传入子节点的父引用指向当前 SQLForStatement，使其能回溯所属语法结构。 */
    public void setRange(SQLExpr range) {
        if (range != null) {
            range.setParent(this);
        }
        this.range = range;
    }

    /** 返回对象持有的 statements 集合，调用方取得的是同一个容器引用。 */
    public List<SQLStatement> getStatements() {
        return statements;
    }

    /** 将当前 SQLForStatement 交给 SQLASTVisitor。访问器要求继续时，依次访问索引、range、语句列表，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor v) {
        if (v.visit(this)) {
            acceptChild(v, index);
            acceptChild(v, range);
            acceptChild(v, statements);
        }
        v.endVisit(this);

    }
}
