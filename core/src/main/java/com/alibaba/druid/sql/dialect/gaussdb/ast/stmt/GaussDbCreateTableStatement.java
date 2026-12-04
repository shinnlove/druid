package com.alibaba.druid.sql.dialect.gaussdb.ast.stmt;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.statement.SQLCreateTableStatement;
import com.alibaba.druid.sql.dialect.gaussdb.ast.GaussDbDistributeBy;
import com.alibaba.druid.sql.dialect.gaussdb.ast.GaussDbObject;
import com.alibaba.druid.sql.dialect.gaussdb.visitor.GaussDbASTVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** gaussdb 方言的 CREATE TABLE 语句节点，保存 distributeBy、toGroup、toNode 等。 */
public class GaussDbCreateTableStatement extends SQLCreateTableStatement implements GaussDbObject {
    protected GaussDbDistributeBy distributeBy;
    protected SQLExpr toGroup;
    protected SQLExpr toNode;
    protected SQLExpr server;
    private SQLExpr onCommitExpr;
    private SQLExpr compressType;
    private SQLExpr rowMovementType;
    private ForeignTableMode foreignTableMode;

    /** 构造时将 gaussdb 方言传给父类作为解析或输出上下文。 */
    public GaussDbCreateTableStatement() {
        super(DbType.gaussdb);
    }

    /** 设置 distributeBy，并把传入子节点的父引用指向当前 GaussDbCreateTableStatement，使其能回溯所属语法结构。 */
    public void setDistributeBy(GaussDbDistributeBy distributeBy) {
        if (distributeBy != null) {
            distributeBy.setParent(this);
        }
        this.distributeBy = distributeBy;
    }

    /** 取得 distributeBy 的 GaussDbDistributeBy 表示，供解析后的节点读取使用。 */
    public GaussDbDistributeBy getDistributeBy() {
        return distributeBy;
    }

    /** 设置 toGroup，并把传入子节点的父引用指向当前 GaussDbCreateTableStatement，使其能回溯所属语法结构。 */
    public void setToGroup(SQLExpr toGroup) {
        if (toGroup != null) {
            toGroup.setParent(this);
        }
        this.toGroup = toGroup;
    }

    /** 取得 toGroup 对应的 SQLExpr 子结构。 */
    public SQLExpr getToGroup() {
        return toGroup;
    }

    /** 设置 toNode，并把传入子节点的父引用指向当前 GaussDbCreateTableStatement，使其能回溯所属语法结构。 */
    public void setToNode(SQLExpr toNode) {
        if (toNode != null) {
            toNode.setParent(this);
        }
        this.toNode = toNode;
    }

    /** 取得 toNode 对应的 SQLExpr 子结构。 */
    public SQLExpr getToNode() {
        return toNode;
    }

    /** 将通用访问器分派到 GaussDbASTVisitor 的重载，具体方言节点从该入口继续遍历。 */
    @Override
    public void accept0(SQLASTVisitor v) {
        if (v instanceof GaussDbASTVisitor) {
            accept0((GaussDbASTVisitor) v);
            return;
        }
        if (v.visit(this)) {
            acceptChild(v);
        }
        v.endVisit(this);
    }

    /** 将当前 GaussDbCreateTableStatement 交给 GaussDbASTVisitor。访问器要求继续时，依次访问 distributeBy。 */
    @Override
    public void accept0(GaussDbASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, this.distributeBy);
            acceptChild((SQLASTVisitor) visitor);
        }
    }

    /** 取得 onCommitExpr 对应的 SQLExpr 子结构。 */
    public SQLExpr getOnCommitExpr() {
        return onCommitExpr;
    }

    /** 把传入的 SQLExpr 直接保存为 onCommitExpr。 */
    public void setOnCommitExpr(SQLExpr onCommitExpr) {
        this.onCommitExpr = onCommitExpr;
    }

    /** 取得 compressType 对应的 SQLExpr 子结构。 */
    public SQLExpr getCompressType() {
        return compressType;
    }

    /** 把传入的 SQLExpr 直接保存为 compressType。 */
    public void setCompressType(SQLExpr compressType) {
        this.compressType = compressType;
    }

    /** 取得 rowMovementType 对应的 SQLExpr 子结构。 */
    public SQLExpr getRowMovementType() {
        return rowMovementType;
    }

    /** 把传入的 SQLExpr 直接保存为 rowMovementType。 */
    public void setRowMovementType(SQLExpr rowMovementType) {
        this.rowMovementType = rowMovementType;
    }
    /** 取得 server 对应的 SQLExpr 子结构。 */
    public SQLExpr getServer() {
        return server;
    }

    /** 设置 server，并把传入子节点的父引用指向当前 GaussDbCreateTableStatement，使其能回溯所属语法结构。 */
    public void setServer(SQLExpr server) {
        if (server != null) {
            server.setParent(this);
        }
        this.server = server;
    }

    /** 取得 foreignTableMode 的 ForeignTableMode 表示，供解析后的节点读取使用。 */
    public ForeignTableMode getForeignTableMode() {
        return foreignTableMode;
    }

    /** 用传入的 ForeignTableMode 替换当前 ForeignTableMode 属性引用。 */
    public void setForeignTableMode(ForeignTableMode foreignTableMode) {
        this.foreignTableMode = foreignTableMode;
    }

    /** 列举 gaussdb 方言节点的 ForeignTableMode 取值，包括 WRITE_ONLY、READ_ONLY、READ_WRITE。 */
    public enum ForeignTableMode {
        WRITE_ONLY, READ_ONLY, READ_WRITE
    }
}
