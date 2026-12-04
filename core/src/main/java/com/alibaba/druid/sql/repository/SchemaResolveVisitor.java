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
package com.alibaba.druid.sql.repository;

import com.alibaba.druid.sql.ast.SQLDeclareItem;
import com.alibaba.druid.sql.ast.SQLObject;
import com.alibaba.druid.sql.ast.SQLOver;
import com.alibaba.druid.sql.ast.SQLParameter;
import com.alibaba.druid.sql.ast.expr.*;
import com.alibaba.druid.sql.ast.statement.*;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.HashMap;
import java.util.Map;

import static com.alibaba.druid.sql.repository.SchemaResolveVisitorFactory.*;

/**
 * 接收通用 SQL 语法树的节点回调。visit 的参数类型决定具体分派，跟踪单个语法节点时可直接定位到对应重载。
 *
 * Created by wenshao on 03/08/2017.
 */
public interface SchemaResolveVisitor extends SQLASTVisitor {
    boolean isEnabled(Option option);

    int getOptions();

    /** 在 SQL 元数据仓库中表示 Option。 */
    public static enum Option {
        ResolveAllColumn,
        ResolveIdentifierAlias,
        CheckColumnAmbiguous;

        private Option() {
            mask = (1 << ordinal());
        }

        public final int mask;

        public static int of(Option... options) {
            if (options == null) {
                return 0;
            }

            int value = 0;

            for (Option option : options) {
                value |= option.mask;
            }

            return value;
        }
    }

    SchemaRepository getRepository();

    Context getContext();

    Context createContext(SQLObject object);

    void popContext();

    /** 在 SQL 元数据仓库中表示 Context，保存父节点、object、level 等。 */
    public static class Context {
        public final Context parent;
        public final SQLObject object;
        public final int level;

        private SQLTableSource tableSource;

        private SQLTableSource from;

        private Map<Long, SQLTableSource> tableSourceMap;

        protected Map<Long, SQLDeclareItem> declares;

        /** 初始化 Context，保存 object、父节点。 */
        public Context(SQLObject object, Context parent) {
            this.object = object;
            this.parent = parent;
            this.level = parent == null
                    ? 0
                    : parent.level + 1;
        }

        /** 读取 FROM 子句中的数据来源，结果来自当前对象的 from 字段。 */
        public SQLTableSource getFrom() {
            return from;
        }

        /** 更新 FROM 子句中的数据来源，后续读取使用当前字段 from。 */
        public void setFrom(SQLTableSource from) {
            this.from = from;
        }

        /** 读取表来源，结果来自当前对象的 tableSource 字段。 */
        public SQLTableSource getTableSource() {
            return tableSource;
        }

        /** 更新表来源，后续读取使用当前字段 tableSource。 */
        public void setTableSource(SQLTableSource tableSource) {
            this.tableSource = tableSource;
        }

        public void addTableSource(long alias_hash, SQLTableSource tableSource) {
            if (tableSourceMap == null) {
                tableSourceMap = new HashMap<Long, SQLTableSource>();
            }

            tableSourceMap.put(alias_hash, tableSource);
        }

        protected void declare(SQLDeclareItem x) {
            if (declares == null) {
                declares = new HashMap<Long, SQLDeclareItem>();
            }
            declares.put(x.getName().nameHashCode64(), x);
        }

        protected SQLDeclareItem findDeclare(long nameHash) {
            if (declares == null) {
                return null;
            }
            return declares.get(nameHash);
        }

        protected SQLTableSource findTableSource(long nameHash) {
            SQLTableSource table = null;
            if (tableSourceMap != null) {
                table = tableSourceMap.get(nameHash);
            }

            return table;
        }

        protected SQLTableSource findTableSourceRecursive(long nameHash) {
            for (Context ctx = this; ctx != null; ctx = ctx.parent) {
                if (ctx.tableSourceMap != null) {
                    SQLTableSource table = ctx.tableSourceMap.get(nameHash);
                    if (table != null) {
                        return table;
                    }
                }
            }

            return null;
        }
    }

    /** 访问 SQLSelectStatement 时读取查询节点，由此处理该语法分支。 */
    default boolean visit(SQLSelectStatement x) {
        resolve(this, x.getSelect());
        return false;
    }

    /** 处理 SQLSelect 节点，返回 false 的分支会停止该节点的默认子树遍历。 */
    default boolean visit(SQLSelect x) {
        resolve(this, x);
        return false;
    }

    /** 处理 SQLWithSubqueryClause 节点，返回 false 的分支会停止该节点的默认子树遍历。 */
    default boolean visit(SQLWithSubqueryClause x) {
        resolve(this, x);
        return false;
    }

    /** 处理 SQLIfStatement 节点，返回 false 的分支会停止该节点的默认子树遍历。 */
    default boolean visit(SQLIfStatement x) {
        resolve(this, x);
        return false;
    }

    /** 处理 SQLCreateFunctionStatement 节点，返回 false 的分支会停止该节点的默认子树遍历。 */
    default boolean visit(SQLCreateFunctionStatement x) {
        resolve(this, x);
        return false;
    }

