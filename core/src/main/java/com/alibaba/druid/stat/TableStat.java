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
package com.alibaba.druid.stat;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.SQLUtils;
import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.expr.SQLPropertyExpr;
import com.alibaba.druid.support.json.JSONUtils;
import com.alibaba.druid.util.FnvHash;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** TableStat 将 selectCount 计数、更新行数、deleteCount 计数、insertCount 计数等保存在同一对象中，供相应的统计、配置或结果读取入口使用。 */
public class TableStat {
    int selectCount;
    int updateCount;
    int deleteCount;
    int insertCount;
    int dropCount;
    int mergeCount;
    int createCount;
    int alterCount;
    int createIndexCount;
    int dropIndexCount;
    int referencedCount;
    int addCount; // odps add table
    int addPartitionCount; // odps add partition
    int analyzeCount; // odps analyze table

    public TableStat() {
    }

    /** 读取 referencedCount 计数，结果来自当前对象的 referencedCount 字段。 */
    public int getReferencedCount() {
        return referencedCount;
    }

    /** 累计 referencedCount 计数，更新 TableStat 上的本次统计。 */
    public void incrementReferencedCount() {
        referencedCount++;
    }

    /** 读取 dropIndexCount 计数，结果来自当前对象的 dropIndexCount 字段。 */
    public int getDropIndexCount() {
        return dropIndexCount;
    }

    /** 累计 dropIndexCount 计数，更新 TableStat 上的本次统计。 */
    public void incrementDropIndexCount() {
        this.dropIndexCount++;
    }

    /** 累计 addCount 计数，更新 TableStat 上的本次统计。 */
    public void incrementAddCount() {
        this.addCount++;
    }

    /** 读取 addCount 计数，结果来自当前对象的 addCount 字段。 */
    public int getAddCount() {
        return addCount;
    }

    /** 累计 addPartitionCount 计数，更新 TableStat 上的本次统计。 */
    public void incrementAddPartitionCount() {
        this.addPartitionCount++;
    }

    /** 读取 addPartitionCount 计数，结果来自当前对象的 addPartitionCount 字段。 */
    public int getAddPartitionCount() {
        return addPartitionCount;
    }

    /** 读取 createIndexCount 计数，结果来自当前对象的 createIndexCount 字段。 */
    public int getCreateIndexCount() {
        return createIndexCount;
    }

    /** 累计 createIndexCount 计数，更新 TableStat 上的本次统计。 */
    public void incrementCreateIndexCount() {
        createIndexCount++;
    }

    /** 读取 alterCount 计数，结果来自当前对象的 alterCount 字段。 */
    public int getAlterCount() {
        return alterCount;
    }

    /** 累计 alterCount 计数，更新 TableStat 上的本次统计。 */
    public void incrementAlterCount() {
        this.alterCount++;
    }

    /** 读取 createCount 计数，结果来自当前对象的 createCount 字段。 */
    public int getCreateCount() {
        return createCount;
    }

    /** 累计 createCount 计数，更新 TableStat 上的本次统计。 */
    public void incrementCreateCount() {
        this.createCount++;
    }

    /** 读取 mergeCount 计数，结果来自当前对象的 mergeCount 字段。 */
    public int getMergeCount() {
        return mergeCount;
    }

    /** 累计 mergeCount 计数，更新 TableStat 上的本次统计。 */
    public void incrementMergeCount() {
        this.mergeCount++;
    }

    /** 读取 dropCount 计数，结果来自当前对象的 dropCount 字段。 */
    public int getDropCount() {
        return dropCount;
    }

    /** 累计 dropCount 计数，更新 TableStat 上的本次统计。 */
    public void incrementDropCount() {
        dropCount++;
    }

    /** 更新 dropCount 计数，后续读取使用当前字段 dropCount。 */
    public void setDropCount(int dropCount) {
        this.dropCount = dropCount;
    }

    /** 读取 selectCount 计数，结果来自当前对象的 selectCount 字段。 */
    public int getSelectCount() {
        return selectCount;
    }

    /** 累计 selectCount 计数，更新 TableStat 上的本次统计。 */
    public void incrementSelectCount() {
        selectCount++;
    }

    /** 更新 selectCount 计数，后续读取使用当前字段 selectCount。 */
    public void setSelectCount(int selectCount) {
        this.selectCount = selectCount;
    }

    /** 读取更新行数，结果来自当前对象的 updateCount 字段。 */
    public int getUpdateCount() {
        return updateCount;
    }

    /** 累计更新行数，更新 TableStat 上的本次统计。 */
    public void incrementUpdateCount() {
        updateCount++;
    }

    /** 更新更新行数，后续读取使用当前字段 updateCount。 */
    public void setUpdateCount(int updateCount) {
        this.updateCount = updateCount;
    }

