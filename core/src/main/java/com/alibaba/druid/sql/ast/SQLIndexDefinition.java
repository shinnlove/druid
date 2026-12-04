package com.alibaba.druid.sql.ast;

import com.alibaba.druid.sql.ast.expr.SQLIdentifierExpr;
import com.alibaba.druid.sql.ast.statement.SQLAssignItem;
import com.alibaba.druid.sql.ast.statement.SQLSelectOrderByItem;
import com.alibaba.druid.sql.ast.statement.SQLTableSource;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;
import com.alibaba.druid.util.FnvHash;

import java.util.ArrayList;
import java.util.List;

/**
 * 通用 SQL 的 INDEX DEFINITION 语法节点，保存分区方式、hasConstraint、symbol 等。
 *
 * version 1.0
 * Author zzy
 * Date 2019-06-04 11:27
 */
public class SQLIndexDefinition extends SQLObjectImpl implements SQLIndex {
    // for polardb-x partition manage
    protected SQLPartitionBy partitioning;
    /**
     * [CONSTRAINT [symbol]] [GLOBAL|LOCAL] [FULLTEXT|SPATIAL|UNIQUE|PRIMARY] [INDEX|KEY]
     * [index_name] [index_type] (key_part,...) [COVERING (col_name,...)] [index_option] ...
     */

    private boolean hasConstraint;
    private SQLName symbol;
    private boolean global;
    private boolean local;
    private String type;
    private boolean hashMapType; //for ads
    private boolean hashType; //for ads
    private boolean index;
    private boolean key;
    private SQLName name;
    private SQLTableSource table;
    private List<SQLSelectOrderByItem> columns = new ArrayList<SQLSelectOrderByItem>();
    private SQLIndexOptions options;

    // DRDS
    private SQLExpr dbPartitionBy;
    private SQLExpr tbPartitionBy;
    private SQLExpr tbPartitions;
    private List<SQLName> covering = new ArrayList<SQLName>();

    // For fulltext index when create table.
    private SQLName analyzerName;
    private SQLName indexAnalyzerName;
    private SQLName queryAnalyzerName;
    private SQLName withDicName;

    // Compatible layer.
    private List<SQLAssignItem> compatibleOptions = new ArrayList<SQLAssignItem>();

    /** 读取 SQLIndexDefinition 上保存的 hasConstraint 标志。 */
    public boolean hasConstraint() {
        return hasConstraint;
    }

    /** 将 hasConstraint 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setHasConstraint(boolean hasConstraint) {
        this.hasConstraint = hasConstraint;
    }

    /** 取得 symbol 对应的 SQLName 子结构。 */
    public SQLName getSymbol() {
        return symbol;
    }

    /** 设置 symbol，并把传入子节点的父引用指向当前 SQLIndexDefinition，使其能回溯所属语法结构。 */
    public void setSymbol(SQLName symbol) {
        if (symbol != null) {
            if (getParent() != null) {
                symbol.setParent(getParent());
            } else {
                symbol.setParent(this);
            }
        }
        this.symbol = symbol;
    }

    /** 读取全局标志，结果来自当前对象的 global 字段。 */
    public boolean isGlobal() {
        return global;
    }

    /** 更新全局标志，后续读取使用当前字段 global。 */
    public void setGlobal(boolean global) {
        this.global = global;
    }

    /** 读取 SQLIndexDefinition 上保存的 local 标志。 */
    public boolean isLocal() {
        return local;
    }

    /** 将 local 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setLocal(boolean local) {
        this.local = local;
    }

    /** 读取类型标记，结果来自当前对象的 type 字段。 */
    public String getType() {
        return type;
    }

    /** 更新类型标记，后续读取使用当前字段 type。 */
    public void setType(String type) {
        this.type = type;
    }

    /** 读取 SQLIndexDefinition 上保存的 hashMapType 标志。 */
    public boolean isHashMapType() {
        return hashMapType;
    }

    /** 将 hashMapType 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setHashMapType(boolean hashMapType) {
        this.hashMapType = hashMapType;
    }

    /** 读取 SQLIndexDefinition 上保存的 hashType 标志。 */
    public boolean isHashType() {
        return hashType;
    }

    /** 将 hashType 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setHashType(boolean hashType) {
        this.hashType = hashType;
    }

    /** 读取索引，结果来自当前对象的 index 字段。 */
    public boolean isIndex() {
        return index;
    }

