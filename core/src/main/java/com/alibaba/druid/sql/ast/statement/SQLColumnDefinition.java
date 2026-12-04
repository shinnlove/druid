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
package com.alibaba.druid.sql.ast.statement;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.SQLUtils;
import com.alibaba.druid.sql.ast.*;
import com.alibaba.druid.sql.ast.expr.SQLCharExpr;
import com.alibaba.druid.sql.ast.expr.SQLIdentifierExpr;
import com.alibaba.druid.sql.ast.expr.SQLIntegerExpr;
import com.alibaba.druid.sql.ast.expr.SQLPropertyExpr;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/** 通用 SQL 的 COLUMN DEFINITION 语法节点，保存数据库方言、IF NOT EXISTS 标志、名称节点等。 */
public class SQLColumnDefinition extends SQLObjectImpl implements SQLTableElement, SQLObjectWithDataType, SQLReplaceable, SQLDbTypedObject {
    protected DbType dbType;

    protected boolean ifNotExists;
    protected SQLName name;
    protected SQLDataType dataType;
    protected SQLExpr defaultExpr;
    protected final List<SQLColumnConstraint> constraints = new ArrayList<SQLColumnConstraint>(0);
    protected boolean disableNovalidate;
    protected SQLExpr comment;

    protected Boolean enable;
    protected Boolean validate;
    protected Boolean rely;

    // for mysql
    protected boolean autoIncrement;
    protected SQLExpr onUpdate;
    protected SQLExpr format;
    protected SQLExpr storage;
    protected SQLExpr charsetExpr;
    protected SQLExpr collateExpr;
    protected SQLExpr asExpr;
    protected boolean stored;
    protected boolean virtual;
    protected boolean visible;
    protected AutoIncrementType sequenceType;
    protected boolean preSort; // for ads
    protected int preSortOrder; // for ads
    protected Identity identity;

    // for ads
    protected SQLExpr generatedAlwaysAs;
    protected SQLExpr delimiter; // for ads
    protected SQLExpr delimiterTokenizer; // for ads3.0 multivalue
    protected SQLExpr nlpTokenizer; // for ads3.0 multivalue
    protected SQLExpr valueType; // for ads3.0 multivalue
    protected boolean disableIndex; //for ads
    protected SQLExpr jsonIndexAttrsExpr;    // for ads
    protected SQLAnnIndex annIndex;
    private SQLExpr unitCount;
    private SQLExpr unitIndex;
    private SQLExpr step;
    private SQLExpr encode;
    private SQLExpr compression;
    protected SQLCharExpr aggType; // for starrocks
    protected SQLCharExpr bitmap; // for starrocks
    protected SQLCharExpr indexComment; // for starrocks

    // for aliyun data lake anlytics
    private List<SQLAssignItem> mappedBy;
    private List<SQLAssignItem> colProperties;

    protected SQLIntegerExpr blockSize; // for impala for kudu

    private boolean generateByDefault;

    /** 取得 indexComment 对应的 SQLCharExpr 子结构。 */
    public SQLCharExpr getIndexComment() {
        return indexComment;
    }

    /** 把传入的 SQLCharExpr 直接保存为 indexComment。 */
    public void setIndexComment(SQLCharExpr indexComment) {
        this.indexComment = indexComment;
    }

    /** 取得 bitmap 对应的 SQLCharExpr 子结构。 */
    public SQLCharExpr getBitmap() {
        return bitmap;
    }

    /** 把传入的 SQLCharExpr 直接保存为 bitmap。 */
    public void setBitmap(SQLCharExpr bitmap) {
        this.bitmap = bitmap;
    }

    /** 取得 aggType 对应的 SQLCharExpr 子结构。 */
    public SQLCharExpr getAggType() {
        return aggType;
    }

    /** 把传入的 SQLCharExpr 直接保存为 aggType。 */
    public void setAggType(SQLCharExpr aggType) {
        this.aggType = aggType;
    }

    public SQLColumnDefinition() {
    }

    public SQLColumnDefinition(SQLName name) {
        this.setName(name);
    }

    public SQLColumnDefinition(String name, SQLDataType dataType) {
        setName(name);
        setDataType(dataType);
    }

    /** 取得 identity 的 Identity 表示，供解析后的节点读取使用。 */
    public Identity getIdentity() {
        return identity;
    }