    /** 读取 deleteCount 计数，结果来自当前对象的 deleteCount 字段。 */
    public int getDeleteCount() {
        return deleteCount;
    }

    /** 累计 deleteCount 计数，更新 TableStat 上的本次统计。 */
    public void incrementDeleteCount() {
        this.deleteCount++;
    }

    /** 更新 deleteCount 计数，后续读取使用当前字段 deleteCount。 */
    public void setDeleteCount(int deleteCount) {
        this.deleteCount = deleteCount;
    }

    /** 累计 insertCount 计数，更新 TableStat 上的本次统计。 */
    public void incrementInsertCount() {
        this.insertCount++;
    }

    /** 读取 insertCount 计数，结果来自当前对象的 insertCount 字段。 */
    public int getInsertCount() {
        return insertCount;
    }

    /** 更新 insertCount 计数，后续读取使用当前字段 insertCount。 */
    public void setInsertCount(int insertCount) {
        this.insertCount = insertCount;
    }

    /** 读取 analyzeCount 计数，结果来自当前对象的 analyzeCount 字段。 */
    public int getAnalyzeCount() {
        return analyzeCount;
    }

    /** 累计 analyzeCount 计数，更新 TableStat 上的本次统计。 */
    public void incrementAnalyzeCount() {
        this.analyzeCount++;
    }

    public String toString() {
        StringBuilder buf = new StringBuilder(4);
        if (mergeCount > 0) {
            buf.append("Merge");
        }
        if (insertCount > 0) {
            buf.append("Insert");
        }
        if (updateCount > 0) {
            buf.append("Update");
        }
        if (selectCount > 0) {
            buf.append("Select");
        }
        if (deleteCount > 0) {
            buf.append("Delete");
        }
        if (dropCount > 0) {
            buf.append("Drop");
        }
        if (createCount > 0) {
            buf.append("Create");
        }
        if (alterCount > 0) {
            buf.append("Alter");
        }
        if (createIndexCount > 0) {
            buf.append("CreateIndex");
        }
        if (dropIndexCount > 0) {
            buf.append("DropIndex");
        }
        if (addCount > 0) {
            buf.append("Add");
        }
        if (addPartitionCount > 0) {
            buf.append("AddPartition");
        }
        if (analyzeCount > 0) {
            buf.append("Analyze");
        }

        return buf.toString();
    }

    public static class Name {
        private final String name;
        private final long hashCode64;

        /** 以 name, FnvHash.hashCode64(name) 委托给同类构造入口，复用其初始化逻辑。 */
        public Name(String name) {
            this(name, FnvHash.hashCode64(name));
        }

        /** 初始化 Name，保存名称节点、hashCode64。 */
        public Name(String name, long hashCode64) {
            this.name = name;
            this.hashCode64 = hashCode64;
        }

        /** 读取名称节点，结果来自当前对象的 name 字段。 */
        public String getName() {
            return this.name;
        }

        public int hashCode() {
            long value = hashCode64();
            return (int) (value ^ (value >>> 32));
        }

        /** 本方法向 hashCode 等本类调用点返回 long。 */
        public long hashCode64() {
            return hashCode64;
        }

        /** 先核对比较对象的类型，再按本对象保存的属性判定相等。 */
        public boolean equals(Object o) {
            if (!(o instanceof Name)) {
                return false;
            }

            Name other = (Name) o;
            return this.hashCode64 == other.hashCode64;
        }

        /** 由 SQLUtils.normalize 完成返回值计算。 */
        public String toString() {
            return SQLUtils.normalize(this.name);
        }
    }

    public static class Relationship {
        private Column left;
        private Column right;
        private String operator;

        /** 初始化 Relationship，保存左操作数、右操作数、运算符。 */
        public Relationship(Column left, Column right, String operator) {
            this.left = left;
            this.right = right;
            this.operator = operator;
        }

        /** 读取左操作数，结果来自当前对象的 left 字段。 */
        public Column getLeft() {
            return left;
        }

        /** 读取右操作数，结果来自当前对象的 right 字段。 */
        public Column getRight() {
            return right;
        }

        /** 读取运算符，结果来自当前对象的 operator 字段。 */
        public String getOperator() {
            return operator;
        }

        /** 按左操作数、运算符、右操作数组合哈希值，供基于哈希的集合使用。 */
        @Override
        public int hashCode() {
            final int prime = 31;
            int result = 1;
            result = prime * result + ((left == null) ? 0 : left.hashCode());
            result = prime * result + ((operator == null) ? 0 : operator.hashCode());
            result = prime * result + ((right == null) ? 0 : right.hashCode());
            return result;
        }

