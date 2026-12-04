package com.alibaba.druid.sql.ast;

import com.alibaba.druid.sql.ast.statement.SQLSelectOrderByItem;

import java.util.List;

/** 通用 SQL 语法树中的 SQLIndex 契约，调用方可通过 getCovering、getColumns 操作相应节点。 */
public interface SQLIndex extends SQLObject {
    List<SQLName> getCovering();

    List<SQLSelectOrderByItem> getColumns();
}