    // for sqlserver
    /** 设置 identity，并把传入子节点的父引用指向当前 SQLColumnDefinition，使其能回溯所属语法结构。 */
    public void setIdentity(Identity identity) {
        if (identity != null) {
            identity.setParent(this);
        }
        this.identity = identity;
    }

    /** 读取 SQLColumnDefinition 上保存的 enable 标志。 */
    public Boolean getEnable() {
        return enable;
    }

    /** 将 enable 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setEnable(Boolean enable) {
        this.enable = enable;
    }

    /** 读取 SQLColumnDefinition 上保存的 validate 标志。 */
    public Boolean getValidate() {
        return validate;
    }

    /** 将 validate 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setValidate(Boolean validate) {
        this.validate = validate;
    }

    /** 读取 SQLColumnDefinition 上保存的 rely 标志。 */
    public Boolean getRely() {
        return rely;
    }

    /** 将 rely 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setRely(Boolean rely) {
        this.rely = rely;
    }

    /** 读取 IF NOT EXISTS 标志，结果来自当前对象的 ifNotExists 字段。 */
    public boolean isIfNotExists() {
        return ifNotExists;
    }

    /** 更新 IF NOT EXISTS 标志，后续读取使用当前字段 ifNotExists。 */
    public void setIfNotExists(boolean ifNotExists) {
        this.ifNotExists = ifNotExists;
    }

    /** 取得名称节点对应的 SQLName 子结构。 */
    public SQLName getName() {
        return name;
    }

    public String getColumnName() {
        if (name == null) {
            return null;
        }

        return name.getSimpleName();
    }

    /** 本方法向 isPrimaryKey、isOnlyPrimaryKey 等本类调用点返回 long。 */
    public long nameHashCode64() {
        if (name == null) {
            return 0;
        }

        return name.hashCode64();
    }

    public String getNameAsString() {
        if (name == null) {
            return null;
        }

        return name.toString();
    }

    /** 把传入的 SQLName 直接保存为名称节点。 */
    public void setName(SQLName name) {
        this.name = name;
    }

    /** 复用同名重载，实际传入 new SQLIdentifierExpr(name)。 */
    public void setName(String name) {
        this.setName(new SQLIdentifierExpr(name));
    }

    /** 取得 SQL 数据类型对应的 SQLDataType 子结构。 */
    public SQLDataType getDataType() {
        return dataType;
    }

    public int jdbcType() {
        if (dataType == null) {
            return Types.OTHER;
        }

        return dataType.jdbcType();
    }

    /** 设置 SQL 数据类型，并把传入子节点的父引用指向当前 SQLColumnDefinition，使其能回溯所属语法结构。 */
    public void setDataType(SQLDataType dataType) {
        if (dataType != null) {
            dataType.setParent(this);
        }
        this.dataType = dataType;
    }

    /** 取得默认表达式对应的 SQLExpr 子结构。 */
    public SQLExpr getDefaultExpr() {
        return defaultExpr;
    }

    /** 设置默认表达式，并把传入子节点的父引用指向当前 SQLColumnDefinition，使其能回溯所属语法结构。 */
    public void setDefaultExpr(SQLExpr defaultExpr) {
        if (defaultExpr != null) {
            defaultExpr.setParent(this);
        }
        this.defaultExpr = defaultExpr;
    }

    /** 返回对象持有的 constraints 集合，调用方取得的是同一个容器引用。 */
    public List<SQLColumnConstraint> getConstraints() {
        return constraints;
    }

    /** 按 SQLColumnPrimaryKey、SQLCreateTableStatement 等对象类型分派，相关处理可继续读 nameHashCode64。 */
    public boolean isPrimaryKey() {
        for (SQLColumnConstraint constraint : constraints) {
            if (constraint instanceof SQLColumnPrimaryKey) {
                return true;
            }
        }

        if (parent instanceof SQLCreateTableStatement) {
            return ((SQLCreateTableStatement) parent)
                    .isPrimaryColumn(
                            nameHashCode64());
        }

        return false;
    }

    /** 按 SQLColumnPrimaryKey、SQLCreateTableStatement 等对象类型分派，相关处理可继续读 nameHashCode64。 */
    public boolean isOnlyPrimaryKey() {
        for (SQLColumnConstraint constraint : constraints) {
            if (constraint instanceof SQLColumnPrimaryKey) {
                return true;
            }
        }

        if (parent instanceof SQLCreateTableStatement) {
            return ((SQLCreateTableStatement) parent)
                    .isPrimaryColumn(
                            nameHashCode64());
        }

        return false;
    }

