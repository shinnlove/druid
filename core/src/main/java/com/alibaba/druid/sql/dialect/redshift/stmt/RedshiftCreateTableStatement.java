package com.alibaba.druid.sql.dialect.redshift.stmt;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.statement.SQLCreateTableStatement;
import com.alibaba.druid.sql.dialect.redshift.visitor.RedshiftASTVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** redshift 方言的 CREATE TABLE 语句节点，保存 distStyle、distKey、backup 等。 */
public class RedshiftCreateTableStatement extends SQLCreateTableStatement implements RedshiftObject {
    private SQLExpr distStyle;
    private SQLExpr distKey;
    private SQLExpr backup;
    private RedshiftSortKey sortKey;
    private boolean encodeAuto;

    public RedshiftCreateTableStatement() {
        super(DbType.redshift);
        encodeAuto = false;
    }

    /** 向调用方提供当前对象持有的 SQLExpr，底层引用保存在 distStyle。 */
    public SQLExpr getDistStyle() {
        return distStyle;
    }

    /** 设置 distStyle，并把传入子节点的父引用指向当前 RedshiftCreateTableStatement，使其能回溯所属语法结构。 */
    public void setDistStyle(SQLExpr distStyle) {
        if (distStyle != null) {
            distStyle.setParent(this);
        }
        this.distStyle = distStyle;
    }

    /** 向调用方提供当前对象持有的 SQLExpr，底层引用保存在 distKey。 */
    public SQLExpr getDistKey() {
        return distKey;
    }

    /** 设置 distKey，并把传入子节点的父引用指向当前 RedshiftCreateTableStatement，使其能回溯所属语法结构。 */
    public void setDistKey(SQLExpr distKey) {
        if (distKey != null) {
            distKey.setParent(this);
        }
        this.distKey = distKey;
    }

    /** 向调用方提供当前对象持有的 RedshiftSortKey，底层引用保存在 sortKey。 */
    public RedshiftSortKey getSortKey() {
        return sortKey;
    }

    /** 设置 sortKey，并把传入子节点的父引用指向当前 RedshiftCreateTableStatement，使其能回溯所属语法结构。 */
    public void setSortKey(RedshiftSortKey sortKey) {
        if (sortKey != null) {
            sortKey.setParent(this);
        }
        this.sortKey = sortKey;
    }

    /** 读取 RedshiftCreateTableStatement 上保存的 encodeAuto 标志。 */
    public boolean isEncodeAuto() {
        return encodeAuto;
    }

    /** 将 encodeAuto 标志写入当前 RedshiftCreateTableStatement 实例。 */
    public void setEncodeAuto(boolean encodeAuto) {
        this.encodeAuto = encodeAuto;
    }

    /** 向调用方提供当前对象持有的 SQLExpr，底层引用保存在 backup。 */
    public SQLExpr getBackup() {
        return backup;
    }

    /** 设置 backup，并把传入子节点的父引用指向当前 RedshiftCreateTableStatement，使其能回溯所属语法结构。 */
    public void setBackup(SQLExpr backup) {
        if (backup != null) {
            backup.setParent(this);
        }
        this.backup = backup;
    }

    /** 将通用访问器分派到 RedshiftASTVisitor 的重载，具体方言节点从该入口继续遍历。 */
    @Override
    public void accept0(SQLASTVisitor v) {
        if (v instanceof RedshiftASTVisitor) {
            accept0((RedshiftASTVisitor) v);
        } else {
            super.accept0(v);
        }
    }

    /** 将当前 RedshiftCreateTableStatement 交给 RedshiftASTVisitor。访问器要求继续时，依次访问 backup、distStyle、distKey、sortKey。 */
    @Override
    public void accept0(RedshiftASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, this.backup);
            acceptChild(visitor, this.distStyle);
            acceptChild(visitor, this.distKey);
            acceptChild(visitor, this.sortKey);
        }
    }
}
