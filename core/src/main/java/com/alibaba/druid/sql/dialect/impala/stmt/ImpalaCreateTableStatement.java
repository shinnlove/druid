package com.alibaba.druid.sql.dialect.impala.stmt;

import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.dialect.hive.stmt.HiveCreateTableStatement;

/** impala 方言的 CREATE TABLE 语句节点，保存 unCached、cachedPool、cachedReplication。 */
public class ImpalaCreateTableStatement extends HiveCreateTableStatement {
    private boolean unCached;
    private SQLExpr cachedPool;
    private int cachedReplication = -1;

    /** 以 cachedPool 不等于 null 为成立条件。 */
    public boolean isCached() {
        return cachedPool != null;
    }

    /** 向调用方提供当前对象持有的 SQLExpr，底层引用保存在 cachedPool。 */
    public SQLExpr getCachedPool() {
        return cachedPool;
    }

    /** 用传入的 SQLExpr 替换当前 CachedPool 属性引用。 */
    public void setCachedPool(SQLExpr cachedPool) {
        this.cachedPool = cachedPool;
    }

    public int getCachedReplication() {
        return cachedReplication;
    }

    /** 将 cachedReplication 数值写入当前 ImpalaCreateTableStatement 实例。 */
    public void setCachedReplication(int cachedReplication) {
        this.cachedReplication = cachedReplication;
    }

    /** 读取 ImpalaCreateTableStatement 上保存的 unCached 标志。 */
    public boolean isUnCached() {
        return unCached;
    }

    /** 将 unCached 标志写入当前 ImpalaCreateTableStatement 实例。 */
    public void setUnCached(boolean unCached) {
        this.unCached = unCached;
    }
}