        /** 先核对比较对象的类型，再按本对象保存的属性判定相等。 */
        @Override
        public boolean equals(Object obj) {
            if (this == obj) {
                return true;
            }
            if (obj == null) {
                return false;
            }
            if (getClass() != obj.getClass()) {
                return false;
            }
            Relationship other = (Relationship) obj;
            if (left == null) {
                if (other.left != null) {
                    return false;
                }
            } else if (!left.equals(other.left)) {
                return false;
            }
            if (operator == null) {
                if (other.operator != null) {
                    return false;
                }
            } else if (!operator.equals(other.operator)) {
                return false;
            }
            if (right == null) {
                if (other.right != null) {
                    return false;
                }
            } else if (!right.equals(other.right)) {
                return false;
            }
            return true;
        }

        @Override
        public String toString() {
            return left + " " + operator + " " + right;
        }

    }

    public static class Condition {
        private final Column column;
        private final String operator;
        private final List<Object> values = new ArrayList<Object>();

        /** 初始化 Condition，保存列节点、运算符。 */
        public Condition(Column column, String operator) {
            this.column = column;
            this.operator = operator;
        }

        /** 读取列节点，结果来自当前对象的 column 字段。 */
        public Column getColumn() {
            return column;
        }

        /** 读取运算符，结果来自当前对象的 operator 字段。 */
        public String getOperator() {
            return operator;
        }

        /** 返回对象持有的 values 集合，调用方取得的是同一个容器引用。 */
        public List<Object> getValues() {
            return values;
        }

        /** 通过 this.values.add 更新内部集合，本次使用 value。 */
        public void addValue(Object value) {
            this.values.add(value);
        }

        /** 按列节点、运算符组合哈希值，供基于哈希的集合使用。 */
        @Override
        public int hashCode() {
            final int prime = 31;
            int result = 1;
            result = prime * result + ((column == null) ? 0 : column.hashCode());
            result = prime * result + ((operator == null) ? 0 : operator.hashCode());
            return result;
        }

        /** 先核对比较对象的类型，再按本对象保存的属性判定相等。 */
        @Override
        public boolean equals(Object obj) {
            if (this == obj) {
                return true;
            }
            if (obj == null) {
                return false;
            }
            if (getClass() != obj.getClass()) {
                return false;
            }
            Condition other = (Condition) obj;
            if (column == null) {
                if (other.column != null) {
                    return false;
                }
            } else if (!column.equals(other.column)) {
                return false;
            }
            if (operator == null) {
                if (other.operator != null) {
                    return false;
                }
            } else if (!operator.equals(other.operator)) {
                return false;
            }
            return true;
        }

        public String toString() {
            StringBuilder buf = new StringBuilder();
            buf.append(this.column.toString());
            buf.append(' ');
            buf.append(this.operator);

            if (values.size() == 1) {
                buf.append(' ');
                buf.append(String.valueOf(this.values.get(0)));
            } else if (values.size() > 0) {
                buf.append(" (");
                for (int i = 0; i < values.size(); ++i) {
                    if (i != 0) {
                        buf.append(", ");
                    }
                    Object val = values.get(i);
                    if (val instanceof String) {
                        String jsonStr = JSONUtils.toJSONString(val);
                        buf.append(jsonStr);
                    } else {
                        buf.append(String.valueOf(val));
                    }
                }
                buf.append(")");
            }

            return buf.toString();
        }
    }

    public static class Column {
        private final String table;
        private final String name;
        private final long hashCode64;

        private boolean where;
        private boolean select;
        private boolean groupBy;
        private boolean having;
        private boolean join;
        private boolean primaryKey; // for ddl
        private boolean unique;
        private boolean update;
        private Map<String, Object> attributes = new HashMap<String, Object>();
        private transient String fullName;

        /**
         * @since 1.0.20
         */
        private String dataType;

        /** 以 table, name, null 委托给同类构造入口，复用其初始化逻辑。 */
        public Column(String table, String name) {
            this(table, name, null);
        }

        /** 初始化 Column，保存表节点、名称节点。 */
        public Column(String table, String name, DbType dbType) {
            this.table = table;
            this.name = name;

            int p = table.indexOf('.');
            if (p != -1) {
                if (dbType == null) {
                    if (table.indexOf('`') != -1) {
                        dbType = DbType.mysql;
                    } else if (table.indexOf('[') != -1) {
                        dbType = DbType.sqlserver;
                    } else if (table.indexOf('@') != -1) {
                        dbType = DbType.oracle;
                    }
                }
                SQLExpr owner = SQLUtils.toSQLExpr(table, dbType);
                hashCode64 = new SQLPropertyExpr(owner, name).hashCode64();
            } else {
                hashCode64 = FnvHash.hashCode64(table, name);
            }
        }

        /** 初始化 Column，保存表节点、名称节点、hashCode64。 */
        public Column(String table, String name, long hashCode64) {
            this.table = table;
            this.name = name;
            this.hashCode64 = hashCode64;
        }