    /** 按 SQLCreateTableStatement 等对象类型分派，相关处理可继续读 nameHashCode64。 */
    public boolean isPartitionBy() {
        if (!(parent instanceof SQLCreateTableStatement)) {
            return false;
        }

        SQLCreateTableStatement stmt = (SQLCreateTableStatement) parent;
        final SQLPartitionBy partitioning = stmt.getPartitioning();
        if (partitioning == null) {
            return false;
        }

        if (name == null) {
            return false;
        }

        return partitioning.isPartitionByColumn(
                nameHashCode64());
    }

    /** 追加约束，并把传入子节点的父引用指向当前 SQLColumnDefinition，使其能回溯所属语法结构。 */
    public void addConstraint(SQLColumnConstraint constraint) {
        if (constraint != null) {
            constraint.setParent(this);
        }
        this.constraints.add(constraint);
    }

    /** 读取 SQLColumnDefinition 上保存的 disableNovalidate 标志。 */
    public boolean isDisableNovalidate() {
        return disableNovalidate;
    }

    /** 将 disableNovalidate 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setDisableNovalidate(boolean disableNovalidate) {
        this.disableNovalidate = disableNovalidate;
    }

    /** 将当前 SQLColumnDefinition 交给 SQLASTVisitor。访问器要求继续时，依次访问名称节点、SQL 数据类型、默认表达式、constraints，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            this.acceptChild(visitor, name);
            this.acceptChild(visitor, dataType);
            this.acceptChild(visitor, defaultExpr);
            this.acceptChild(visitor, constraints);
        }
        visitor.endVisit(this);
    }

    /** 取得注释对应的 SQLExpr 子结构。 */
    public SQLExpr getComment() {
        return comment;
    }

    /** 本类 replace 会调用此方法，处理其中的 setComment 步骤。 */
    public void setComment(String comment) {
        SQLCharExpr expr;
        if (comment == null) {
            expr = null;
        } else {
            expr = new SQLCharExpr(comment);
        }
        this.setComment(expr);
    }

    /** 设置注释，并把传入子节点的父引用指向当前 SQLColumnDefinition，使其能回溯所属语法结构。 */
    public void setComment(SQLExpr comment) {
        if (comment != null) {
            comment.setParent(this);
        }
        this.comment = comment;
    }

    /** 读取 SQLColumnDefinition 上保存的 virtual 标志。 */
    public boolean isVirtual() {
        return virtual;
    }

    /** 将 virtual 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setVirtual(boolean virtual) {
        this.virtual = virtual;
    }

    /** 读取 SQLColumnDefinition 上保存的 stored 标志。 */
    public boolean isStored() {
        return stored;
    }

    /** 将 stored 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setStored(boolean stored) {
        this.stored = stored;
    }

    /** 取得 charsetExpr 对应的 SQLExpr 子结构。 */
    public SQLExpr getCharsetExpr() {
        return charsetExpr;
    }

    /** 设置 charsetExpr，并把传入子节点的父引用指向当前 SQLColumnDefinition，使其能回溯所属语法结构。 */
    public void setCharsetExpr(SQLExpr charsetExpr) {
        if (charsetExpr != null) {
            charsetExpr.setParent(this);
        }
        this.charsetExpr = charsetExpr;
    }

    /** 取得排序规则表达式对应的 SQLExpr 子结构。 */
    public SQLExpr getCollateExpr() {
        return collateExpr;
    }

    /** 设置排序规则表达式，并把传入子节点的父引用指向当前 SQLColumnDefinition，使其能回溯所属语法结构。 */
    public void setCollateExpr(SQLExpr x) {
        if (charsetExpr != null) {
            charsetExpr.setParent(this);
        }
        this.collateExpr = x;
    }

    /** 取得 asExpr 对应的 SQLExpr 子结构。 */
    public SQLExpr getAsExpr() {
        return asExpr;
    }

    /** 设置 asExpr，并把传入子节点的父引用指向当前 SQLColumnDefinition，使其能回溯所属语法结构。 */
    public void setAsExpr(SQLExpr asExpr) {
        if (charsetExpr != null) {
            charsetExpr.setParent(this);
        }
        this.asExpr = asExpr;
    }

