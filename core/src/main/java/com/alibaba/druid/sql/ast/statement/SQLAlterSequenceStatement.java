package com.alibaba.druid.sql.ast.statement;

import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.SQLObject;
import com.alibaba.druid.sql.ast.SQLStatementImpl;
import com.alibaba.druid.sql.ast.expr.SQLPropertyExpr;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** 通用 SQL 的 ALTER SEQUENCE 语句节点，保存名称节点、withCache、startWith 等。 */
public class SQLAlterSequenceStatement extends SQLStatementImpl implements SQLAlterStatement {
    private SQLName name;

    private Boolean withCache;
    private SQLExpr startWith;
    private SQLExpr incrementBy;
    private SQLExpr minValue;
    private SQLExpr maxValue;
    private boolean noMaxValue;
    private boolean noMinValue;

    private Boolean cycle;
    private Boolean cache;
    private SQLExpr cacheValue;

    private boolean restart;
    private SQLExpr restartWith;

    private Boolean order;

    private boolean changeToSimple;
    private boolean changeToGroup;
    private boolean changeToTime;

    public SQLAlterSequenceStatement() {
    }

    /**
     * 将当前 SQLAlterSequenceStatement 交给 SQLASTVisitor。访问器要求继续时，依次访问名称节点、startWith、incrementBy、minValue 等，最后回调 endVisit。
     */
    @Override
    public void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, name);
            acceptChild(visitor, startWith);
            acceptChild(visitor, incrementBy);
            acceptChild(visitor, minValue);
            acceptChild(visitor, maxValue);
        }
        visitor.endVisit(this);
    }

    /** 以子节点列表形式暴露名称节点、startWith、incrementBy、minValue 等，供外部统一遍历。 */
    @Override
    public List<SQLObject> getChildren() {
        List<SQLObject> children = new ArrayList<SQLObject>();
        if (name != null) {
            children.add(name);
        }
        if (startWith != null) {
            children.add(startWith);
        }
        if (incrementBy != null) {
            children.add(incrementBy);
        }
        if (minValue != null) {
            children.add(minValue);
        }
        if (maxValue != null) {
            children.add(maxValue);
        }
        return children;
    }

    /** 取得名称节点对应的 SQLName 子结构。 */
    public SQLName getName() {
        return name;
    }

    /** 把传入的 SQLName 直接保存为名称节点。 */
    public void setName(SQLName name) {
        this.name = name;
    }

    /** 取得 startWith 对应的 SQLExpr 子结构。 */
    public SQLExpr getStartWith() {
        return startWith;
    }

    /** 把传入的 SQLExpr 直接保存为 startWith。 */
    public void setStartWith(SQLExpr startWith) {
        this.startWith = startWith;
    }

    /** 取得 incrementBy 对应的 SQLExpr 子结构。 */
    public SQLExpr getIncrementBy() {
        return incrementBy;
    }

    /** 把传入的 SQLExpr 直接保存为 incrementBy。 */
    public void setIncrementBy(SQLExpr incrementBy) {
        this.incrementBy = incrementBy;
    }

    /** 取得 maxValue 对应的 SQLExpr 子结构。 */
    public SQLExpr getMaxValue() {
        return maxValue;
    }

    /** 把传入的 SQLExpr 直接保存为 maxValue。 */
    public void setMaxValue(SQLExpr maxValue) {
        this.maxValue = maxValue;
    }

    /** 读取 SQLAlterSequenceStatement 上保存的 cycle 标志。 */
    public Boolean getCycle() {
        return cycle;
    }

    /** 将 cycle 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setCycle(Boolean cycle) {
        this.cycle = cycle;
    }

    /** 读取缓存，结果来自当前对象的 cache 字段。 */
    public Boolean getCache() {
        return cache;
    }

    /** 更新缓存，后续读取使用当前字段 cache。 */
    public void setCache(Boolean cache) {
        this.cache = cache;
    }

    /** 读取 SQLAlterSequenceStatement 上保存的 withCache 标志。 */
    public Boolean getWithCache() {
        return withCache;
    }

    /** 将 withCache 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setWithCache(Boolean withCache) {
        this.withCache = withCache;
    }

    /** 读取 SQLAlterSequenceStatement 上保存的 order 标志。 */
    public Boolean getOrder() {
        return order;
    }

    /** 将 order 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setOrder(Boolean order) {
        this.order = order;
    }

    /** 取得 minValue 对应的 SQLExpr 子结构。 */
    public SQLExpr getMinValue() {
        return minValue;
    }

    /** 把传入的 SQLExpr 直接保存为 minValue。 */
    public void setMinValue(SQLExpr minValue) {
        this.minValue = minValue;
    }

    /** 读取 SQLAlterSequenceStatement 上保存的 noMaxValue 标志。 */
    public boolean isNoMaxValue() {
        return noMaxValue;
    }

    /** 将 noMaxValue 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setNoMaxValue(boolean noMaxValue) {
        this.noMaxValue = noMaxValue;
    }

    /** 读取 SQLAlterSequenceStatement 上保存的 noMinValue 标志。 */
    public boolean isNoMinValue() {
        return noMinValue;
    }

    /** 将 noMinValue 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setNoMinValue(boolean noMinValue) {
        this.noMinValue = noMinValue;
    }

    /** 根据运行时类型分别处理 SQLPropertyExpr，对应分支可在此方法中定位。 */
    public String getSchema() {
        SQLName name = getName();
        if (name == null) {
            return null;
        }

        if (name instanceof SQLPropertyExpr) {
            return ((SQLPropertyExpr) name).getOwnernName();
        }

        return null;
    }

    /** 取得 cacheValue 对应的 SQLExpr 子结构。 */
    public SQLExpr getCacheValue() {
        return cacheValue;
    }

    /** 设置 cacheValue，并把传入子节点的父引用指向当前 SQLAlterSequenceStatement，使其能回溯所属语法结构。 */
    public void setCacheValue(SQLExpr cacheValue) {
        if (cacheValue != null) {
            cacheValue.setParent(this);
        }
        this.cacheValue = cacheValue;
    }

    /** 读取 SQLAlterSequenceStatement 上保存的 changeToSimple 标志。 */
    public boolean isChangeToSimple() {
        return changeToSimple;
    }

    /** 将 changeToSimple 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setChangeToSimple(boolean changeToSimple) {
        this.changeToSimple = changeToSimple;
    }

    /** 读取 SQLAlterSequenceStatement 上保存的 changeToGroup 标志。 */
    public boolean isChangeToGroup() {
        return changeToGroup;
    }

    /** 将 changeToGroup 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setChangeToGroup(boolean changeToGroup) {
        this.changeToGroup = changeToGroup;
    }

    /** 读取 SQLAlterSequenceStatement 上保存的 changeToTime 标志。 */
    public boolean isChangeToTime() {
        return changeToTime;
    }

    /** 将 changeToTime 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setChangeToTime(boolean changeToTime) {
        this.changeToTime = changeToTime;
    }

    /** 读取 SQLAlterSequenceStatement 上保存的 restart 标志。 */
    public boolean isRestart() {
        return restart;
    }

    /** 将 restart 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setRestart(boolean restart) {
        this.restart = restart;
    }

    /** 取得 restartWith 对应的 SQLExpr 子结构。 */
    public SQLExpr getRestartWith() {
        return restartWith;
    }

    /** 设置 restartWith，并把传入子节点的父引用指向当前 SQLAlterSequenceStatement，使其能回溯所属语法结构。 */
    public void setRestartWith(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.restartWith = x;
    }

    /** 返回 DDLObjectType.SEQUENCE 这一固定标识。 */
    @Override
    public DDLObjectType getDDLObjectType() {
        return DDLObjectType.SEQUENCE;
    }
}
