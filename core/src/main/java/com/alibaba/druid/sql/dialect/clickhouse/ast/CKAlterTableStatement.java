package com.alibaba.druid.sql.dialect.clickhouse.ast;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.SQLStatementImpl;
import com.alibaba.druid.sql.ast.statement.SQLAlterStatement;

/** clickhouse 方言的 CK ALTER TABLE 语句节点，保存表名、clusterName。 */
public abstract class CKAlterTableStatement extends SQLStatementImpl implements SQLAlterStatement {
    private SQLName tableName;

    private SQLName clusterName;

    /** 通过父类构造入口传递 dbType。 */
    public CKAlterTableStatement(DbType dbType) {
        super(dbType);
    }

    /** 取得表名对应的 SQLName 子结构。 */
    public SQLName getTableName() {
        return tableName;
    }

    /** 把传入的 SQLName 直接保存为表名。 */
    public void setTableName(SQLName tableName) {
        this.tableName = tableName;
    }

    /** 取得 clusterName 对应的 SQLName 子结构。 */
    public SQLName getClusterName() {
        return clusterName;
    }

    /** 把传入的 SQLName 直接保存为 clusterName。 */
    public void setClusterName(SQLName clusterName) {
        this.clusterName = clusterName;
    }
}
