package com.alibaba.druid.sql.dialect.clickhouse.ast;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.ast.statement.SQLDropTableStatement;
import com.alibaba.druid.sql.dialect.clickhouse.visitor.CKASTVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** clickhouse 方言的 CK DROP TABLE 语句节点，保存 onClusterName。 */
public class CKDropTableStatement extends SQLDropTableStatement {
    private String onClusterName;

    /** 构造时将 clickhouse 方言传给父类作为解析或输出上下文。 */
    public CKDropTableStatement() {
        super(DbType.clickhouse);
    }

    /** 通过父类构造入口传递 dbType。 */
    public CKDropTableStatement(DbType dbType) {
        super(dbType);
    }

    /** 读取 CKDropTableStatement 保存的 onClusterName 字符串。 */
    public String getOnClusterName() {
        return onClusterName;
    }

    /** 将 onClusterName 文本保存在当前语法节点上，供访问该节点时读取。 */
    public void setOnClusterName(String onClusterName) {
        this.onClusterName = onClusterName;
    }

    /** 将当前 CKDropTableStatement 交给 SQLASTVisitor。访问器要求继续时，依次访问 tableSources，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor v) {
        if (v instanceof CKASTVisitor) {
            CKASTVisitor vv = (CKASTVisitor) v;
            if (vv.visit(this)) {
                acceptChild(vv, tableSources);
            }
            vv.endVisit(this);
            return;
        }

        super.accept0(v);
    }
}