    /** 更新索引，后续读取使用当前字段 index。 */
    public void setIndex(boolean index) {
        this.index = index;
    }

    /** 读取键列或键值，结果来自当前对象的 key 字段。 */
    public boolean isKey() {
        return key;
    }

    /** 更新键列或键值，后续读取使用当前字段 key。 */
    public void setKey(boolean key) {
        this.key = key;
    }

    /** 取得名称节点对应的 SQLName 子结构。 */
    public SQLName getName() {
        return name;
    }

    /** 设置名称节点，并把传入子节点的父引用指向当前 SQLIndexDefinition，使其能回溯所属语法结构。 */
    public void setName(SQLName name) {
        if (name != null) {
            if (getParent() != null) {
                name.setParent(getParent());
            } else {
                name.setParent(this);
            }
        }
        this.name = name;
    }

    /** 取得表节点对应的 SQLTableSource 子结构。 */
    public SQLTableSource getTable() {
        return table;
    }

    /** 设置表节点，并把传入子节点的父引用指向当前 SQLIndexDefinition，使其能回溯所属语法结构。 */
    public void setTable(SQLTableSource table) {
        if (table != null) {
            if (getParent() != null) {
                table.setParent(getParent());
            } else {
                table.setParent(this);
            }
        }
        this.table = table;
    }

    /** 返回对象持有的 columns 集合，调用方取得的是同一个容器引用。 */
    @Override
    public List<SQLSelectOrderByItem> getColumns() {
        return columns;
    }

    /** 更新列清单，后续读取使用当前字段 columns。 */
    public void setColumns(List<SQLSelectOrderByItem> columns) {
        this.columns = columns;
    }

    /** 以 options 不等于 null 为成立条件。 */
    public boolean hasOptions() {
        return options != null;
    }

    public SQLIndexOptions getOptions() {
        if (null == options) {
            options = new SQLIndexOptions();
            options.setParent(this);
        }
        return options;
    }

    /** 取得 dbPartitionBy 对应的 SQLExpr 子结构。 */
    public SQLExpr getDbPartitionBy() {
        return dbPartitionBy;
    }

    /** 设置 dbPartitionBy，并把传入子节点的父引用指向当前 SQLIndexDefinition，使其能回溯所属语法结构。 */
    public void setDbPartitionBy(SQLExpr dbPartitionBy) {
        if (dbPartitionBy != null) {
            if (getParent() != null) {
                dbPartitionBy.setParent(getParent());
            } else {
                dbPartitionBy.setParent(this);
            }
        }
        this.dbPartitionBy = dbPartitionBy;
    }

    /** 取得 tbPartitionBy 对应的 SQLExpr 子结构。 */
    public SQLExpr getTbPartitionBy() {
        return tbPartitionBy;
    }

    /** 设置 tbPartitionBy，并把传入子节点的父引用指向当前 SQLIndexDefinition，使其能回溯所属语法结构。 */
    public void setTbPartitionBy(SQLExpr tbPartitionBy) {
        if (tbPartitionBy != null) {
            if (getParent() != null) {
                tbPartitionBy.setParent(getParent());
            } else {
                tbPartitionBy.setParent(this);
            }
        }
        this.tbPartitionBy = tbPartitionBy;
    }

    /** 取得 tbPartitions 对应的 SQLExpr 子结构。 */
    public SQLExpr getTbPartitions() {
        return tbPartitions;
    }

    /** 设置 tbPartitions，并把传入子节点的父引用指向当前 SQLIndexDefinition，使其能回溯所属语法结构。 */
    public void setTbPartitions(SQLExpr tbPartitions) {
        if (tbPartitions != null) {
            if (getParent() != null) {
                tbPartitions.setParent(getParent());
            } else {
                tbPartitions.setParent(this);
            }
        }
        this.tbPartitions = tbPartitions;
    }

    /** 返回对象持有的 covering 集合，调用方取得的是同一个容器引用。 */
    @Override
    public List<SQLName> getCovering() {
        return covering;
    }

    /** 将 covering 切换为传入的集合引用，元素沿用调用方传入的实例。 */
    public void setCovering(List<SQLName> covering) {
        this.covering = covering;
    }