    /** 读取 SQLColumnDefinition 上保存的 autoIncrement 标志。 */
    public boolean isAutoIncrement() {
        return autoIncrement;
    }

    /** 将 autoIncrement 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setAutoIncrement(boolean autoIncrement) {
        this.autoIncrement = autoIncrement;
    }

    /** 取得 onUpdate 对应的 SQLExpr 子结构。 */
    public SQLExpr getOnUpdate() {
        return onUpdate;
    }

    /** 把传入的 SQLExpr 直接保存为 onUpdate。 */
    public void setOnUpdate(SQLExpr onUpdate) {
        this.onUpdate = onUpdate;
    }

    /** 取得 format 对应的 SQLExpr 子结构。 */
    public SQLExpr getFormat() {
        return format;
    }

    /** 把传入的 SQLExpr 直接保存为 format。 */
    public void setFormat(SQLExpr format) {
        this.format = format;
    }

    /** 取得存储设置对应的 SQLExpr 子结构。 */
    public SQLExpr getStorage() {
        return storage;
    }

    /** 把传入的 SQLExpr 直接保存为存储设置。 */
    public void setStorage(SQLExpr storage) {
        this.storage = storage;
    }

    /** 按原子节点引用定位可替换项，可更新默认表达式、名称节点、注释。 */
    @Override
    public boolean replace(SQLExpr expr, SQLExpr target) {
        if (defaultExpr == expr) {
            setDefaultExpr(target);
            return true;
        }

        if (name == expr) {
            setName((SQLName) target);
            return true;
        }

        if (comment == expr) {
            setComment(target);
            return true;
        }

        return false;
    }

    /** 设置 unitCount 计数，并把传入子节点的父引用指向当前 SQLColumnDefinition，使其能回溯所属语法结构。 */
    public void setUnitCount(SQLExpr unitCount) {
        if (unitCount != null) {
            unitCount.setParent(this);
        }
        this.unitCount = unitCount;
    }

    /** 读取 SQLColumnDefinition 上保存的 generateByDefault 标志。 */
    public boolean isGenerateByDefault() {
        return generateByDefault;
    }

    /** 将 generateByDefault 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setGenerateByDefault(boolean generateByDefault) {
        this.generateByDefault = generateByDefault;
    }

    /** 通用 SQL 的 IDENTITY 语法节点，保存 seed、increment、notForReplication 等。 */
    public static class Identity extends SQLObjectImpl implements SQLExpr{
        private Integer seed;
        private Integer increment;

        private boolean notForReplication;
        private boolean cycle;

        private Integer minValue;
        private Integer maxValue;

        public Identity() {
        }

        public Integer getSeed() {
            return seed;
        }

        /** 将 seed 数值保存在当前语法节点上，供访问该节点时读取。 */
        public void setSeed(Integer seed) {
            this.seed = seed;
        }

        public Integer getIncrement() {
            return increment;
        }

        /** 将 increment 数值保存在当前语法节点上，供访问该节点时读取。 */
        public void setIncrement(Integer increment) {
            this.increment = increment;
        }

        /** 读取 Identity 上保存的 cycle 标志。 */
        public boolean isCycle() {
            return cycle;
        }

        /** 将 cycle 标志保存在当前语法节点上，供访问该节点时读取。 */
        public void setCycle(boolean cycle) {
            this.cycle = cycle;
        }

        /** 读取 Identity 保存的 minValue 数值。 */
        public Integer getMinValue() {
            return minValue;
        }

        /** 将 minValue 数值保存在当前语法节点上，供访问该节点时读取。 */
        public void setMinValue(Integer minValue) {
            this.minValue = minValue;
        }

        /** 读取 Identity 保存的 maxValue 数值。 */
        public Integer getMaxValue() {
            return maxValue;
        }

        /** 将 maxValue 数值保存在当前语法节点上，供访问该节点时读取。 */
        public void setMaxValue(Integer maxValue) {
            this.maxValue = maxValue;
        }

        /** 读取 Identity 上保存的 notForReplication 标志。 */
        public boolean isNotForReplication() {
            return notForReplication;
        }

