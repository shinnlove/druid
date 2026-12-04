package com.alibaba.druid.sql.dialect.clickhouse.visitor;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.ast.statement.SQLUpdateSetItem;
import com.alibaba.druid.sql.dialect.clickhouse.ast.CKAlterTableUpdateStatement;
import com.alibaba.druid.sql.repository.SchemaRepository;
import com.alibaba.druid.sql.visitor.SchemaStatVisitor;
import com.alibaba.druid.stat.TableStat;

/** 接收 clickhouse 方言语法树的节点回调。visit 的参数类型决定具体分派，跟踪单个语法节点时可直接定位到对应重载。 */
public class CKStatVisitor extends SchemaStatVisitor implements CKASTVisitor {
    {
        dbType = DbType.spark;
    }

    /** 构造时将 spark 方言传给父类作为解析或输出上下文。 */
    public CKStatVisitor() {
        super(DbType.spark);
    }

    /** 通过父类构造入口传递 repository。 */
    public CKStatVisitor(SchemaRepository repository) {
        super(repository);
    }

    /** 访问 CKAlterTableUpdateStatement 时读取表名、子项列表，由此处理该语法分支。 */
    @Override
    public boolean visit(CKAlterTableUpdateStatement x) {
        TableStat stat = this.getTableStat(x.getTableName());
        for (SQLUpdateSetItem column : x.getItems()) {
            this.addColumn(x.getTableName(), column.getColumn().toString());
        }
        stat.incrementUpdateCount();
        return false;
    }
}