    /** 取得 analyzerName 对应的 SQLName 子结构。 */
    public SQLName getAnalyzerName() {
        return analyzerName;
    }

    /** 设置 analyzerName，并把传入子节点的父引用指向当前 SQLIndexDefinition，使其能回溯所属语法结构。 */
    public void setAnalyzerName(SQLName analyzerName) {
        if (analyzerName != null) {
            if (getParent() != null) {
                analyzerName.setParent(getParent());
            } else {
                analyzerName.setParent(this);
            }
        }
        this.analyzerName = analyzerName;
    }

    /** 取得 indexAnalyzerName 对应的 SQLName 子结构。 */
    public SQLName getIndexAnalyzerName() {
        return indexAnalyzerName;
    }

    /** 设置 indexAnalyzerName，并把传入子节点的父引用指向当前 SQLIndexDefinition，使其能回溯所属语法结构。 */
    public void setIndexAnalyzerName(SQLName indexAnalyzerName) {
        if (indexAnalyzerName != null) {
            if (getParent() != null) {
                indexAnalyzerName.setParent(getParent());
            } else {
                indexAnalyzerName.setParent(this);
            }
        }
        this.indexAnalyzerName = indexAnalyzerName;
    }

    /** 取得 queryAnalyzerName 对应的 SQLName 子结构。 */
    public SQLName getQueryAnalyzerName() {
        return queryAnalyzerName;
    }

    /** 设置 queryAnalyzerName，并把传入子节点的父引用指向当前 SQLIndexDefinition，使其能回溯所属语法结构。 */
    public void setQueryAnalyzerName(SQLName queryAnalyzerName) {
        if (queryAnalyzerName != null) {
            if (getParent() != null) {
                queryAnalyzerName.setParent(getParent());
            } else {
                queryAnalyzerName.setParent(this);
            }
        }
        this.queryAnalyzerName = queryAnalyzerName;
    }

    /** 取得 withDicName 对应的 SQLName 子结构。 */
    public SQLName getWithDicName() {
        return withDicName;
    }

    /** 设置 withDicName，并把传入子节点的父引用指向当前 SQLIndexDefinition，使其能回溯所属语法结构。 */
    public void setWithDicName(SQLName withDicName) {
        if (withDicName != null) {
            if (getParent() != null) {
                withDicName.setParent(getParent());
            } else {
                withDicName.setParent(this);
            }
        }
        this.withDicName = withDicName;
    }

    /** 取得分区方式对应的 SQLPartitionBy 子结构。 */
    public SQLPartitionBy getPartitioning() {
        return partitioning;
    }

    /** 把传入的 SQLPartitionBy 直接保存为分区方式。 */
    public void setPartitioning(SQLPartitionBy partitioning) {
        this.partitioning = partitioning;
    }

    /** 返回对象持有的 compatibleOptions 集合，调用方取得的是同一个容器引用。 */
    public List<SQLAssignItem> getCompatibleOptions() {
        return compatibleOptions;
    }