        /** 将 notForReplication 标志保存在当前语法节点上，供访问该节点时读取。 */
        public void setNotForReplication(boolean notForReplication) {
            this.notForReplication = notForReplication;
        }

        /** 将当前 Identity 交给 SQLASTVisitor，最后回调 endVisit。 */
        @Override
        public void accept0(SQLASTVisitor visitor) {
            visitor.visit(this);
            visitor.endVisit(this);
        }

        /** 构造 Identity 的副本，将当前实现选择保留的内容带入返回节点。 */
        public Identity clone() {
            Identity x = new Identity();
            x.seed = seed;
            x.increment = increment;
            x.cycle = cycle;
            x.minValue = minValue;
            x.maxValue = maxValue;
            x.notForReplication = notForReplication;
            return x;
        }

        /** 按当前节点支持的结构返回子项，以便遍历者逐项处理。 */
        @Override
        public List<SQLObject> getChildren() {
            return null;
        }
    }

    /** 根据运行时类型分别处理 SQLIdentifierExpr、SQLPropertyExpr，对应分支可在此方法中定位。 */
    public String computeAlias() {
        String alias = null;

        if (name instanceof SQLIdentifierExpr) {
            alias = ((SQLIdentifierExpr) name).getName();
        } else if (name instanceof SQLPropertyExpr) {
            alias = ((SQLPropertyExpr) name).getName();
        }

        return SQLUtils.normalize(alias);
    }

    /** 构造 SQLColumnDefinition 的副本，名称节点、SQL 数据类型、默认表达式等使用各自的 clone 复制。 */
    public SQLColumnDefinition clone() {
        SQLColumnDefinition x = new SQLColumnDefinition();
        x.setDbType(dbType);

        if (name != null) {
            x.setName(name.clone());
        }

        if (dataType != null) {
            x.setDataType(dataType.clone());
        }

        if (defaultExpr != null) {
            x.setDefaultExpr(defaultExpr.clone());
        }

        for (SQLColumnConstraint item : constraints) {
            SQLColumnConstraint itemCloned = item.clone();
            itemCloned.setParent(x);
            x.constraints.add(itemCloned);
        }

        if (comment != null) {
            x.setComment(comment.clone());
        }

        x.enable = enable;
        x.validate = validate;
        x.rely = rely;

        x.autoIncrement = autoIncrement;

        if (onUpdate != null) {
            x.setOnUpdate(onUpdate.clone());
        }

        if (format != null) {
            x.setFormat(format.clone());
        }

        if (storage != null) {
            x.setStorage(storage.clone());
        }

        if (charsetExpr != null) {
            x.setCharsetExpr(charsetExpr.clone());
        }

        if (collateExpr != null) {
            x.setCollateExpr(collateExpr.clone());
        }

        if (asExpr != null) {
            x.setAsExpr(asExpr.clone());
        }

        x.stored = stored;
        x.virtual = virtual;
        x.ifNotExists = ifNotExists;

        if (identity != null) {
            x.setIdentity(identity.clone());
        }

        if (delimiter != null) {
            x.setDelimiter(delimiter.clone());
        }

        if (valueType != null) {
            x.setValueType(valueType.clone());
        }

        if (nlpTokenizer != null) {
            x.setNplTokenizer(nlpTokenizer.clone());
        }

        x.preSort = preSort;
        x.preSortOrder = preSortOrder;

        if (jsonIndexAttrsExpr != null) {
            x.setJsonIndexAttrsExpr(jsonIndexAttrsExpr.clone());
        }

        if (annIndex != null) {
            x.setAnnIndex(annIndex.clone());
        }

        if (mappedBy != null) {
            for (SQLAssignItem item : mappedBy) {
                SQLAssignItem item2 = item.clone();
                item2.setParent(this);
                if (x.mappedBy == null) {
                    x.mappedBy = new ArrayList<SQLAssignItem>();
                }
                x.mappedBy.add(item2);
            }
        }

        if (colProperties != null) {
            for (SQLAssignItem item : colProperties) {
                SQLAssignItem item2 = item.clone();
                item2.setParent(this);
                if (x.colProperties == null) {
                    x.colProperties = new ArrayList<SQLAssignItem>();
                }
                x.colProperties.add(item2);
            }
        }

        return x;
    }

    /** 读取数据库方言，结果来自当前对象的 dbType 字段。 */
    public DbType getDbType() {
        return dbType;
    }

