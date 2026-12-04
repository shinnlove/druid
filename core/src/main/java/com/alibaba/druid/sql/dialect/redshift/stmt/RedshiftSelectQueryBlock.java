package com.alibaba.druid.sql.dialect.redshift.stmt;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.ast.SQLTop;
import com.alibaba.druid.sql.ast.statement.SQLSelectQueryBlock;
import com.alibaba.druid.sql.dialect.redshift.visitor.RedshiftASTVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** redshift 方言的 SELECT QUERY BLOCK 语法节点，保存 top、insertTable、insertTemp 等。 */
public class RedshiftSelectQueryBlock extends SQLSelectQueryBlock {
    private SQLTop top;
    private boolean insertTable;
    private boolean insertTemp;
    private boolean insertTemporary;

    public RedshiftSelectQueryBlock() {
        super(DbType.redshift);
        insertTable = false;
        insertTemp = false;
        insertTemporary = false;
    }

    /** 向调用方提供当前对象持有的 SQLTop，底层引用保存在 top。 */
    public SQLTop getTop() {
        return top;
    }

    /** 设置 top，并把传入子节点的父引用指向当前 RedshiftSelectQueryBlock，使其能回溯所属语法结构。 */
    public void setTop(SQLTop top) {
        if (top != null) {
            top.setParent(this);
        }
        this.top = top;
    }

    /** 读取 RedshiftSelectQueryBlock 上保存的 insertTable 标志。 */
    public boolean isInsertTable() {
        return insertTable;
    }

    /** 将 insertTable 标志写入当前 RedshiftSelectQueryBlock 实例。 */
    public void setInsertTable(boolean insertTable) {
        this.insertTable = insertTable;
    }

    /** 读取 RedshiftSelectQueryBlock 上保存的 insertTemp 标志。 */
    public boolean isInsertTemp() {
        return insertTemp;
    }

    /** 将 insertTemp 标志写入当前 RedshiftSelectQueryBlock 实例。 */
    public void setInsertTemp(boolean insertTemp) {
        this.insertTemp = insertTemp;
    }

    /** 读取 RedshiftSelectQueryBlock 上保存的 insertTemporary 标志。 */
    public boolean isInsertTemporary() {
        return insertTemporary;
    }

    /** 将 insertTemporary 标志写入当前 RedshiftSelectQueryBlock 实例。 */
    public void setInsertTemporary(boolean insertTemporary) {
        this.insertTemporary = insertTemporary;
    }

    /** 将通用访问器分派到 RedshiftASTVisitor 的重载，具体方言节点从该入口继续遍历。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor instanceof RedshiftASTVisitor) {
            accept0((RedshiftASTVisitor) visitor);
        } else {
            super.accept0(visitor);
        }
    }

    /**
     * 将当前 RedshiftSelectQueryBlock 交给 RedshiftASTVisitor。访问器要求继续时，依次访问 top、投影列清单、FROM 子句中的数据来源、WHERE 筛选条件等，最后回调 endVisit。
     */
    protected void accept0(RedshiftASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, this.top);
            acceptChild(visitor, this.selectList);
            acceptChild(visitor, this.from);
            acceptChild(visitor, this.where);
            acceptChild(visitor, this.groupBy);
        }
        visitor.endVisit(this);
    }
}
