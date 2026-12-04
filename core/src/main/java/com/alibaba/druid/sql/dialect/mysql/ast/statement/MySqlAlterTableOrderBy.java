package com.alibaba.druid.sql.dialect.mysql.ast.statement;

import com.alibaba.druid.sql.ast.statement.SQLAlterTableItem;
import com.alibaba.druid.sql.ast.statement.SQLSelectOrderByItem;
import com.alibaba.druid.sql.dialect.mysql.ast.MySqlObjectImpl;
import com.alibaba.druid.sql.dialect.mysql.visitor.MySqlASTVisitor;

import java.util.ArrayList;
import java.util.List;

/**
 * mysql 方言的 ALTER TABLE ORDER BY 语法节点，保存列清单。
 *
 * version 1.0
 * Author zzy
 * Date 2019-06-03 15:59
 */
public class MySqlAlterTableOrderBy extends MySqlObjectImpl implements SQLAlterTableItem {
    private List<SQLSelectOrderByItem> columns = new ArrayList<SQLSelectOrderByItem>();

    /** 将当前 MySqlAlterTableOrderBy 交给 MySqlASTVisitor。访问器要求继续时，依次访问列清单，最后回调 endVisit。 */
    @Override
    public void accept0(MySqlASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, columns);
        }
        visitor.endVisit(this);
    }

    /** 返回对象持有的 columns 集合，调用方取得的是同一个容器引用。 */
    public List<SQLSelectOrderByItem> getColumns() {
        return columns;
    }

    /** 通过 columns.add 更新内部集合，本次使用 column。 */
    public void addColumn(SQLSelectOrderByItem column) {
        columns.add(column);
    }
}