    /** 更新数据库方言，后续读取使用当前字段 dbType。 */
    public void setDbType(DbType dbType) {
        this.dbType = dbType;
    }

    /** 按 SQLIdentifierExpr 等对象类型分派，相关处理可继续读 setName。 */
    public void simplify() {
        enable = null;
        validate = null;
        rely = null;

        if (this.name instanceof SQLIdentifierExpr) {
            SQLIdentifierExpr identExpr = (SQLIdentifierExpr) this.name;
            String columnName = identExpr.getName();
            String normalized = SQLUtils.normalize(columnName, dbType);
            if (normalized != columnName) {
                this.setName(normalized);
            }
        }
    }

    @Deprecated
    public boolean containsNotNullConstaint() {
        return containsNotNullConstraint();
    }
    /** 根据运行时类型分别处理 SQLNotNullConstraint，对应分支可在此方法中定位。 */
    public boolean containsNotNullConstraint() {
        for (SQLColumnConstraint constraint : this.constraints) {
            if (constraint instanceof SQLNotNullConstraint) {
                return true;
            }
        }

        return false;
    }

    /** 取得 generatedAlwaysAs 对应的 SQLExpr 子结构。 */
    public SQLExpr getGeneratedAlwaysAs() {
        return generatedAlwaysAs;
    }

    /** 设置 generatedAlwaysAs，并把传入子节点的父引用指向当前 SQLColumnDefinition，使其能回溯所属语法结构。 */
    public void setGeneratedAlwaysAs(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.generatedAlwaysAs = x;
    }

    /** 读取 SQLColumnDefinition 上保存的 visible 标志。 */
    public boolean isVisible() {
        return visible;
    }

    /** 将 visible 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setVisible(boolean visible) {
        this.visible = visible;
    }

    /** 取得 delimiter 对应的 SQLExpr 子结构。 */
    public SQLExpr getDelimiter() {
        return delimiter;
    }

    /** 读取 SQLColumnDefinition 上保存的 disableIndex 标志。 */
    public boolean isDisableIndex() {
        return disableIndex;
    }

    /** 将 disableIndex 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setDisableIndex(boolean disableIndex) {
        this.disableIndex = disableIndex;
    }

    /** 设置 delimiter，并把传入子节点的父引用指向当前 SQLColumnDefinition，使其能回溯所属语法结构。 */
    public void setDelimiter(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.delimiter = x;
    }

    /** 取得 delimiterTokenizer 对应的 SQLExpr 子结构。 */
    public SQLExpr getDelimiterTokenizer() {
        return delimiterTokenizer;
    }

    /** 把传入的 SQLExpr 直接保存为 delimiterTokenizer。 */
    public void setDelimiterTokenizer(SQLExpr delimiterTokenizer) {
        this.delimiterTokenizer = delimiterTokenizer;
    }

    /** 取得 nlpTokenizer 对应的 SQLExpr 子结构。 */
    public SQLExpr getNlpTokenizer() {
        return nlpTokenizer;
    }

    /** 把传入的 SQLExpr 直接保存为 nlpTokenizer。 */
    public void setNlpTokenizer(SQLExpr nlpTokenizer) {
        this.nlpTokenizer = nlpTokenizer;
    }

    /** 取得 valueType 对应的 SQLExpr 子结构。 */
    public SQLExpr getValueType() {
        return valueType;
    }

    /** 设置 valueType，并把传入子节点的父引用指向当前 SQLColumnDefinition，使其能回溯所属语法结构。 */
    public void setValueType(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.valueType = x;
    }

    /** 读取 SQLColumnDefinition 上保存的 preSort 标志。 */
    public boolean isPreSort() {
        return preSort;
    }

    /** 将 preSort 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setPreSort(boolean preSort) {
        this.preSort = preSort;
    }

    public int getPreSortOrder() {
        return preSortOrder;
    }

    /** 将 preSortOrder 数值保存在当前语法节点上，供访问该节点时读取。 */
    public void setPreSortOrder(int preSortOrder) {
        this.preSortOrder = preSortOrder;
    }

    /** 取得 jsonIndexAttrsExpr 对应的 SQLExpr 子结构。 */
    public SQLExpr getJsonIndexAttrsExpr() {
        return jsonIndexAttrsExpr;
    }

