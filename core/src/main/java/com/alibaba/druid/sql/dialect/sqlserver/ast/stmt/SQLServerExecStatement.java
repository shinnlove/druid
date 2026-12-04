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
package com.alibaba.druid.sql.dialect.sqlserver.ast.stmt;

import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.dialect.sqlserver.ast.SQLServerObjectImpl;
import com.alibaba.druid.sql.dialect.sqlserver.ast.SQLServerStatement;
import com.alibaba.druid.sql.dialect.sqlserver.ast.SQLServerStatementImpl;
import com.alibaba.druid.sql.dialect.sqlserver.visitor.SQLServerASTVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** sqlserver 方言的 SERVER EXEC 语句节点，保存 returnStatus、moduleName、参数列表等。 */
public class SQLServerExecStatement extends SQLServerStatementImpl implements SQLServerStatement {
    private SQLName returnStatus;
    private SQLName moduleName;
    private List<SQLServerParameter> parameters = new ArrayList<SQLServerParameter>();
    private boolean recompile;

    /** 读取 SQLServerExecStatement 上保存的 recompile 标志。 */
    public boolean isRecompile() {
        return recompile;
    }

    /** 将 recompile 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setRecompile(boolean recompile) {
        this.recompile = recompile;
    }

    /** 取得 moduleName 对应的 SQLName 子结构。 */
    public SQLName getModuleName() {
        return moduleName;
    }

    /** 把传入的 SQLName 直接保存为 moduleName。 */
    public void setModuleName(SQLName moduleName) {
        this.moduleName = moduleName;
    }

    /** 返回对象持有的 parameters 集合，调用方取得的是同一个容器引用。 */
    public List<SQLServerParameter> getParameters() {
        return parameters;
    }

    /** 将当前 SQLServerExecStatement 交给 SQLServerASTVisitor。访问器要求继续时，依次访问 returnStatus、moduleName、参数列表，最后回调 endVisit。 */
    public void accept0(SQLServerASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, this.returnStatus);
            acceptChild(visitor, this.moduleName);
            acceptChild(visitor, this.parameters);
        }
        visitor.endVisit(this);
    }

    /** 取得 returnStatus 对应的 SQLName 子结构。 */
    public SQLName getReturnStatus() {
        return returnStatus;
    }

    /** 把传入的 SQLName 直接保存为 returnStatus。 */
    public void setReturnStatus(SQLName returnStatus) {
        this.returnStatus = returnStatus;
    }

    /**
     * sqlserver 方言的 SERVER PARAMETER 语法节点，保存表达式、类型标记。
     *
     * @author zz [455910092@qq.com]
     */
    public static class SQLServerParameter extends SQLServerObjectImpl {
        private SQLExpr expr;
        //sql server 支持参数只有input 和 output 两种
        private boolean type;

        /** 取得表达式对应的 SQLExpr 子结构。 */
        public SQLExpr getExpr() {
            return expr;
        }

        /** 把传入的 SQLExpr 直接保存为表达式。 */
        public void setExpr(SQLExpr expr) {
            this.expr = expr;
        }

        /** 读取类型标记，结果来自当前对象的 type 字段。 */
        public boolean getType() {
            return type;
        }

        /** 更新类型标记，后续读取使用当前字段 type。 */
        public void setType(boolean type) {
            this.type = type;
        }

        /** 根据运行时类型分别处理 SQLServerASTVisitor，对应分支可在此方法中定位。 */
        @Override
        public void accept0(SQLASTVisitor v) {
            if (v instanceof SQLServerASTVisitor) {
                ((SQLServerASTVisitor) v).visit(this);
            }
        }

        /** 将当前 SQLServerParameter 交给 SQLServerASTVisitor。访问器要求继续时，依次访问表达式，最后回调 endVisit。 */
        @Override
        public void accept0(SQLServerASTVisitor visitor) {
            if (visitor.visit(this)) {
                acceptChild(visitor, expr);
            }
            visitor.endVisit(this);

        }
    }
}
