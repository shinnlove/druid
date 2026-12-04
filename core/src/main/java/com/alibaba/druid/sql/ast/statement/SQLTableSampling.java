package com.alibaba.druid.sql.ast.statement;

import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLObjectImpl;
import com.alibaba.druid.sql.ast.SQLReplaceable;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** 通用 SQL 的 TABLE SAMPLING 语法节点，保存 bucket、outOf、ON 条件等。 */
public class SQLTableSampling extends SQLObjectImpl implements SQLReplaceable {
    private SQLExpr bucket;
    private SQLExpr outOf;
    private SQLExpr on;
    private SQLExpr percent;
    private SQLExpr rows;
    private SQLExpr byteLength;

    private boolean bernoulli;
    private boolean system;

    /** 构造 SQLTableSampling 的副本，bucket、outOf、ON 条件等使用各自的 clone 复制。 */
    public SQLTableSampling clone() {
        SQLTableSampling x = new SQLTableSampling();

        if (bucket != null) {
            x.setBucket(bucket.clone());
        }

        if (outOf != null) {
            x.setOutOf(outOf.clone());
        }

        if (on != null) {
            x.setOn(on.clone());
        }

        if (percent != null) {
            x.setPercent(percent.clone());
        }

        if (rows != null) {
            x.setRows(rows.clone());
        }

        if (byteLength != null) {
            x.setByteLength(byteLength.clone());
        }

        x.bernoulli = bernoulli;
        x.system = system;
        return x;
    }

    /** 取得 bucket 对应的 SQLExpr 子结构。 */
    public SQLExpr getBucket() {
        return bucket;
    }

    /** 设置 bucket，并把传入子节点的父引用指向当前 SQLTableSampling，使其能回溯所属语法结构。 */
    public void setBucket(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.bucket = x;
    }

    /** 取得 outOf 对应的 SQLExpr 子结构。 */
    public SQLExpr getOutOf() {
        return outOf;
    }

    /** 设置 outOf，并把传入子节点的父引用指向当前 SQLTableSampling，使其能回溯所属语法结构。 */
    public void setOutOf(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.outOf = x;
    }

    /** 取得 ON 条件对应的 SQLExpr 子结构。 */
    public SQLExpr getOn() {
        return on;
    }

    /** 设置 ON 条件，并把传入子节点的父引用指向当前 SQLTableSampling，使其能回溯所属语法结构。 */
    public void setOn(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.on = x;
    }

    /** 取得 percent 对应的 SQLExpr 子结构。 */
    public SQLExpr getPercent() {
        return percent;
    }

    /** 设置 percent，并把传入子节点的父引用指向当前 SQLTableSampling，使其能回溯所属语法结构。 */
    public void setPercent(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.percent = x;
    }

    /** 将当前 SQLTableSampling 交给 SQLASTVisitor。访问器要求继续时，依次访问 bucket、outOf、ON 条件、percent 等，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor v) {
        if (v.visit(this)) {
            acceptChild(v, bucket);
            acceptChild(v, outOf);
            acceptChild(v, on);
            acceptChild(v, percent);
            acceptChild(v, byteLength);
        }
        v.endVisit(this);
    }

    /** 按原子节点引用定位可替换项，可更新 bucket、outOf、ON 条件等。 */
    @Override
    public boolean replace(SQLExpr expr, SQLExpr target) {
        if (bucket == expr) {
            setBucket(target);
            return true;
        }

        if (outOf == expr) {
            setOutOf(target);
            return true;
        }

        if (on == expr) {
            setOn(target);
            return true;
        }

        if (percent == expr) {
            setPercent(target);
            return true;
        }

        if (byteLength == expr) {
            setByteLength(target);
            return true;
        }
        return false;
    }

    /** 取得 byteLength 对应的 SQLExpr 子结构。 */
    public SQLExpr getByteLength() {
        return byteLength;
    }

    /** 设置 byteLength，并把传入子节点的父引用指向当前 SQLTableSampling，使其能回溯所属语法结构。 */
    public void setByteLength(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.byteLength = x;
    }

    /** 取得 rows 对应的 SQLExpr 子结构。 */
    public SQLExpr getRows() {
        return rows;
    }

    /** 设置 rows，并把传入子节点的父引用指向当前 SQLTableSampling，使其能回溯所属语法结构。 */
    public void setRows(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.rows = x;
    }

    /** 读取 SQLTableSampling 上保存的 bernoulli 标志。 */
    public boolean isBernoulli() {
        return bernoulli;
    }

    /** 将 bernoulli 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setBernoulli(boolean bernoulli) {
        this.bernoulli = bernoulli;
    }

    /** 读取 SQLTableSampling 上保存的 system 标志。 */
    public boolean isSystem() {
        return system;
    }

    /** 将 system 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setSystem(boolean system) {
        this.system = system;
    }
}
