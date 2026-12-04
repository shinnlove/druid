package com.alibaba.druid.sql.dialect.clickhouse.ast;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.statement.SQLAssignItem;
import com.alibaba.druid.sql.ast.statement.SQLSelectQueryBlock;

import java.util.ArrayList;
import java.util.List;

/** clickhouse 方言的 CK SELECT QUERY BLOCK 语法节点，保存 preWhere、sample、format 等。 */
public class CKSelectQueryBlock extends SQLSelectQueryBlock {
    {
        dbType = DbType.clickhouse;
    }

    private SQLExpr preWhere;
    private SQLExpr sample;
    private SQLExpr format;
    private boolean isFinal;
    private boolean withTotals;
    private boolean withFill;
    private boolean withTies;
    private List<SQLAssignItem> settings = new ArrayList<>();

    /** 取得 preWhere 对应的 SQLExpr 子结构。 */
    public SQLExpr getPreWhere() {
        return preWhere;
    }

    /** 设置 preWhere，并把传入子节点的父引用指向当前 CKSelectQueryBlock，使其能回溯所属语法结构。 */
    public void setPreWhere(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.preWhere = x;
    }

    /** 取得 sample 对应的 SQLExpr 子结构。 */
    public SQLExpr getSample() {
        return sample;
    }

    /** 设置 sample，并把传入子节点的父引用指向当前 CKSelectQueryBlock，使其能回溯所属语法结构。 */
    public void setSample(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.sample = x;
    }

    /** 取得 format 对应的 SQLExpr 子结构。 */
    public SQLExpr getFormat() {
        return format;
    }

    /** 把传入的 SQLExpr 直接保存为 format。 */
    public void setFormat(SQLExpr format) {
        this.format = format;
    }

    /** 返回对象持有的 settings 集合，调用方取得的是同一个容器引用。 */
    public List<SQLAssignItem> getSettings() {
        return settings;
    }

    /** 将 settings 切换为传入的集合引用，元素沿用调用方传入的实例。 */
    public void setSettings(List<SQLAssignItem> x) {
        this.settings = x;
    }

    /** 读取 CKSelectQueryBlock 上保存的 isFinal 标志。 */
    public boolean isFinal() {
        return isFinal;
    }
    /** 将 isFinal 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setFinal(boolean aFinal) {
        isFinal = aFinal;
    }

    /** 读取 CKSelectQueryBlock 上保存的 withTotals 标志。 */
    public boolean isWithTotals() {
        return withTotals;
    }

    /** 将 withTotals 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setWithTotals(boolean withTotals) {
        this.withTotals = withTotals;
    }

    /** 读取 CKSelectQueryBlock 上保存的 withFill 标志。 */
    public boolean isWithFill() {
        return withFill;
    }

    /** 将 withFill 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setWithFill(boolean withFill) {
        this.withFill = withFill;
    }

    /** 读取 CKSelectQueryBlock 上保存的 withTies 标志。 */
    public boolean isWithTies() {
        return withTies;
    }

    /** 将 withTies 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setWithTies(boolean withTies) {
        this.withTies = withTies;
    }
}