    /** 处理 SQLExprTableSource 节点，返回 false 的分支会停止该节点的默认子树遍历。 */
    default boolean visit(SQLExprTableSource x) {
        resolve(this, x);
        return false;
    }

    /** 处理 SQLSelectQueryBlock 节点，返回 false 的分支会停止该节点的默认子树遍历。 */
    default boolean visit(SQLSelectQueryBlock x) {
        resolve(this, x);
        return false;
    }

    /** 处理 SQLForeignKeyImpl 节点，返回 false 的分支会停止该节点的默认子树遍历。 */
    default boolean visit(SQLForeignKeyImpl x) {
        resolve(this, x);
        return false;
    }

    /** 处理 SQLIdentifierExpr 节点时，将相应步骤交给 resolveIdent。 */
    default boolean visit(SQLIdentifierExpr x) {
        resolveIdent(this, x);
        return true;
    }

    /** 处理 SQLPropertyExpr 节点，返回 false 的分支会停止该节点的默认子树遍历。 */
    default boolean visit(SQLPropertyExpr x) {
        resolve(this, x);
        return false;
    }

    /** 处理 SQLBinaryOpExpr 节点，返回 false 的分支会停止该节点的默认子树遍历。 */
    default boolean visit(SQLBinaryOpExpr x) {
        resolve(this, x);
        return false;
    }

    /** 处理 SQLAllColumnExpr 节点，返回 false 的分支会停止该节点的默认子树遍历。 */
    default boolean visit(SQLAllColumnExpr x) {
        resolve(this, x);
        return false;
    }

    /** 处理 SQLCreateTableStatement 节点，返回 false 的分支会停止该节点的默认子树遍历。 */
    default boolean visit(SQLCreateTableStatement x) {
        resolve(this, x);
        return false;
    }

    /** 处理 SQLUpdateStatement 节点，返回 false 的分支会停止该节点的默认子树遍历。 */
    default boolean visit(SQLUpdateStatement x) {
        resolve(this, x);
        return false;
    }

    /** 处理 SQLDeleteStatement 节点，返回 false 的分支会停止该节点的默认子树遍历。 */
    default boolean visit(SQLDeleteStatement x) {
        resolve(this, x);
        return false;
    }

    /** 处理 SQLAlterTableStatement 节点，返回 false 的分支会停止该节点的默认子树遍历。 */
    default boolean visit(SQLAlterTableStatement x) {
        resolve(this, x);
        return false;
    }

    /** 处理 SQLInsertStatement 节点，返回 false 的分支会停止该节点的默认子树遍历。 */
    default boolean visit(SQLInsertStatement x) {
        resolve(this, x);
        return false;
    }

    /** 处理 SQLParameter 节点，返回 false 的分支会停止该节点的默认子树遍历。 */
    default boolean visit(SQLParameter x) {
        resolve(this, x);
        return false;
    }

    /** 处理 SQLDeclareItem 节点，返回 false 的分支会停止该节点的默认子树遍历。 */
    default boolean visit(SQLDeclareItem x) {
        resolve(this, x);
        return false;
    }

    /** 处理 SQLOver 节点，返回 false 的分支会停止该节点的默认子树遍历。 */
    default boolean visit(SQLOver x) {
        resolve(this, x);
        return false;
    }

    /** 处理 SQLMethodInvokeExpr 节点，返回 false 的分支会停止该节点的默认子树遍历。 */
    default boolean visit(SQLMethodInvokeExpr x) {
        resolve(this, x);
        return false;
    }

    /** 处理 SQLUnionQuery 节点时，将相应步骤交给 resolveUnion。 */
    default boolean visit(SQLUnionQuery x) {
        resolveUnion(this, x);
        return false;
    }

    /** 处理 SQLMergeStatement 节点，返回 false 的分支会停止该节点的默认子树遍历。 */
    default boolean visit(SQLMergeStatement x) {
        resolve(this, x);
        return false;
    }

    /** 处理 SQLCreateProcedureStatement 节点，返回 false 的分支会停止该节点的默认子树遍历。 */
    default boolean visit(SQLCreateProcedureStatement x) {
        resolve(this, x);
        return false;
    }

    /** 处理 SQLBlockStatement 节点，返回 false 的分支会停止该节点的默认子树遍历。 */
    default boolean visit(SQLBlockStatement x) {
        resolve(this, x);
        return false;
    }

    /** 处理 SQLReplaceStatement 节点，返回 false 的分支会停止该节点的默认子树遍历。 */
    default boolean visit(SQLReplaceStatement x) {
        resolve(this, x);
        return false;
    }

    /** 访问 SQLCastExpr 时读取表达式，由此处理该语法分支。 */
    default boolean visit(SQLCastExpr x) {
        x.getExpr()
                .accept(this);
        return true;
    }

    /** 处理 SQLFetchStatement 节点，返回 false 的分支会停止该节点的默认子树遍历。 */
    default boolean visit(SQLFetchStatement x) {
        resolve(this, x);
        return false;
    }
}