    /** 把传入的 SQLExpr 直接保存为 jsonIndexAttrsExpr。 */
    public void setJsonIndexAttrsExpr(SQLExpr jsonIndexAttrsExpr) {
        this.jsonIndexAttrsExpr = jsonIndexAttrsExpr;
    }

    /** 取得 annIndex 对应的 SQLAnnIndex 子结构。 */
    public SQLAnnIndex getAnnIndex() {
        return annIndex;
    }

    /** 设置 annIndex，并把传入子节点的父引用指向当前 SQLColumnDefinition，使其能回溯所属语法结构。 */
    public void setAnnIndex(SQLAnnIndex x) {
        if (x != null) {
            x.setParent(this);
        }
        this.annIndex = x;
    }

    /** 取得 sequenceType 的 AutoIncrementType 表示，供解析后的节点读取使用。 */
    public AutoIncrementType getSequenceType() {
        return sequenceType;
    }

    /** 用传入的 AutoIncrementType 替换当前 SequenceType 属性引用。 */
    public void setSequenceType(AutoIncrementType sequenceType) {
        this.sequenceType = sequenceType;
    }

    /** 由 SQLUtils.toSQLString 完成返回值计算。 */
    public String toString() {
        return SQLUtils.toSQLString(this, dbType);
    }

    /** 取得 unitCount 计数对应的 SQLExpr 子结构。 */
    public SQLExpr getUnitCount() {
        return unitCount;
    }

    /** 取得 unitIndex 对应的 SQLExpr 子结构。 */
    public SQLExpr getUnitIndex() {
        return unitIndex;
    }

    /** 设置 unitIndex，并把传入子节点的父引用指向当前 SQLColumnDefinition，使其能回溯所属语法结构。 */
    public void setUnitIndex(SQLExpr unitIndex) {
        if (unitIndex != null) {
            unitIndex.setParent(this);
        }
        this.unitIndex = unitIndex;
    }

    /** 取得 nlpTokenizer 对应的 SQLExpr 子结构。 */
    public SQLExpr getNplTokenizer() {
        return nlpTokenizer;
    }

    /** 设置 nplTokenizer，并把传入子节点的父引用指向当前 SQLColumnDefinition，使其能回溯所属语法结构。 */
    public void setNplTokenizer(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.nlpTokenizer = x;
    }

    /** 取得 step 对应的 SQLExpr 子结构。 */
    public SQLExpr getStep() {
        return step;
    }

    /** 设置 step，并把传入子节点的父引用指向当前 SQLColumnDefinition，使其能回溯所属语法结构。 */
    public void setStep(SQLExpr step) {
        if (step != null) {
            step.setParent(this);
        }
        this.step = step;
    }

    public List<SQLAssignItem> getMappedBy() {
        if (mappedBy == null) {
            mappedBy = new ArrayList<SQLAssignItem>();
        }
        return mappedBy;
    }

    /** 返回对象持有的 mappedBy 集合，调用方取得的是同一个容器引用。 */
    public List<SQLAssignItem> getMappedByDirect() {
        return mappedBy;
    }

    public List<SQLAssignItem> getColProperties() {
        if (colProperties == null) {
            colProperties = new ArrayList<SQLAssignItem>();
        }
        return colProperties;
    }

    /** 取得 encode 对应的 SQLExpr 子结构。 */
    public SQLExpr getEncode() {
        return encode;
    }

    /** 把传入的 SQLExpr 直接保存为 encode。 */
    public void setEncode(SQLExpr encode) {
        this.encode = encode;
    }

    /** 取得 compression 对应的 SQLExpr 子结构。 */
    public SQLExpr getCompression() {
        return compression;
    }

    /** 把传入的 SQLExpr 直接保存为 compression。 */
    public void setCompression(SQLExpr compression) {
        this.compression = compression;
    }

    /** 把传入的 SQLIntegerExpr 直接保存为 blockSize。 */
    public void setBlockSize(SQLIntegerExpr blockSize) {
        this.blockSize = blockSize;
    }

    /** 取得 blockSize 对应的 SQLIntegerExpr 子结构。 */
    public SQLIntegerExpr getBlockSize() {
        return blockSize;
    }

    /** 返回对象持有的 colProperties 集合，调用方取得的是同一个容器引用。 */
    public List<SQLAssignItem> getColPropertiesDirect() {
        return colProperties;
    }

}
