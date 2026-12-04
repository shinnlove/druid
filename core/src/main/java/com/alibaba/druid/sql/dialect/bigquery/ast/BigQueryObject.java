package com.alibaba.druid.sql.dialect.bigquery.ast;

import com.alibaba.druid.sql.ast.SQLObject;
import com.alibaba.druid.sql.dialect.bigquery.visitor.BigQueryVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** bigquery 方言语法树中的 BigQueryObject 契约，调用方可通过 accept0 操作相应节点。 */
public interface BigQueryObject extends SQLObject {
    /** 将通用访问器分派到 BigQueryVisitor 的重载，具体方言节点从该入口继续遍历。 */
    default void accept0(SQLASTVisitor v) {
        if (v instanceof BigQueryVisitor) {
            accept0((BigQueryVisitor) v);
        }
    }

    void accept0(BigQueryVisitor v);
}
