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

import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.SQLObject;
import com.alibaba.druid.sql.ast.statement.SQLCreateIndexStatement;
import com.alibaba.druid.sql.dialect.oracle.ast.OraclePartitionSingle;
import com.alibaba.druid.sql.dialect.oracle.ast.OracleSQLObject;
import com.alibaba.druid.sql.dialect.oracle.ast.OracleSegmentAttributesImpl;
import com.alibaba.druid.sql.dialect.oracle.visitor.OracleASTVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** oracle 方言的 USING INDEX 语法节点，保存索引、enable、computeStatistics 等。 */
public class OracleUsingIndexClause extends OracleSegmentAttributesImpl implements OracleSQLObject {
    private SQLObject index;
    private Boolean enable;

    private boolean computeStatistics;
    private boolean reverse;

    private List<OraclePartitionSingle> localPartitionIndex = new ArrayList<>();

    public OracleUsingIndexClause() {
    }

    /** 将通用访问器分派到 OracleASTVisitor 的重载，具体方言节点从该入口继续遍历。 */
    protected void accept0(SQLASTVisitor visitor) {
        accept0((OracleASTVisitor) visitor);
    }

    /** 将当前 OracleUsingIndexClause 交给 OracleASTVisitor。访问器要求继续时，依次访问索引、tablespace、存储设置，最后回调 endVisit。 */
    @Override
    public void accept0(OracleASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, index);
            acceptChild(visitor, tablespace);
            acceptChild(visitor, storage);
        }
        visitor.endVisit(this);
    }

    /** 读取 OracleUsingIndexClause 上保存的 enable 标志。 */
    public Boolean getEnable() {
        return enable;
    }

    /** 将 enable 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setEnable(Boolean enable) {
        this.enable = enable;
    }

    /** 读取 OracleUsingIndexClause 上保存的 computeStatistics 标志。 */
    public boolean isComputeStatistics() {
        return computeStatistics;
    }

    /** 将 computeStatistics 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setComputeStatistics(boolean computeStatistics) {
        this.computeStatistics = computeStatistics;
    }

    /** 取得索引对应的 SQLObject 子结构。 */
    public SQLObject getIndex() {
        return index;
    }

    /** 设置索引，并把传入子节点的父引用指向当前 OracleUsingIndexClause，使其能回溯所属语法结构。 */
    public void setIndex(SQLName x) {
        if (x != null) {
            x.setParent(this);
        }
        this.index = x;
    }

    /** 设置索引，并把传入子节点的父引用指向当前 OracleUsingIndexClause，使其能回溯所属语法结构。 */
    public void setIndex(SQLCreateIndexStatement x) {
        if (x != null) {
            x.setParent(this);
        }
        this.index = x;
    }

    /** 读取 OracleUsingIndexClause 上保存的 reverse 标志。 */
    public boolean isReverse() {
        return reverse;
    }

    /** 将 reverse 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setReverse(boolean reverse) {
        this.reverse = reverse;
    }

    /** 返回对象持有的 localPartitionIndex 集合，调用方取得的是同一个容器引用。 */
    public List<OraclePartitionSingle> getLocalPartitionIndex() {
        return localPartitionIndex;
    }

    /** 将当前节点内容复制到目标对象，索引、p 使用各自的 clone 复制。 */
    public void cloneTo(OracleUsingIndexClause x) {
        super.cloneTo(x);
        if (index != null) {
            SQLObject idx = index.clone();
            idx.setParent(x);
            x.index = idx;
        }
        x.enable = enable;
        x.computeStatistics = computeStatistics;
        x.reverse = reverse;

        for (OraclePartitionSingle p : localPartitionIndex) {
            OraclePartitionSingle p2 = p.clone();
            p2.setParent(x);
            x.localPartitionIndex.add(p2);
        }
    }

    /** 新建 OracleUsingIndexClause，交给 cloneTo 复制节点内容后返回。 */
    public OracleUsingIndexClause clone() {
        OracleUsingIndexClause x = new OracleUsingIndexClause();
        cloneTo(x);
        return x;
    }
}
