package com.alibaba.druid.sql.dialect.hive.stmt;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLObject;
import com.alibaba.druid.sql.ast.SQLStatementImpl;
import com.alibaba.druid.sql.ast.statement.SQLAssignItem;
import com.alibaba.druid.sql.ast.statement.SQLExprTableSource;
import com.alibaba.druid.sql.ast.statement.SQLExternalRecordFormat;
import com.alibaba.druid.sql.dialect.hive.visitor.HiveASTVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** hive 方言的 LOAD DATA 语句节点，保存 local、inpath、overwrite 等。 */
public class HiveLoadDataStatement extends SQLStatementImpl {
    private boolean local;
    private SQLExpr inpath;
    private boolean overwrite;
    private SQLExprTableSource into;

    private final List<SQLExpr> partition = new ArrayList<SQLExpr>(4);

    private SQLExternalRecordFormat format;
    private SQLExpr storedBy;
    private SQLExpr storedAs;
    private SQLExpr rowFormat;
    protected Map<String, SQLObject> serdeProperties = new LinkedHashMap<String, SQLObject>();
    protected SQLExpr using;

    /** 构造时将 hive 方言传给父类作为解析或输出上下文。 */
    public HiveLoadDataStatement() {
        super(DbType.hive);
    }

    /** 将通用访问器分派到 HiveASTVisitor 的重载，具体方言节点从该入口继续遍历。 */
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor instanceof HiveASTVisitor) {
            accept0((HiveASTVisitor) visitor);
        } else {
            super.accept0(visitor);
        }
    }

    /** 将当前 HiveLoadDataStatement 交给 HiveASTVisitor。访问器要求继续时，依次访问 inpath、INTO 目标、分区定义、storedAs 等，最后回调 endVisit。 */
    protected void accept0(HiveASTVisitor visitor) {
        if (visitor.visit(this)) {
            this.acceptChild(visitor, inpath);
            this.acceptChild(visitor, into);
            this.acceptChild(visitor, partition);
            this.acceptChild(visitor, storedAs);
            this.acceptChild(visitor, storedBy);
            this.acceptChild(visitor, rowFormat);
        }
        visitor.endVisit(this);
    }

    /** 读取 HiveLoadDataStatement 上保存的 local 标志。 */
    public boolean isLocal() {
        return local;
    }

    /** 将 local 标志写入当前 HiveLoadDataStatement 实例。 */
    public void setLocal(boolean local) {
        this.local = local;
    }

    /** 向调用方提供当前对象持有的 SQLExpr，底层引用保存在 inpath。 */
    public SQLExpr getInpath() {
        return inpath;
    }

    /** 设置 inpath，并把传入子节点的父引用指向当前 HiveLoadDataStatement，使其能回溯所属语法结构。 */
    public void setInpath(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.inpath = x;
    }

    /** 读取 HiveLoadDataStatement 上保存的 overwrite 标志。 */
    public boolean isOverwrite() {
        return overwrite;
    }

    /** 将 overwrite 标志写入当前 HiveLoadDataStatement 实例。 */
    public void setOverwrite(boolean overwrite) {
        this.overwrite = overwrite;
    }

    /** 读取 INTO 目标，结果来自当前对象的 into 字段。 */
    public SQLExprTableSource getInto() {
        return into;
    }

    /** 设置 INTO 目标，并把传入子节点的父引用指向当前 HiveLoadDataStatement，使其能回溯所属语法结构。 */
    public void setInto(SQLExprTableSource x) {
        if (x != null) {
            x.setParent(this);
        }
        this.into = x;
    }

    public void setInto(SQLExpr x) {
        if (x == null) {
            this.into = null;
            return;
        }

        setInto(new SQLExprTableSource(x));
    }

    /** 返回对象持有的 partition 集合，调用方取得的是同一个容器引用。 */
    public List<SQLExpr> getPartition() {
        return partition;
    }

    /** 追加 partion，并把传入子节点的父引用指向当前 HiveLoadDataStatement，使其能回溯所属语法结构。 */
    public void addPartion(SQLAssignItem item) {
        if (item != null) {
            item.setParent(this);
        }
        this.partition.add(item);
    }

    /** 向调用方提供当前对象持有的 SQLExternalRecordFormat，底层引用保存在 format。 */
    public SQLExternalRecordFormat getFormat() {
        return format;
    }

    /** 设置 format，并把传入子节点的父引用指向当前 HiveLoadDataStatement，使其能回溯所属语法结构。 */
    public void setFormat(SQLExternalRecordFormat x) {
        if (x != null) {
            x.setParent(this);
        }
        this.format = x;
    }

    /** 向调用方提供当前对象持有的 SQLExpr，底层引用保存在 storedBy。 */
    public SQLExpr getStoredBy() {
        return storedBy;
    }

    /** 设置 storedBy，并把传入子节点的父引用指向当前 HiveLoadDataStatement，使其能回溯所属语法结构。 */
    public void setStoredBy(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.storedBy = x;
    }

    /** 向调用方提供当前对象持有的 SQLExpr，底层引用保存在 storedAs。 */
    public SQLExpr getStoredAs() {
        return storedAs;
    }

    /** 设置 storedAs，并把传入子节点的父引用指向当前 HiveLoadDataStatement，使其能回溯所属语法结构。 */
    public void setStoredAs(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.storedAs = x;
    }

    /** 向调用方提供当前对象持有的 SQLExpr，底层引用保存在 rowFormat。 */
    public SQLExpr getRowFormat() {
        return rowFormat;
    }

    /** 设置 rowFormat，并把传入子节点的父引用指向当前 HiveLoadDataStatement，使其能回溯所属语法结构。 */
    public void setRowFormat(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }

        this.rowFormat = x;
    }

    /** 读取 USING 子句，结果来自当前对象的 using 字段。 */
    public SQLExpr getUsing() {
        return using;
    }

    /** 设置 USING 子句，并把传入子节点的父引用指向当前 HiveLoadDataStatement，使其能回溯所属语法结构。 */
    public void setUsing(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }

        this.using = x;
    }

    /** 返回对象持有的 serdeProperties 映射，调用方取得的是同一个容器引用。 */
    public Map<String, SQLObject> getSerdeProperties() {
        return serdeProperties;
    }
}
