package com.alibaba.druid.sql.dialect.teradata.ast;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.ast.statement.SQLCreateTableStatement;
import com.alibaba.druid.sql.ast.statement.SQLPrimaryKey;
import com.alibaba.druid.sql.dialect.teradata.visitor.TDASTVisitor;

/** teradata 方言的 TD CREATE TABLE 语句节点，保存 onCommitRows、primaryKey。 */
public class TDCreateTableStatement extends SQLCreateTableStatement implements TDObject {
    private OnCommitType onCommitRows;
    private SQLPrimaryKey primaryKey;
    /** 取得 onCommitRows 的 OnCommitType 表示，供解析后的节点读取使用。 */
    public OnCommitType getOnCommitRows() {
        return onCommitRows;
    }

    /** 用传入的 OnCommitType 替换当前 OnCommitRows 属性引用。 */
    public void setOnCommitRows(OnCommitType onCommitRows) {
        this.onCommitRows = onCommitRows;
    }

    /** 取得 primaryKey 对应的 SQLPrimaryKey 子结构。 */
    public SQLPrimaryKey getPrimaryKey() {
        return primaryKey;
    }

    /** 设置 primaryKey，并把传入子节点的父引用指向当前 TDCreateTableStatement，使其能回溯所属语法结构。 */
    public void setPrimaryKey(SQLPrimaryKey primaryKey) {
        if (primaryKey != null) {
            primaryKey.setParent(this);
        }
        this.primaryKey = primaryKey;
    }

    /** 通过父类构造入口传递 dbType。 */
    public TDCreateTableStatement(DbType dbType) {
        super(dbType);
    }
    /** 将当前 TDCreateTableStatement 交给 TDASTVisitor，最后回调 endVisit。 */
    @Override
    public void accept0(TDASTVisitor visitor) {
        if (visitor.visit(this)) {
            visitor.endVisit(this);
        }
    }

    /** 列举 teradata 方言节点的 OnCommitType 取值，包括 DELETE、PRESERVE。 */
    public enum OnCommitType {
        DELETE,
        PRESERVE
    }
}