    /** 将当前 SQLIndexDefinition 交给 SQLASTVisitor，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            if (name != null) {
                name.accept(visitor);
            }

            for (final SQLSelectOrderByItem item : columns) {
                if (item != null) {
                    item.accept(visitor);
                }
            }
            for (final SQLName item : covering) {
                if (item != null) {
                    item.accept(visitor);
                }
            }
        }
        visitor.endVisit(this);
    }

    /** 将当前节点内容复制到目标对象，symbol、名称节点、表节点等使用各自的 clone 复制。 */
    public void cloneTo(SQLIndexDefinition definition) {
        SQLObject parent;
        if (definition.getParent() != null) {
            parent = definition.getParent();
        } else {
            parent = definition;
        }
        definition.hasConstraint = hasConstraint;
        if (symbol != null) {
            definition.symbol = symbol.clone();
            definition.symbol.setParent(parent);
        }
        definition.global = global;
        definition.local = local;
        definition.type = type;
        definition.hashMapType = hashMapType;
        definition.index = index;
        definition.key = key;
        if (name != null) {
            definition.name = name.clone();
            definition.name.setParent(parent);
        }
        if (table != null) {
            definition.table = table.clone();
            definition.table.setParent(parent);
        }
        for (SQLSelectOrderByItem item : columns) {
            SQLSelectOrderByItem item1 = item.clone();
            item1.setParent(parent);
            definition.columns.add(item1);
        }
        if (options != null) {
            options.cloneTo(definition.getOptions());
        }
        if (dbPartitionBy != null) {
            definition.dbPartitionBy = dbPartitionBy.clone();
            definition.dbPartitionBy.setParent(parent);
        }
        if (tbPartitionBy != null) {
            definition.tbPartitionBy = tbPartitionBy.clone();
            definition.tbPartitionBy.setParent(parent);
        }
        if (tbPartitions != null) {
            definition.tbPartitions = tbPartitions.clone();
            definition.tbPartitions.setParent(parent);
        }
        if (partitioning != null) {
            definition.partitioning = partitioning.clone();
            definition.partitioning.setParent(parent);
        }
        for (SQLName name : covering) {
            SQLName name1 = name.clone();
            name1.setParent(parent);
            definition.covering.add(name1);
        }
        if (analyzerName != null) {
            definition.analyzerName = analyzerName.clone();
            definition.analyzerName.setParent(parent);
        }
        if (indexAnalyzerName != null) {
            definition.indexAnalyzerName = indexAnalyzerName.clone();
            definition.indexAnalyzerName.setParent(parent);
        }
        if (withDicName != null) {
            definition.withDicName = withDicName.clone();
            definition.withDicName.setParent(parent);
        }
        if (queryAnalyzerName != null) {
            definition.queryAnalyzerName = queryAnalyzerName.clone();
            definition.queryAnalyzerName.setParent(parent);
        }
        for (SQLAssignItem item : compatibleOptions) {
            SQLAssignItem item2 = item.clone();
            item2.setParent(parent);
            definition.compatibleOptions.add(item2);
        }
    }

    //
    // Function for compatibility.
    //

    /** 追加选项，并把传入子节点的父引用指向当前 SQLIndexDefinition，使其能回溯所属语法结构。 */
    public void addOption(String name, SQLExpr value) {
        SQLAssignItem assignItem = new SQLAssignItem(new SQLIdentifierExpr(name), value);
        if (getParent() != null) {
            assignItem.setParent(getParent());
        } else {
            assignItem.setParent(this);
        }
        getCompatibleOptions().add(assignItem);
    }

    /** 本方法向 getDistanceMeasure、getAlgorithm 等本类调用点返回 SQLExpr。 */
    public SQLExpr getOption(String name) {
        if (name == null) {
            return null;
        }

        return getOption(
                FnvHash.hashCode64(name));
    }

    /** 返回 SQLIdentifierExpr 实例，供调用方继续使用。 */
    public SQLExpr getOption(long hash64) {
        // Search in compatible list first.
        for (SQLAssignItem item : compatibleOptions) {
            final SQLExpr target = item.getTarget();
            if (target instanceof SQLIdentifierExpr) {
                if (((SQLIdentifierExpr) target).hashCode64() == hash64) {
                    return item.getValue();
                }
            }
        }

        // Now search in new options.
        if (null == options) {
            return null;
        }

        if (hash64 == FnvHash.Constants.KEY_BLOCK_SIZE) {
            return options.getKeyBlockSize();
        } else if (hash64 == FnvHash.Constants.ALGORITHM) {
            if (options.getAlgorithm() != null) {
                return new SQLIdentifierExpr(options.getAlgorithm());
            }
            return null;
        } else if (hash64 == FnvHash.hashCode64("LOCK")) {
            if (options.getLock() != null) {
                return new SQLIdentifierExpr(options.getLock());
            }
            return null;
        }

        for (SQLAssignItem item : options.getOtherOptions()) {
            final SQLExpr target = item.getTarget();
            if (target instanceof SQLIdentifierExpr) {
                if (((SQLIdentifierExpr) target).hashCode64() == hash64) {
                    return item.getValue();
                }
            }
        }

        return null;
    }

    public String getDistanceMeasure() {
        SQLExpr expr = getOption(FnvHash.Constants.DISTANCEMEASURE);
        if (expr == null) {
            return null;
        }

        return expr.toString();
    }

    public String getAlgorithm() {
        if (options != null && options.getAlgorithm() != null) {
            return options.getAlgorithm();
        }

        SQLExpr expr = getOption(FnvHash.Constants.ALGORITHM);
        if (expr == null) {
            return null;
        }

        return expr.toString();
    }

}
