package com.alibaba.druid.sql.dialect.starrocks.ast;

import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.SQLObjectImpl;
import com.alibaba.druid.sql.ast.statement.SQLAssignItem;
import com.alibaba.druid.sql.ast.statement.SQLTableElement;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/**
 * starrocks 方言的 INDEX DEFINITION 语法节点，保存索引名、列清单、索引类型等。
 *
 * INDEX index_name (col_name[, col_name, ...]) [USING BITMAP] [COMMENT '']
 * @author lizongbo
 * @see <a href="https://docs.starrocks.io/zh/docs/sql-reference/sql-statements/data-definition/CREATE_TABLE/">...</a>
 */
public class StarRocksIndexDefinition extends SQLObjectImpl implements SQLTableElement {
    private SQLName indexName;
    private List<SQLName> columns = new ArrayList<SQLName>();
    private String indexType;
    private SQLExpr comment;
    private final List<SQLAssignItem> indexOption = new ArrayList<SQLAssignItem>();

    /** 返回对象持有的 indexOption 集合，调用方取得的是同一个容器引用。 */
    public List<SQLAssignItem> getIndexOption() {
        return indexOption;
    }

    /** 读取索引类型，结果来自当前对象的 indexType 字段。 */
    public String getIndexType() {
        return indexType;
    }

    /** 更新索引类型，后续读取使用当前字段 indexType。 */
    public void setIndexType(String indexType) {
        this.indexType = indexType;
    }

    /** 取得索引名对应的 SQLName 子结构。 */
    public SQLName getIndexName() {
        return indexName;
    }

    /** 把传入的 SQLName 直接保存为索引名。 */
    public void setIndexName(SQLName indexName) {
        this.indexName = indexName;
    }

    /** 返回对象持有的 columns 集合，调用方取得的是同一个容器引用。 */
    public List<SQLName> getColumns() {
        return columns;
    }

    /** 更新列清单，后续读取使用当前字段 columns。 */
    public void setColumns(List<SQLName> columns) {
        this.columns = columns;
    }

    /** 取得注释对应的 SQLExpr 子结构。 */
    public SQLExpr getComment() {
        return comment;
    }

    /** 把传入的 SQLExpr 直接保存为注释。 */
    public void setComment(SQLExpr comment) {
        this.comment = comment;
    }

    /** 将当前 StarRocksIndexDefinition 交给 SQLASTVisitor。访问器要求继续时，依次访问索引名、列清单，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor v) {
        if (v.visit(this)) {
            acceptChild(v, indexName);
            acceptChild(v, columns);
        }
        v.endVisit(this);

    }

    /** 构造 StarRocksIndexDefinition 的副本，索引名、列节点使用各自的 clone 复制。 */
    @Override
    public StarRocksIndexDefinition clone() {
        StarRocksIndexDefinition x = new StarRocksIndexDefinition();
        if (indexName != null) {
            x.setIndexName(indexName.clone());
        }
        for (SQLName column : columns) {
            SQLName columnCloned = column.clone();
            columnCloned.setParent(x);
            x.columns.add(columnCloned);
        }
        x.indexType = indexType;
        x.comment = comment;
        return x;
    }
}
