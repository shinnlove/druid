package com.alibaba.druid.sql.dialect.dm.ast.stmt;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLTop;
import com.alibaba.druid.sql.ast.expr.SQLIntegerExpr;
import com.alibaba.druid.sql.ast.statement.SQLSelectQueryBlock;
import com.alibaba.druid.sql.dialect.dm.ast.DmObjectImpl;
import com.alibaba.druid.sql.dialect.dm.visitor.DmASTVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** dm 方言的 DM SELECT QUERY BLOCK 语法节点，保存 top、fetch、forClause。 */
public class DmSelectQueryBlock extends SQLSelectQueryBlock {
    private SQLTop top;
    private FetchClause fetch;
    private ForClause forClause;

    public DmSelectQueryBlock() {
        dbType = DbType.dm;
    }

    /** 取得 top 对应的 SQLTop 子结构。 */
    public SQLTop getTop() {
        return top;
    }

    /** 设置 top，并把传入子节点的父引用指向当前 DmSelectQueryBlock，使其能回溯所属语法结构。 */
    public void setTop(SQLTop top) {
        if (top != null) {
            top.setParent(this);
        }
        this.top = top;
    }

    /** 复用同名重载，实际传入 new SQLTop(new SQLIntegerExpr(rowCount))。 */
    public void setTop(int rowCount) {
        setTop(new SQLTop(new SQLIntegerExpr(rowCount)));
    }

    /** 取得 fetch 的 FetchClause 表示，供解析后的节点读取使用。 */
    public FetchClause getFetch() {
        return fetch;
    }

    /** 设置 fetch，并把传入子节点的父引用指向当前 DmSelectQueryBlock，使其能回溯所属语法结构。 */
    public void setFetch(FetchClause fetch) {
        if (fetch != null) {
            fetch.setParent(this);
        }
        this.fetch = fetch;
    }

    /** 取得 forClause 的 ForClause 表示，供解析后的节点读取使用。 */
    public ForClause getForClause() {
        return forClause;
    }

    /** 设置 forClause，并把传入子节点的父引用指向当前 DmSelectQueryBlock，使其能回溯所属语法结构。 */
    public void setForClause(ForClause forClause) {
        if (forClause != null) {
            forClause.setParent(this);
        }
        this.forClause = forClause;
    }

    /** dm 方言的 FETCH 语法节点，保存选项、count。 */
    public static class FetchClause extends DmObjectImpl {
        /** 列举 dm 方言节点的 Option 取值，包括 FIRST、NEXT。 */
        public enum Option {
            FIRST, NEXT
        }

        private Option option;
        private SQLExpr count;

        /** 读取选项，结果来自当前对象的 option 字段。 */
        public Option getOption() {
            return option;
        }

        /** 更新选项，后续读取使用当前字段 option。 */
        public void setOption(Option option) {
            this.option = option;
        }

        /** 取得 count 对应的 SQLExpr 子结构。 */
        public SQLExpr getCount() {
            return count;
        }

        /** 设置 count，并把传入子节点的父引用指向当前 FetchClause，使其能回溯所属语法结构。 */
        public void setCount(SQLExpr count) {
            if (count != null) {
                count.setParent(this);
            }
            this.count = count;
        }

        /** 将当前 FetchClause 交给 DmASTVisitor。访问器要求继续时，依次访问 count，最后回调 endVisit。 */
        @Override
        public void accept0(DmASTVisitor visitor) {
            if (visitor.visit(this)) {
                acceptChild(visitor, count);
            }
            visitor.endVisit(this);
        }
    }

    /** dm 方言的 FOR 语法节点，保存选项、of、noWait 等。 */
    public static class ForClause extends DmObjectImpl {
        /** 列举 dm 方言节点的 Option 取值，包括 UPDATE、SHARE。 */
        public enum Option {
            UPDATE, SHARE
        }

        private Option option;
        private List<SQLExpr> of = new ArrayList<>();
        private boolean noWait;
        private boolean skipLocked;
        private SQLExpr waitTimeout;

        /** 读取选项，结果来自当前对象的 option 字段。 */
        public Option getOption() {
            return option;
        }

        /** 更新选项，后续读取使用当前字段 option。 */
        public void setOption(Option option) {
            this.option = option;
        }

        /** 返回对象持有的 of 集合，调用方取得的是同一个容器引用。 */
        public List<SQLExpr> getOf() {
            return of;
        }

        /** 读取 ForClause 上保存的 noWait 标志。 */
        public boolean isNoWait() {
            return noWait;
        }

        /** 将 noWait 标志保存在当前语法节点上，供访问该节点时读取。 */
        public void setNoWait(boolean noWait) {
            this.noWait = noWait;
        }

        /** 读取 ForClause 上保存的 skipLocked 标志。 */
        public boolean isSkipLocked() {
            return skipLocked;
        }

        /** 将 skipLocked 标志保存在当前语法节点上，供访问该节点时读取。 */
        public void setSkipLocked(boolean skipLocked) {
            this.skipLocked = skipLocked;
        }

        /** 取得 waitTimeout 超时设置对应的 SQLExpr 子结构。 */
        public SQLExpr getWaitTimeout() {
            return waitTimeout;
        }

        /** 设置 waitTimeout 超时设置，并把传入子节点的父引用指向当前 ForClause，使其能回溯所属语法结构。 */
        public void setWaitTimeout(SQLExpr waitTimeout) {
            if (waitTimeout != null) {
                waitTimeout.setParent(this);
            }
            this.waitTimeout = waitTimeout;
        }

        /** 将当前 ForClause 交给 DmASTVisitor。访问器要求继续时，依次访问 of、waitTimeout 超时设置，最后回调 endVisit。 */
        @Override
        public void accept0(DmASTVisitor visitor) {
            if (visitor.visit(this)) {
                acceptChild(visitor, of);
                acceptChild(visitor, waitTimeout);
            }
            visitor.endVisit(this);
        }
    }

    /** 将通用访问器分派到 DmASTVisitor 的重载，具体方言节点从该入口继续遍历。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor instanceof DmASTVisitor) {
            accept0((DmASTVisitor) visitor);
        } else {
            super.accept0(visitor);
        }
    }

    /** 将当前 DmSelectQueryBlock 交给 DmASTVisitor，子节点的遍历由 acceptChild 负责，最后回调 endVisit。 */
    public void accept0(DmASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor);
        }
        visitor.endVisit(this);
    }

    /** 依次把 top、fetch、forClause 交给访问器，在当前节点内保持子项的遍历顺序。 */
    protected void acceptChild(SQLASTVisitor visitor) {
        acceptChild(visitor, top);
        acceptChild(visitor, this.getSelectList());
        acceptChild(visitor, this.getFrom());
        acceptChild(visitor, this.getWhere());
        acceptChild(visitor, this.getGroupBy());
        acceptChild(visitor, this.getWindows());
        acceptChild(visitor, this.getOrderBy());
        acceptChild(visitor, this.getLimit());
        acceptChild(visitor, fetch);
        acceptChild(visitor, forClause);
    }
}
