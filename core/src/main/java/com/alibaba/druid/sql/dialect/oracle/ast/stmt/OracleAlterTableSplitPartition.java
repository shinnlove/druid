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

import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.SQLObject;
import com.alibaba.druid.sql.dialect.oracle.ast.OracleSQLObjectImpl;
import com.alibaba.druid.sql.dialect.oracle.visitor.OracleASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** oracle 方言的 ALTER TABLE SPLIT PARTITION 语法节点，保存名称节点、at、值列表等。 */
public class OracleAlterTableSplitPartition extends OracleAlterTableItem {
    private SQLName name;
    private List<SQLExpr> at = new ArrayList<SQLExpr>();
    private List<SQLExpr> values = new ArrayList<SQLExpr>();
    private List<NestedTablePartitionSpec> into = new ArrayList<NestedTablePartitionSpec>();

    private UpdateIndexesClause updateIndexes;

    /** 将当前 OracleAlterTableSplitPartition 交给 OracleASTVisitor。访问器要求继续时，依次访问名称节点、at、值列表、updateIndexes，最后回调 endVisit。 */
    @Override
    public void accept0(OracleASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, name);
            acceptChild(visitor, at);
            acceptChild(visitor, values);
            acceptChild(visitor, updateIndexes);
        }
        visitor.endVisit(this);
    }

    /** 取得 updateIndexes 的 UpdateIndexesClause 表示，供解析后的节点读取使用。 */
    public UpdateIndexesClause getUpdateIndexes() {
        return updateIndexes;
    }

    /** 用传入的 UpdateIndexesClause 替换当前 UpdateIndexes 属性引用。 */
    public void setUpdateIndexes(UpdateIndexesClause updateIndexes) {
        this.updateIndexes = updateIndexes;
    }

    /** 取得名称节点对应的 SQLName 子结构。 */
    public SQLName getName() {
        return name;
    }

    /** 把传入的 SQLName 直接保存为名称节点。 */
    public void setName(SQLName name) {
        this.name = name;
    }

    /** 返回对象持有的 at 集合，调用方取得的是同一个容器引用。 */
    public List<SQLExpr> getAt() {
        return at;
    }

    /** 将 at 切换为传入的集合引用，元素沿用调用方传入的实例。 */
    public void setAt(List<SQLExpr> at) {
        this.at = at;
    }

    /** 返回对象持有的 into 集合，调用方取得的是同一个容器引用。 */
    public List<NestedTablePartitionSpec> getInto() {
        return into;
    }

    /** 更新 INTO 目标，后续读取使用当前字段 into。 */
    public void setInto(List<NestedTablePartitionSpec> into) {
        this.into = into;
    }

    /** 返回对象持有的 values 集合，调用方取得的是同一个容器引用。 */
    public List<SQLExpr> getValues() {
        return values;
    }

    /** 更新值列表，后续读取使用当前字段 values。 */
    public void setValues(List<SQLExpr> values) {
        this.values = values;
    }

    /** oracle 方言的 NESTED TABLE PARTITION SPEC 语法节点，保存分区定义、segmentAttributeItems。 */
    public static class NestedTablePartitionSpec extends OracleSQLObjectImpl {
        private SQLName partition;

        private List<SQLObject> segmentAttributeItems = new ArrayList<SQLObject>();

        /** 将当前 NestedTablePartitionSpec 交给 OracleASTVisitor。访问器要求继续时，依次访问分区定义、segmentAttributeItems，最后回调 endVisit。 */
        @Override
        public void accept0(OracleASTVisitor visitor) {
            if (visitor.visit(this)) {
                acceptChild(visitor, partition);
                acceptChild(visitor, segmentAttributeItems);
            }
            visitor.endVisit(this);
        }

        /** 取得分区定义对应的 SQLName 子结构。 */
        public SQLName getPartition() {
            return partition;
        }

        /** 把传入的 SQLName 直接保存为分区定义。 */
        public void setPartition(SQLName partition) {
            this.partition = partition;
        }

        /** 返回对象持有的 segmentAttributeItems 集合，调用方取得的是同一个容器引用。 */
        public List<SQLObject> getSegmentAttributeItems() {
            return segmentAttributeItems;
        }

        /** 将 segmentAttributeItems 切换为传入的集合引用，元素沿用调用方传入的实例。 */
        public void setSegmentAttributeItems(List<SQLObject> segmentAttributeItems) {
            this.segmentAttributeItems = segmentAttributeItems;
        }

    }

    /** oracle 方言的 TABLE SPACE ITEM 语法节点，保存 tablespace。 */
    public static class TableSpaceItem extends OracleSQLObjectImpl {
        private SQLName tablespace;

        public TableSpaceItem() {
        }

        /** 初始化 TableSpaceItem，保存 tablespace。 */
        public TableSpaceItem(SQLName tablespace) {
            this.tablespace = tablespace;
        }

        /** 将当前 TableSpaceItem 交给 OracleASTVisitor。访问器要求继续时，依次访问 tablespace，最后回调 endVisit。 */
        @Override
        public void accept0(OracleASTVisitor visitor) {
            if (visitor.visit(this)) {
                acceptChild(visitor, tablespace);
            }
            visitor.endVisit(this);
        }

        /** 取得 tablespace 对应的 SQLName 子结构。 */
        public SQLName getTablespace() {
            return tablespace;
        }

        /** 把传入的 SQLName 直接保存为 tablespace。 */
        public void setTablespace(SQLName tablespace) {
            this.tablespace = tablespace;
        }
    }

    /** oracle 方言的 UPDATE INDEXES 语法节点，保存子项列表。 */
    public static class UpdateIndexesClause extends OracleSQLObjectImpl {
        private List<SQLObject> items = new ArrayList<SQLObject>();

        /** 将当前 UpdateIndexesClause 交给 OracleASTVisitor。访问器要求继续时，依次访问子项列表，最后回调 endVisit。 */
        @Override
        public void accept0(OracleASTVisitor visitor) {
            if (visitor.visit(this)) {
                acceptChild(visitor, items);
            }
            visitor.endVisit(this);
        }

        /** 返回对象持有的 items 集合，调用方取得的是同一个容器引用。 */
        public List<SQLObject> getItems() {
            return items;
        }

        /** 更新子项列表，后续读取使用当前字段 items。 */
        public void setItems(List<SQLObject> items) {
            this.items = items;
        }

    }
}