        /** 读取表节点，结果来自当前对象的 table 字段。 */
        public String getTable() {
            return table;
        }

        public String getFullName() {
            if (fullName == null) {
                if (table == null) {
                    fullName = name;
                } else {
                    fullName = table + '.' + name;
                }
            }

            return fullName;
        }

        /** 本方法向 hashCode 等本类调用点返回 long。 */
        public long hashCode64() {
            return hashCode64;
        }

        /** 读取 WHERE 筛选条件，结果来自当前对象的 where 字段。 */
        public boolean isWhere() {
            return where;
        }

        /** 更新 WHERE 筛选条件，后续读取使用当前字段 where。 */
        public void setWhere(boolean where) {
            this.where = where;
        }

        /** 读取查询节点，结果来自当前对象的 select 字段。 */
        public boolean isSelect() {
            return select;
        }

        /** 更新查询节点，后续读取使用当前字段 select。 */
        public void setSelec(boolean select) {
            this.select = select;
        }

        /** 读取 GROUP BY 分组子句，结果来自当前对象的 groupBy 字段。 */
        public boolean isGroupBy() {
            return groupBy;
        }

        /** 更新 GROUP BY 分组子句，后续读取使用当前字段 groupBy。 */
        public void setGroupBy(boolean groupBy) {
            this.groupBy = groupBy;
        }

        /** 读取 HAVING 分组条件，结果来自当前对象的 having 字段。 */
        public boolean isHaving() {
            return having;
        }

        /** 读取 Column 上保存的 join 标志。 */
        public boolean isJoin() {
            return join;
        }

        /** 将 join 标志写入当前 Column 实例。 */
        public void setJoin(boolean join) {
            this.join = join;
        }

        /** 更新 HAVING 分组条件，后续读取使用当前字段 having。 */
        public void setHaving(boolean having) {
            this.having = having;
        }

        /** 读取 Column 上保存的 primaryKey 标志。 */
        public boolean isPrimaryKey() {
            return primaryKey;
        }

        /** 将 primaryKey 标志写入当前 Column 实例。 */
        public void setPrimaryKey(boolean primaryKey) {
            this.primaryKey = primaryKey;
        }

        /** 读取唯一性约束，结果来自当前对象的 unique 字段。 */
        public boolean isUnique() {
            return unique;
        }

        /** 更新唯一性约束，后续读取使用当前字段 unique。 */
        public void setUnique(boolean unique) {
            this.unique = unique;
        }

        /** 读取 Column 上保存的 update 标志。 */
        public boolean isUpdate() {
            return update;
        }

        /** 将 update 标志写入当前 Column 实例。 */
        public void setUpdate(boolean update) {
            this.update = update;
        }

        /** 读取名称节点，结果来自当前对象的 name 字段。 */
        public String getName() {
            return name;
        }

        /**
         * 读取 SQL 数据类型，结果来自当前对象的 dataType 字段。
         *
         * @since 1.0.20
         */
        public String getDataType() {
            return dataType;
        }

        /**
         * 更新 SQL 数据类型，后续读取使用当前字段 dataType。
         *
         * @since 1.0.20
         */
        public void setDataType(String dataType) {
            this.dataType = dataType;
        }

        /** 返回对象持有的 attributes 映射，调用方取得的是同一个容器引用。 */
        public Map<String, Object> getAttributes() {
            return attributes;
        }

        /** 更新附加属性，后续读取使用当前字段 attributes。 */
        public void setAttributes(Map<String, Object> attributes) {
            this.attributes = attributes;
        }

        public int hashCode() {
            long hash = hashCode64();
            return (int) (hash ^ (hash >>> 32));
        }

        public String toString() {
            if (table != null) {
                return SQLUtils.normalize(table) + "." + SQLUtils.normalize(name);
            }

            return SQLUtils.normalize(name);
        }

        /** 先核对比较对象的类型，再按本对象保存的属性判定相等。 */
        public boolean equals(Object obj) {
            if (!(obj instanceof Column)) {
                return false;
            }

            Column column = (Column) obj;
            return hashCode64 == column.hashCode64;
        }
    }

    /** 列出 Mode 的取值，包括 Insert、Update、Delete、Select、Merge 等。 */
    public static enum Mode {
        Insert(1), //
        Update(2), //
        Delete(4), //
        Select(8), //
        Merge(16), //
        Truncate(32), //
        Alter(64), //
        Drop(128), //
        DropIndex(256), //
        CreateIndex(512), //
        Replace(1024),
        DESC(2048);

        public final int mark;

        /** 初始化 Mode，保存 mark。 */
        private Mode(int mark) {
            this.mark = mark;
        }
    }
}
