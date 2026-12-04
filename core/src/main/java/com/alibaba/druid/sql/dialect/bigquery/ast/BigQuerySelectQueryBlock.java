package com.alibaba.druid.sql.dialect.bigquery.ast;

import com.alibaba.druid.sql.ast.SQLObjectImpl;
import com.alibaba.druid.sql.ast.statement.SQLAssignItem;
import com.alibaba.druid.sql.ast.statement.SQLSelectQueryBlock;
import com.alibaba.druid.sql.dialect.bigquery.visitor.BigQueryVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** bigquery 方言的 SELECT QUERY BLOCK 语法节点，保存 asStruct、differentialPrivacy。 */
public class BigQuerySelectQueryBlock extends SQLSelectQueryBlock
        implements BigQueryObject{
    protected boolean asStruct;
    private DifferentialPrivacy differentialPrivacy;

    /** 取得 differentialPrivacy 的 DifferentialPrivacy 表示，供解析后的节点读取使用。 */
    public DifferentialPrivacy getDifferentialPrivacy() {
        return differentialPrivacy;
    }

    /** 设置 differentialPrivacy，并把传入子节点的父引用指向当前 BigQuerySelectQueryBlock，使其能回溯所属语法结构。 */
    public void setDifferentialPrivacy(DifferentialPrivacy x) {
        if (x != null) {
            x.setParent(this);
        }
        this.differentialPrivacy = x;
    }

    /** 读取 BigQuerySelectQueryBlock 上保存的 asStruct 标志。 */
    public boolean isAsStruct() {
        return asStruct;
    }

    /** 更新 asStruct，同一字段也在 clone 中使用。 */
    public void setAsStruct(boolean asStruct) {
        this.asStruct = asStruct;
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

    /** 沿用父类 accept0 的实现。 */
    @Override
    public void accept0(BigQueryVisitor v) {
        super.accept0(v);
    }

    protected void acceptChild(SQLASTVisitor v) {
        if (differentialPrivacy != null) {
            differentialPrivacy.accept(v);
        }
        super.acceptChild(v);
    }

    /** bigquery 方言的 DIFFERENTIAL PRIVACY 语法节点，保存选项集合。 */
    public static class DifferentialPrivacy
            extends SQLObjectImpl implements BigQueryObject {
        private final List<SQLAssignItem> options = new ArrayList<>();

        /** 比较节点时使用选项集合。 */
        @Override
        public boolean equals(Object object) {
            if (this == object) {
                return true;
            }
            if (object == null || getClass() != object.getClass()) {
                return false;
            }

            DifferentialPrivacy that = (DifferentialPrivacy) object;
            return options.equals(that.options);
        }

        /** 返回对象持有的 options 集合，调用方取得的是同一个容器引用。 */
        public List<SQLAssignItem> getOptions() {
            return options;
        }

        /** 由 Objects.hash 完成返回值计算。 */
        @Override
        public int hashCode() {
            return Objects.hash(options);
        }

        /** 将通用访问器分派到 BigQueryVisitor 的重载，具体方言节点从该入口继续遍历。 */
        @Override
        public void accept0(SQLASTVisitor v) {
            if (v instanceof BigQueryVisitor) {
                accept0((BigQueryVisitor) v);
            }
        }

        /** 将当前 DifferentialPrivacy 交给 BigQueryVisitor。访问器要求继续时，依次访问选项集合，最后回调 endVisit。 */
        @Override
        public void accept0(BigQueryVisitor visitor) {
            if (visitor.visit(this)) {
                acceptChild(visitor, options);
            }
            visitor.endVisit(this);
        }

        /** 构造 DifferentialPrivacy 的副本，选项使用各自的 clone 复制。 */
        @Override
        public DifferentialPrivacy clone() {
            DifferentialPrivacy x = new DifferentialPrivacy();
            for (SQLAssignItem option : options) {
                SQLAssignItem cloned = option.clone();
                x.options.add(cloned);
            }
            return x;
        }
    }

    /** 构造 BigQuerySelectQueryBlock 的副本，differentialPrivacy 使用各自的 clone 复制。 */
    public BigQuerySelectQueryBlock clone() {
        BigQuerySelectQueryBlock x = new BigQuerySelectQueryBlock();
        cloneTo(x);
        x.asStruct = this.asStruct;
        if (differentialPrivacy != null) {
            x.differentialPrivacy = this.differentialPrivacy.clone();
        }
        return x;
    }
}
