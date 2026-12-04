/*
 * Copyright 1999-2017 Alibaba Group Holding Ltd.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.alibaba.druid.sql.dialect.oscar.ast.stmt;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLTop;
import com.alibaba.druid.sql.ast.expr.SQLIntegerExpr;
import com.alibaba.druid.sql.ast.statement.SQLSelectQueryBlock;
import com.alibaba.druid.sql.dialect.oscar.ast.OscarObject;
import com.alibaba.druid.sql.dialect.oscar.ast.OscarObjectImpl;
import com.alibaba.druid.sql.dialect.oscar.visitor.OscarASTVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** oscar 方言的 SELECT QUERY BLOCK 语法节点，保存 distinctOn、top、fetch 等。 */
public class OscarSelectQueryBlock extends SQLSelectQueryBlock implements OscarObject {
    private List<SQLExpr> distinctOn = new ArrayList<SQLExpr>(2);

    private SQLTop top;

    private FetchClause fetch;
    private ForClause forClause;
    private IntoOptionTemp intoOptionTemp;
    private IntoOptionLocal intoOptionLocal;

    /** 将当前 OscarSelectQueryBlock 交给 OscarASTVisitor。访问器要求继续时，依次访问 top、distinctOn、投影列清单、INTO 目标等，最后回调 endVisit。 */
    @Override
    public void accept0(OscarASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, this.top);
            acceptChild(visitor, this.distinctOn);
            acceptChild(visitor, this.selectList);
            acceptChild(visitor, this.into);
            acceptChild(visitor, this.from);
            acceptChild(visitor, this.where);
            acceptChild(visitor, this.groupBy);
            acceptChild(visitor, this.windows);
            acceptChild(visitor, this.orderBy);
            acceptChild(visitor, this.limit);
            acceptChild(visitor, this.fetch);
            acceptChild(visitor, this.forClause);
        }
        visitor.endVisit(this);
    }

    /** 列举 oscar 方言节点的 IntoOptionTemp 取值，包括 TEMPORARY、TEMP。 */
    public static enum IntoOptionTemp {
        TEMPORARY, TEMP
    }

    /** 列举 oscar 方言节点的 IntoOptionLocal 取值，包括 LOCAL、GLOBAL。 */
    public static enum IntoOptionLocal {
        LOCAL, GLOBAL
    }

    public OscarSelectQueryBlock() {
        dbType = DbType.oscar;
    }

    /** 取得 intoOptionTemp 的 IntoOptionTemp 表示，供解析后的节点读取使用。 */
    public IntoOptionTemp getIntoOptionTemp() {
        return intoOptionTemp;
    }

    /** 用传入的 IntoOptionTemp 替换当前 IntoOptionTemp 属性引用。 */
    public void setIntoOptionTemp(IntoOptionTemp intoOptionTemp) {
        this.intoOptionTemp = intoOptionTemp;
    }

    /** 取得 intoOptionLocal 的 IntoOptionLocal 表示，供解析后的节点读取使用。 */
    public IntoOptionLocal getIntoOptionLocal() {
        return intoOptionLocal;
    }

    /** 用传入的 IntoOptionLocal 替换当前 IntoOptionLocal 属性引用。 */
    public void setIntoOptionLocal(IntoOptionLocal intoOptionLocal) {
        this.intoOptionLocal = intoOptionLocal;
    }

    /** 将通用访问器分派到 OscarASTVisitor 的重载，具体方言节点从该入口继续遍历。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor instanceof OscarASTVisitor) {
            accept0((OscarASTVisitor) visitor);
        } else {
            super.accept0(visitor);
        }
    }

    /** 取得 fetch 的 FetchClause 表示，供解析后的节点读取使用。 */
    public FetchClause getFetch() {
        return fetch;
    }

    /** 用传入的 FetchClause 替换当前 Fetch 属性引用。 */
    public void setFetch(FetchClause fetch) {
        this.fetch = fetch;
    }

    /** 取得 forClause 的 ForClause 表示，供解析后的节点读取使用。 */
    public ForClause getForClause() {
        return forClause;
    }

    /** 用传入的 ForClause 替换当前 ForClause 属性引用。 */
    public void setForClause(ForClause forClause) {
        this.forClause = forClause;
    }

    /** 返回对象持有的 distinctOn 集合，调用方取得的是同一个容器引用。 */
    public List<SQLExpr> getDistinctOn() {
        return distinctOn;
    }

    /** 将 distinctOn 切换为传入的集合引用，元素沿用调用方传入的实例。 */
    public void setDistinctOn(List<SQLExpr> distinctOn) {
        this.distinctOn = distinctOn;
    }

    /** oscar 方言的 FETCH 语法节点，保存选项、count。 */
    public static class FetchClause extends OscarObjectImpl {
        /** 列举 oscar 方言节点的 Option 取值，包括 FIRST、NEXT。 */
        public static enum Option {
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

        /** 把传入的 SQLExpr 直接保存为 count。 */
        public void setCount(SQLExpr count) {
            this.count = count;
        }

        /** 将当前 FetchClause 交给 OscarASTVisitor。访问器要求继续时，依次访问 count，最后回调 endVisit。 */
        @Override
        public void accept0(OscarASTVisitor visitor) {
            if (visitor.visit(this)) {
                acceptChild(visitor, count);
            }
            visitor.endVisit(this);
        }

    }

    /** 设置 top，并把传入子节点的父引用指向当前 OscarSelectQueryBlock，使其能回溯所属语法结构。 */
    public void setTop(SQLTop top) {
        if (top != null) {
            top.setParent(this);
        }
        this.top = top;
    }

    /** 取得 top 对应的 SQLTop 子结构。 */
    public SQLTop getTop() {
        return top;
    }

    /** 复用同名重载，实际传入 new SQLTop(new SQLIntegerExpr(rowCount))。 */
    public void setTop(int rowCount) {
        setTop(new SQLTop(new SQLIntegerExpr(rowCount)));
    }

    /** oscar 方言的 FOR 语法节点，保存 of、noWait、skipLocked 等。 */
    public static class ForClause extends OscarObjectImpl {
        /** 列举 oscar 方言节点的 Option 取值，包括 UPDATE、SHARE。 */
        public static enum Option {
            UPDATE, SHARE
        }

        private List<SQLExpr> of = new ArrayList<SQLExpr>(2);
        private boolean noWait;
        private boolean skipLocked;
        private Option option;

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

        /** 将 of 切换为传入的集合引用，元素沿用调用方传入的实例。 */
        public void setOf(List<SQLExpr> of) {
            this.of = of;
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

        /** 将当前 ForClause 交给 OscarASTVisitor。访问器要求继续时，依次访问 of，最后回调 endVisit。 */
        @Override
        public void accept0(OscarASTVisitor visitor) {
            if (visitor.visit(this)) {
                acceptChild(visitor, of);
            }
            visitor.endVisit(this);
        }
    }
}
