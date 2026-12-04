package com.alibaba.druid.sql.dialect.teradata.ast;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.ast.SQLTop;
import com.alibaba.druid.sql.ast.statement.SQLSelectQueryBlock;

/** teradata 方言的 TD SELECT QUERY BLOCK 语法节点，保存 top、withDeletedRows、asJson 等。 */
public class TDSelectQueryBlock extends SQLSelectQueryBlock {
    private SQLTop top;
    private boolean withDeletedRows;
    private boolean asJson;
    private TDNormalize normalize;

    public TDSelectQueryBlock(DbType dbType) {
        super(dbType);
        withDeletedRows = false;
        asJson = false;
    }

    /** 取得 top 对应的 SQLTop 子结构。 */
    public SQLTop getTop() {
        return top;
    }

    /** 设置 top，并把传入子节点的父引用指向当前 TDSelectQueryBlock，使其能回溯所属语法结构。 */
    public void setTop(SQLTop top) {
        if (top != null) {
            top.setParent(this);
        }
        this.top = top;
    }

    /** 读取 TDSelectQueryBlock 上保存的 withDeletedRows 标志。 */
    public boolean isWithDeletedRows() {
        return withDeletedRows;
    }

    /** 将 withDeletedRows 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setWithDeletedRows(boolean withDeletedRows) {
        this.withDeletedRows = withDeletedRows;
    }

    /** 读取 TDSelectQueryBlock 上保存的 asJson 标志。 */
    public boolean isAsJson() {
        return asJson;
    }

    /** 将 asJson 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setAsJson(boolean asJson) {
        this.asJson = asJson;
    }

    /** 取得 normalize 的 TDNormalize 表示，供解析后的节点读取使用。 */
    public TDNormalize getNormalize() {
        return normalize;
    }

    /** 设置 normalize，并把传入子节点的父引用指向当前 TDSelectQueryBlock，使其能回溯所属语法结构。 */
    public void setNormalize(TDNormalize normalize) {
        if (normalize != null) {
            normalize.setParent(this);
        }
        this.normalize = normalize;
    }
}
