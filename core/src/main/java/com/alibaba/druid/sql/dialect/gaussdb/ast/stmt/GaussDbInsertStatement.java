package com.alibaba.druid.sql.dialect.gaussdb.ast.stmt;

import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.dialect.postgresql.ast.stmt.PGInsertStatement;

import java.util.ArrayList;
import java.util.List;

/** gaussdb 方言的 INSERT 语句节点，保存 isIgnore、duplicateKeyUpdate。 */
public class GaussDbInsertStatement extends PGInsertStatement {
    private boolean isIgnore;
    private final List<SQLExpr> duplicateKeyUpdate = new ArrayList<SQLExpr>();

    /** 将 isIgnore 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setIgnore(boolean ignore) {
        isIgnore = ignore;
    }

    /** 读取 GaussDbInsertStatement 上保存的 isIgnore 标志。 */
    public boolean isIgnore() {
        return isIgnore;
    }

    /** 返回对象持有的 duplicateKeyUpdate 集合，调用方取得的是同一个容器引用。 */
    public List<SQLExpr> getDuplicateKeyUpdate() {
        return duplicateKeyUpdate;
    }
}
