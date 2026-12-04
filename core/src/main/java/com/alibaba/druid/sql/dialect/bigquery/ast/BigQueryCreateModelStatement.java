package com.alibaba.druid.sql.dialect.bigquery.ast;

import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.SQLStatement;
import com.alibaba.druid.sql.ast.SQLStatementImpl;
import com.alibaba.druid.sql.ast.statement.SQLAssignItem;
import com.alibaba.druid.sql.dialect.bigquery.visitor.BigQueryVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** bigquery 方言的 CREATE MODEL 语句节点，保存 IF NOT EXISTS 标志、替换标志、名称节点等。 */
public class BigQueryCreateModelStatement extends SQLStatementImpl implements BigQueryObject {
    private boolean ifNotExists;
    private boolean replace;

    private SQLName name;
    private final List<SQLAssignItem> options = new ArrayList<>();
    private SQLStatement trainingData;
    private SQLStatement customHoliday;

    /** 取得名称节点对应的 SQLName 子结构。 */
    public SQLName getName() {
        return name;
    }

    /** 设置名称节点，并把传入子节点的父引用指向当前 BigQueryCreateModelStatement，使其能回溯所属语法结构。 */
    public void setName(SQLName x) {
        if (x != null) {
            x.setParent(this);
        }
        this.name = x;
    }

    /** 返回对象持有的 options 集合，调用方取得的是同一个容器引用。 */
    public List<SQLAssignItem> getOptions() {
        return options;
    }

    /** 读取 IF NOT EXISTS 标志，结果来自当前对象的 ifNotExists 字段。 */
    public boolean isIfNotExists() {
        return ifNotExists;
    }

    /** 更新 IF NOT EXISTS 标志，后续读取使用当前字段 ifNotExists。 */
    public void setIfNotExists(boolean ifNotExists) {
        this.ifNotExists = ifNotExists;
    }

    /** 读取替换标志，结果来自当前对象的 replace 字段。 */
    public boolean isReplace() {
        return replace;
    }

    /** 更新替换标志，后续读取使用当前字段 replace。 */
    public void setReplace(boolean replace) {
        this.replace = replace;
    }

    /** 取得 trainingData 对应的 SQLStatement 子结构。 */
    public SQLStatement getTrainingData() {
        return trainingData;
    }

    /** 设置 trainingData，并把传入子节点的父引用指向当前 BigQueryCreateModelStatement，使其能回溯所属语法结构。 */
    public void setTrainingData(SQLStatement x) {
        if (x != null) {
            x.setParent(this);
        }
        this.trainingData = x;
    }

    /** 取得 customHoliday 对应的 SQLStatement 子结构。 */
    public SQLStatement getCustomHoliday() {
        return customHoliday;
    }

    /** 设置 customHoliday，并把传入子节点的父引用指向当前 BigQueryCreateModelStatement，使其能回溯所属语法结构。 */
    public void setCustomHoliday(SQLStatement x) {
        if (x != null) {
            x.setParent(this);
        }
        this.customHoliday = x;
    }

    /** 将通用访问器分派到 BigQueryVisitor 的重载，具体方言节点从该入口继续遍历。 */
    @Override
    public void accept0(SQLASTVisitor v) {
        if (v instanceof BigQueryVisitor) {
            accept0((BigQueryVisitor) v);
        } else {
            super.accept0(v);
        }
    }

    /** 将当前 BigQueryCreateModelStatement 交给 BigQueryVisitor。访问器要求继续时，依次访问名称节点。 */
    @Override
    public void accept0(BigQueryVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, name);
        }
    }
}
