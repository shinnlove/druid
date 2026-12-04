/*
 * Copyright 1999-2017 Alibaba Group Holding Ltd.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.alibaba.druid.sql.dialect.oracle.ast.stmt;

import com.alibaba.druid.sql.SQLUtils;
import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.statement.SQLExprTableSource;
import com.alibaba.druid.sql.dialect.oracle.ast.clause.PartitionExtensionClause;
import com.alibaba.druid.sql.dialect.oracle.ast.clause.SampleClause;
import com.alibaba.druid.sql.dialect.oracle.visitor.OracleASTVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** oracle 方言的 SELECT TABLE REFERENCE 语法节点，保存 only、分区定义、sampleClause。 */
public class OracleSelectTableReference extends SQLExprTableSource implements OracleSelectTableSource {
    private boolean only;

    protected PartitionExtensionClause partition;
    protected SampleClause sampleClause;

    public OracleSelectTableReference() {
    }

    public OracleSelectTableReference(SQLExpr expr) {
        this.setExpr(expr);
    }

    /** 读取分区定义，结果来自当前对象的 partition 字段。 */
    public PartitionExtensionClause getPartition() {
        return partition;
    }

    /** 设置分区定义，并把传入子节点的父引用指向当前 OracleSelectTableReference，使其能回溯所属语法结构。 */
    public void setPartition(PartitionExtensionClause partition) {
        if (partition != null) {
            partition.setParent(this);
        }
        this.partition = partition;
    }

    /** 读取 OracleSelectTableReference 上保存的 only 标志。 */
    public boolean isOnly() {
        return this.only;
    }

    /** 将 only 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setOnly(boolean only) {
        this.only = only;
    }

    /** 取得 sampleClause 的 SampleClause 表示，供解析后的节点读取使用。 */
    public SampleClause getSampleClause() {
        return sampleClause;
    }

    /** 设置 sampleClause，并把传入子节点的父引用指向当前 OracleSelectTableReference，使其能回溯所属语法结构。 */
    public void setSampleClause(SampleClause sampleClause) {
        if (sampleClause != null) {
            sampleClause.setParent(this);
        }
        this.sampleClause = sampleClause;
    }

    /** 将通用访问器分派到 OracleASTVisitor 的重载，具体方言节点从该入口继续遍历。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor instanceof OracleASTVisitor) {
            this.accept0((OracleASTVisitor) visitor);
        } else {
            super.accept0(visitor);
        }
    }

    /** 将当前 OracleSelectTableReference 交给 OracleASTVisitor。访问器要求继续时，依次访问表达式、分区定义、sampleClause、pivot 等，最后回调 endVisit。 */
    protected void accept0(OracleASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, this.expr);
            acceptChild(visitor, this.partition);
            acceptChild(visitor, this.sampleClause);
            acceptChild(visitor, this.pivot);
            acceptChild(visitor, this.unpivot);
        }
        visitor.endVisit(this);
    }

    /** 比较节点时使用 only、pivot、unpivot 等。 */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        if (!super.equals(o)) {
            return false;
        }

        OracleSelectTableReference that = (OracleSelectTableReference) o;

        if (only != that.only) {
            return false;
        }
        if (pivot != null ? !pivot.equals(that.pivot) : that.pivot != null) {
            return false;
        }
        if (unpivot != null ? !unpivot.equals(that.unpivot) : that.unpivot != null) {
            return false;
        }
        if (partition != null ? !partition.equals(that.partition) : that.partition != null) {
            return false;
        }
        if (sampleClause != null ? !sampleClause.equals(that.sampleClause) : that.sampleClause != null) {
            return false;
        }
        return flashback != null ? flashback.equals(that.flashback) : that.flashback == null;
    }

    /** 按 pivot、unpivot、分区定义等组合哈希值，供基于哈希的集合使用。 */
    @Override
    public int hashCode() {
        int result = super.hashCode();
        result = 31 * result + (only ? 1 : 0);
        result = 31 * result + (pivot != null ? pivot.hashCode() : 0);
        result = 31 * result + (unpivot != null ? unpivot.hashCode() : 0);
        result = 31 * result + (partition != null ? partition.hashCode() : 0);
        result = 31 * result + (sampleClause != null ? sampleClause.hashCode() : 0);
        result = 31 * result + (flashback != null ? flashback.hashCode() : 0);
        return result;
    }

    /** 由 SQLUtils.toOracleString 完成返回值计算。 */
    public String toString() {
        return SQLUtils.toOracleString(this);
    }

    /** 构造 OracleSelectTableReference 的副本，pivot、unpivot、分区定义等使用各自的 clone 复制。 */
    public OracleSelectTableReference clone() {
        OracleSelectTableReference x = new OracleSelectTableReference();
        cloneTo(x);

        x.only = only;

        if (pivot != null) {
            x.setPivot(pivot.clone());
        }

        if (unpivot != null) {
            x.setUnpivot(unpivot.clone());
        }

        if (partition != null) {
            x.setPartition(partition.clone());
        }

        if (sampleClause != null) {
            x.setSampleClause(sampleClause.clone());
        }

        if (flashback != null) {
            setFlashback(flashback.clone());
        }

        return x;
    }
}
