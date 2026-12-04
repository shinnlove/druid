package com.alibaba.druid.sql.visitor;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.SQLUtils;
import com.alibaba.druid.sql.ast.statement.SQLSubqueryTableSource;
import com.alibaba.druid.util.FnvHash;

import java.util.*;

/** 接收通用 SQL 语法树的节点回调。visit 的参数类型决定具体分派，跟踪单个语法节点时可直接定位到对应重载。 */
public class SQLSubQueryGroupVisitor extends SQLASTVisitorAdapter {
    private final DbType dbType;

    protected Map<Long, List<SQLSubqueryTableSource>> tableSourceMap = new LinkedHashMap<Long, List<SQLSubqueryTableSource>>();

    /** 初始化 SQLSubQueryGroupVisitor，保存数据库方言。 */
    public SQLSubQueryGroupVisitor(DbType dbType) {
        this.dbType = dbType;
    }

    /** 访问 SQLSubqueryTableSource 时读取查询节点，由此处理该语法分支。 */
    public boolean visit(SQLSubqueryTableSource x) {
        String sql = SQLUtils.toSQLString(x.getSelect(), dbType);
        long hashCode64 = FnvHash.fnv1a_64(sql);
        List<SQLSubqueryTableSource> list = tableSourceMap.get(hashCode64);
        if (list == null) {
            list = new ArrayList<SQLSubqueryTableSource>();
            tableSourceMap.put(hashCode64, list);
        }
        list.add(x);

        return true;
    }

    /** 由 tableSourceMap.values 完成返回值计算。 */
    public Collection<List<SQLSubqueryTableSource>> getGroupedSubqueryTableSources() {
        return tableSourceMap.values();
    }

}
