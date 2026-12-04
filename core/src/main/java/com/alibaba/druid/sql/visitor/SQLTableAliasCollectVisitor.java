package com.alibaba.druid.sql.visitor;

import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.statement.*;
import com.alibaba.druid.util.FnvHash;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

/** 接收通用 SQL 语法树的节点回调。visit 的参数类型决定具体分派，跟踪单个语法节点时可直接定位到对应重载。 */
public class SQLTableAliasCollectVisitor extends SQLASTVisitorAdapter {
    protected Map<Long, SQLTableSource> tableSourceMap = new LinkedHashMap<Long, SQLTableSource>();
    protected volatile int seed;

    /** 访问 SQLLateralViewTableSource 时读取别名，由此处理该语法分支。 */
    public boolean visit(SQLLateralViewTableSource x) {
        String alias = x.getAlias();
        if (alias == null) {
            return false;
        }

        long hashCode64 = FnvHash.hashCode64(alias);
        tableSourceMap.put(hashCode64, x);
        return true;
    }

    /** 访问 SQLValuesTableSource 时读取别名，由此处理该语法分支。 */
    public boolean visit(SQLValuesTableSource x) {
        String alias = x.getAlias();
        if (alias == null) {
            return false;
        }

        long hashCode64 = FnvHash.hashCode64(alias);
        tableSourceMap.put(hashCode64, x);
        return true;
    }

    /** 访问 SQLUnionQueryTableSource 时读取别名、集合查询，由此处理该语法分支。 */
    public boolean visit(SQLUnionQueryTableSource x) {
        String alias = x.getAlias();
        if (alias == null) {
            x.getUnion().accept(this);
            return false;
        }

        long hashCode64 = FnvHash.hashCode64(alias);
        tableSourceMap.put(hashCode64, x);
        return true;
    }

    /** 访问 SQLSubqueryTableSource 时读取别名、查询节点，由此处理该语法分支。 */
    public boolean visit(SQLSubqueryTableSource x) {
        String alias = x.getAlias();
        if (alias == null) {
            x.getSelect().accept(this);
            return false;
        }

        long hashCode64 = FnvHash.hashCode64(alias);
        tableSourceMap.put(hashCode64, x);
        return true;
    }

    /** 访问 SQLJoinTableSource 时读取别名，由此处理该语法分支。 */
    public boolean visit(SQLJoinTableSource x) {
        String alias = x.getAlias();
        if (alias == null) {
            return true;
        }
        long hashCode64 = FnvHash.hashCode64(alias);
        tableSourceMap.put(hashCode64, x);
        return true;
    }

    /** 访问 SQLWithSubqueryClause.Entry 时读取别名，由此处理该语法分支。 */
    public boolean visit(SQLWithSubqueryClause.Entry x) {
        String alias = x.getAlias();
        if (alias == null) {
            return true;
        }
        long hashCode64 = FnvHash.hashCode64(alias);
        tableSourceMap.put(hashCode64, x);
        return true;
    }

    /** 访问 SQLExprTableSource 时读取别名、表达式，由此处理该语法分支。 */
    public boolean visit(SQLExprTableSource x) {
        String alias = x.getAlias();

        if (alias == null) {
            SQLExpr expr = x.getExpr();
            if (expr instanceof SQLName) {
                long hashCode64 = ((SQLName) expr).nameHashCode64();
                tableSourceMap.put(hashCode64, x);
                return false;
            }
            return true;
        }

        return true;
    }

    /** 由 tableSourceMap.values 完成返回值计算。 */
    public Collection<SQLTableSource> getTableSources() {
        return tableSourceMap.values();
    }

    /** 由 tableSourceMap.get 完成返回值计算。 */
    public SQLTableSource getTableSource(long hashCode64) {
        return tableSourceMap.get(hashCode64);
    }

    /** 本方法向 genAlias 等本类调用点返回 boolean。 */
    public boolean containsTableSource(String alias) {
        if (alias == null) {
            return false;
        }
        long hashCode64 = FnvHash.hashCode64(alias);
        return tableSourceMap.containsKey(hashCode64);
    }

    public String genAlias(int seed) {
        String alias = null;
        for (; seed < 100; ) {
            String str = "G" + (seed++);
            if (!containsTableSource(str)) {
                alias = str;
                this.seed = seed;
                break;
            }
        }
        return alias;
    }

    /** 返回 seed 字段，同一属性也由 genAlias 访问。 */
    public int getSeed() {
        return seed;
    }
}
