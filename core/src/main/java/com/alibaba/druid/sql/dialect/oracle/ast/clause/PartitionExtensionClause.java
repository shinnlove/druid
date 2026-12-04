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
package com.alibaba.druid.sql.dialect.oracle.ast.clause;

import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.dialect.oracle.ast.OracleSQLObjectImpl;
import com.alibaba.druid.sql.dialect.oracle.visitor.OracleASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** oracle 方言的 PARTITION EXTENSION 语法节点，保存 subPartition、分区定义、目标节点。 */
public class PartitionExtensionClause extends OracleSQLObjectImpl {
    private boolean subPartition;
    private SQLName partition;
    private final List<SQLName> target = new ArrayList<SQLName>();

    /** 读取 PartitionExtensionClause 上保存的 subPartition 标志。 */
    public boolean isSubPartition() {
        return subPartition;
    }

    /** 将 subPartition 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setSubPartition(boolean subPartition) {
        this.subPartition = subPartition;
    }

    /** 取得分区定义对应的 SQLName 子结构。 */
    public SQLName getPartition() {
        return partition;
    }

    /** 把传入的 SQLName 直接保存为分区定义。 */
    public void setPartition(SQLName partition) {
        this.partition = partition;
    }

    /** 返回对象持有的 target 集合，调用方取得的是同一个容器引用。 */
    public List<SQLName> getFor() {
        return target;
    }

    /** 将当前 PartitionExtensionClause 交给 OracleASTVisitor。访问器要求继续时，依次访问分区定义、目标节点，最后回调 endVisit。 */
    @Override
    public void accept0(OracleASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, partition);
            acceptChild(visitor, target);
        }
        visitor.endVisit(this);
    }

    /** 构造 PartitionExtensionClause 的副本，分区定义使用各自的 clone 复制。 */
    public PartitionExtensionClause clone() {
        PartitionExtensionClause x = new PartitionExtensionClause();

        x.subPartition = subPartition;
        if (partition != null) {
            x.setPartition(partition.clone());
        }

        for (SQLName item : target) {
            SQLName item1 = item.clone();
            item1.setParent(x);
            x.target.add(item1);
        }

        return x;
    }
}
