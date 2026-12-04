package com.alibaba.druid.sql.dialect.starrocks.ast.statement;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.ast.DistributedByType;
import com.alibaba.druid.sql.ast.statement.SQLAssignItem;
import com.alibaba.druid.sql.ast.statement.SQLCreateTableStatement;
import com.alibaba.druid.sql.ast.statement.SQLSelectOrderByItem;
import com.alibaba.druid.sql.dialect.starrocks.ast.StarRocksObject;
import com.alibaba.druid.sql.dialect.starrocks.visitor.StarRocksASTVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** starrocks 方言的 CREATE TABLE 语句节点，保存 distributedByType、distributedBy、brokerProperties。 */
public class StarRocksCreateTableStatement extends SQLCreateTableStatement implements StarRocksObject {
    protected DistributedByType distributedByType;
    protected final List<SQLSelectOrderByItem> distributedBy = new ArrayList<>();
    protected final List<SQLAssignItem> brokerProperties = new ArrayList<>();
    /** 构造时将 starrocks 方言传给父类作为解析或输出上下文。 */
    public StarRocksCreateTableStatement() {
        super(DbType.starrocks);
    }

    /** 取得 distributedByType 的 DistributedByType 表示，供解析后的节点读取使用。 */
    public DistributedByType getDistributedByType() {
        return distributedByType;
    }

    /** 用传入的 DistributedByType 替换当前 DistributedByType 属性引用。 */
    public void setDistributedByType(DistributedByType distributedByType) {
        this.distributedByType = distributedByType;
    }

    /** 返回对象持有的 distributedBy 集合，调用方取得的是同一个容器引用。 */
    public List<SQLSelectOrderByItem> getDistributedBy() {
        return distributedBy;
    }

    /** 返回对象持有的 brokerProperties 集合，调用方取得的是同一个容器引用。 */
    public List<SQLAssignItem> getBrokerProperties() {
        return brokerProperties;
    }

    /** 将通用访问器分派到 StarRocksASTVisitor 的重载，具体方言节点从该入口继续遍历。 */
    @Override
    protected void accept0(SQLASTVisitor v) {
        if (v instanceof StarRocksASTVisitor) {
            accept0((StarRocksASTVisitor) v);
            return;
        }
        super.accept0(v);
    }

    /** 将当前 StarRocksCreateTableStatement 交给 StarRocksASTVisitor。访问器要求继续时，依次访问存储引擎、ORDER BY 排序子句，最后回调 endVisit。 */
    @Override
    public void accept0(StarRocksASTVisitor v) {
        if (v.visit(this)) {
            super.acceptChild(v);
            acceptChild(v, engine);
            acceptChild(v, orderBy);
        }
        v.endVisit(this);
    }
}
