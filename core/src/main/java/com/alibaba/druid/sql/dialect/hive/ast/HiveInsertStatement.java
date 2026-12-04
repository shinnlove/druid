package com.alibaba.druid.sql.dialect.hive.ast;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.ast.SQLCommentHint;
import com.alibaba.druid.sql.ast.SQLStatement;
import com.alibaba.druid.sql.ast.statement.SQLAssignItem;
import com.alibaba.druid.sql.ast.statement.SQLInsertStatement;
import com.alibaba.druid.sql.dialect.hive.visitor.HiveASTVisitor;
import com.alibaba.druid.sql.dialect.odps.visitor.OdpsASTVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** hive 方言的 INSERT 语句节点，保存 IF NOT EXISTS 标志。 */
public class HiveInsertStatement extends SQLInsertStatement implements SQLStatement {
    private boolean ifNotExists;

    public HiveInsertStatement() {
        dbType = DbType.hive;
        partitions = new ArrayList<SQLAssignItem>();
    }

    /** 新建 HiveInsertStatement，交给 cloneTo 复制节点内容后返回。 */
    public HiveInsertStatement clone() {
        HiveInsertStatement x = new HiveInsertStatement();
        super.cloneTo(x);
        return x;
    }

    /** 将通用访问器分派到 OdpsASTVisitor 的重载，具体方言节点从该入口继续遍历。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor instanceof OdpsASTVisitor) {
            accept0((OdpsASTVisitor) visitor);
        } else if (visitor instanceof HiveASTVisitor) {
            accept0((HiveASTVisitor) visitor);
        } else {
            super.accept0(visitor);
        }
    }

    /** 将当前 HiveInsertStatement 交给 HiveASTVisitor。访问器要求继续时，依次访问 with、表来源、分区清单、valuesList 列表等，最后回调 endVisit。 */
    protected void accept0(HiveASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, with);
            acceptChild(visitor, tableSource);
            acceptChild(visitor, partitions);
            acceptChild(visitor, valuesList);
            acceptChild(visitor, query);
        }
        visitor.endVisit(this);
    }

    /** 将当前 HiveInsertStatement 交给 OdpsASTVisitor。访问器要求继续时，依次访问 with、表来源、分区清单、valuesList 列表等，最后回调 endVisit。 */
    protected void accept0(OdpsASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, with);
            acceptChild(visitor, tableSource);
            acceptChild(visitor, partitions);
            acceptChild(visitor, valuesList);
            acceptChild(visitor, query);
        }
        visitor.endVisit(this);
    }

    @Override
    public List<SQLCommentHint> getHeadHintsDirect() {
        return null;
    }

    /** 读取 IF NOT EXISTS 标志，结果来自当前对象的 ifNotExists 字段。 */
    public boolean isIfNotExists() {
        return ifNotExists;
    }

    /** 更新 IF NOT EXISTS 标志，后续读取使用当前字段 ifNotExists。 */
    public void setIfNotExists(boolean ifNotExists) {
        this.ifNotExists = ifNotExists;
    }
}
