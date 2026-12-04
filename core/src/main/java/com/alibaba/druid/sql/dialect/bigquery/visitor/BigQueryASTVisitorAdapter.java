package com.alibaba.druid.sql.dialect.bigquery.visitor;

import com.alibaba.druid.sql.visitor.SQLASTVisitorAdapter;

/** 组合 bigquery 方言的访问器能力。由 SQLASTVisitorAdapter 提供基础实现。 */
public class BigQueryASTVisitorAdapter extends SQLASTVisitorAdapter implements BigQueryVisitor {
}
