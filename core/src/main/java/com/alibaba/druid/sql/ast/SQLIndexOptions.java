package com.alibaba.druid.sql.ast;

import com.alibaba.druid.sql.ast.expr.SQLIdentifierExpr;
import com.alibaba.druid.sql.ast.statement.SQLAssignItem;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/**
 * 通用 SQL 的 INDEX OPTIONS 语法节点，保存索引类型、keyBlockSize、parserName 等。
 *
 * version 1.0
 * Author zzy
 * Date 2019-06-04 11:48
 */
public class SQLIndexOptions extends SQLObjectImpl {
    private String indexType; // Using btree/hash
    private SQLExpr keyBlockSize;
    private String parserName;
    private SQLExpr comment;
    private String algorithm;
    private String lock;
    private boolean invisible;
    private boolean visible;
    private boolean global;
    private boolean local;
    private List<SQLAssignItem> otherOptions = new ArrayList<SQLAssignItem>();

    public SQLIndexOptions() {
    }

    /** 读取索引类型，结果来自当前对象的 indexType 字段。 */
    public String getIndexType() {
        return indexType;
    }

    /** 更新索引类型，后续读取使用当前字段 indexType。 */
    public void setIndexType(String indexType) {
        this.indexType = indexType;
    }

    /** 取得 keyBlockSize 对应的 SQLExpr 子结构。 */
    public SQLExpr getKeyBlockSize() {
        return keyBlockSize;
    }

    /** 读取全局标志，结果来自当前对象的 global 字段。 */
    public boolean isGlobal() {
        return global;
    }

    /** 更新全局标志，后续读取使用当前字段 global。 */
    public void setGlobal(boolean global) {
        this.global = global;
    }

    /** 读取 SQLIndexOptions 上保存的 local 标志。 */
    public boolean isLocal() {
        return local;
    }

    /** 将 local 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setLocal(boolean local) {
        this.local = local;
    }

    /** 设置 keyBlockSize，并把传入子节点的父引用指向当前 SQLIndexOptions，使其能回溯所属语法结构。 */
    public void setKeyBlockSize(SQLExpr keyBlockSize) {
        if (keyBlockSize != null) {
            if (getParent() != null && getParent().getParent() != null) {
                keyBlockSize.setParent(getParent().getParent());
            } else {
                keyBlockSize.setParent(this);
            }
        }
        this.keyBlockSize = keyBlockSize;

        // Old parser code put it in options list.
        if (keyBlockSize != null && getParent() != null && getParent() instanceof SQLIndexDefinition) {
            SQLIndexDefinition parent = (SQLIndexDefinition) getParent();
            SQLAssignItem assignItem = new SQLAssignItem(new SQLIdentifierExpr("KEY_BLOCK_SIZE"), keyBlockSize);
            if (getParent() != null && getParent().getParent() != null) {
                assignItem.setParent(getParent().getParent());
            } else {
                assignItem.setParent(this);
            }
            parent.getCompatibleOptions().add(assignItem);
        }
    }

    /** 读取 SQLIndexOptions 保存的 parserName 字符串。 */
    public String getParserName() {
        return parserName;
    }

    /** 将 parserName 文本保存在当前语法节点上，供访问该节点时读取。 */
    public void setParserName(String parserName) {
        this.parserName = parserName;
    }

    /** 取得注释对应的 SQLExpr 子结构。 */
    public SQLExpr getComment() {
        return comment;
    }

    /** 设置注释，并把传入子节点的父引用指向当前 SQLIndexOptions，使其能回溯所属语法结构。 */
    public void setComment(SQLExpr comment) {
        if (comment != null) {
            if (getParent() != null && getParent().getParent() != null) {
                comment.setParent(getParent().getParent());
            } else {
                comment.setParent(this);
            }
        }
        this.comment = comment;
    }

    /** 读取算法选项，结果来自当前对象的 algorithm 字段。 */
    public String getAlgorithm() {
        return algorithm;
    }

    /** 设置算法选项，并把传入子节点的父引用指向当前 SQLIndexOptions，使其能回溯所属语法结构。 */
    public void setAlgorithm(String algorithm) {
        this.algorithm = algorithm;

        // Old parser code put it in options list.
        if (algorithm != null && getParent() != null && getParent() instanceof SQLIndexDefinition) {
            SQLIndexDefinition parent = (SQLIndexDefinition) getParent();
            SQLAssignItem assignItem = new SQLAssignItem(new SQLIdentifierExpr("ALGORITHM"), new SQLIdentifierExpr(algorithm));
            if (getParent() != null && getParent().getParent() != null) {
                assignItem.setParent(getParent().getParent());
            } else {
                assignItem.setParent(this);
            }
            parent.getCompatibleOptions().add(assignItem);
        }
    }

    public String getLock() {
        return lock;
    }

    /** 设置 lock，并把传入子节点的父引用指向当前 SQLIndexOptions，使其能回溯所属语法结构。 */
    public void setLock(String lock) {
        this.lock = lock;

        // Old parser code put it in options list.
        if (lock != null && getParent() != null && getParent() instanceof SQLIndexDefinition) {
            SQLIndexDefinition parent = (SQLIndexDefinition) getParent();
            SQLAssignItem assignItem = new SQLAssignItem(new SQLIdentifierExpr("LOCK"), new SQLIdentifierExpr(lock));
            if (getParent() != null && getParent().getParent() != null) {
                assignItem.setParent(getParent().getParent());
            } else {
                assignItem.setParent(this);
            }
            parent.getCompatibleOptions().add(assignItem);
        }
    }

    /** 读取 SQLIndexOptions 上保存的 invisible 标志。 */
    public boolean isInvisible() {
        return invisible;
    }

    /** 将 invisible 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setInvisible(boolean invisible) {
        this.invisible = invisible;
    }

    /** 读取 SQLIndexOptions 上保存的 visible 标志。 */
    public boolean isVisible() {
        return visible;
    }

    /** 将 visible 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setVisible(boolean visible) {
        this.visible = visible;
    }

    /** 返回对象持有的 otherOptions 集合，调用方取得的是同一个容器引用。 */
    public List<SQLAssignItem> getOtherOptions() {
        return otherOptions;
    }

    /** 将当前 SQLIndexOptions 交给 SQLASTVisitor，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        visitor.visit(this);
        visitor.endVisit(this);
    }

    /** 将当前节点内容复制到目标对象，keyBlockSize、注释使用各自的 clone 复制。 */
    public void cloneTo(SQLIndexOptions options) {
        SQLObject parent;
        if (options.getParent() != null && options.getParent().getParent() != null) {
            parent = options.getParent().getParent();
        } else {
            parent = options;
        }
        options.indexType = indexType;
        if (keyBlockSize != null) {
            options.keyBlockSize = keyBlockSize.clone();
            options.keyBlockSize.setParent(parent);
        }
        options.parserName = parserName;
        if (comment != null) {
            options.comment = comment.clone();
            options.comment.setParent(parent);
        }
        options.algorithm = algorithm;
        options.lock = lock;
        for (SQLAssignItem item : otherOptions) {
            SQLAssignItem item1 = item.clone();
            item1.setParent(parent);
            options.otherOptions.add(item1);
        }

        options.invisible = invisible;

        options.global = global;
        options.local = local;
    }
}
