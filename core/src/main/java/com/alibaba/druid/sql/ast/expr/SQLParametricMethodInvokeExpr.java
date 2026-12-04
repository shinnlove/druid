/*
 * Copyright 1999-2017 Alibaba Group Holding Ltd.
 *
 * Licensed under the Apache License, Ver[Ision 2.0 (the "License");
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
package com.alibaba.druid.sql.ast.expr;

import com.alibaba.druid.sql.ast.SQLExpr;

import java.util.ArrayList;
import java.util.List;

/** 通用 SQL 的 PARAMETRIC METHOD INVOKE 表达式节点，保存 secondArguments。 */
public class SQLParametricMethodInvokeExpr extends SQLMethodInvokeExpr {
    private static final long serialVersionUID = 1L;

    protected final List<SQLExpr> secondArguments = new ArrayList<>();

    public SQLParametricMethodInvokeExpr() {
    }

    /** 通过父类构造入口传递 methodName。 */
    public SQLParametricMethodInvokeExpr(String methodName) {
        super(methodName);
    }

    /** 通过父类构造入口传递 methodName, methodNameHashCode64。 */
    public SQLParametricMethodInvokeExpr(String methodName, long methodNameHashCode64) {
        super(methodName, methodNameHashCode64);
    }

    /** 通过父类构造入口传递 methodName, owner。 */
    public SQLParametricMethodInvokeExpr(String methodName, SQLExpr owner) {
        super(methodName, owner);
    }

    /** 通过父类构造入口传递 methodName, owner, params。 */
    public SQLParametricMethodInvokeExpr(String methodName, SQLExpr owner, SQLExpr... params) {
        super(methodName, owner, params);
    }

    /** 通过父类构造入口传递 methodName, owner, params。 */
    public SQLParametricMethodInvokeExpr(String methodName, SQLExpr owner, List<SQLExpr> params) {
        super(methodName, owner, params);
    }

    /** 新建 SQLParametricMethodInvokeExpr，交给 cloneTo 复制节点内容后返回。 */
    @Override
    public SQLParametricMethodInvokeExpr clone() {
        SQLParametricMethodInvokeExpr x = new SQLParametricMethodInvokeExpr();
        cloneTo(x);
        return x;
    }

    /** 将当前节点内容复制到目标对象，arg 使用各自的 clone 复制。 */
    @Override
    public void cloneTo(SQLMethodInvokeExpr x) {
        super.cloneTo(x);
        for (SQLExpr arg : secondArguments) {
            ((SQLParametricMethodInvokeExpr) x).addSecondArgument(arg.clone());
        }
    }

    /** 返回对象持有的 secondArguments 集合，调用方取得的是同一个容器引用。 */
    public List<SQLExpr> getSecondArguments() {
        return secondArguments;
    }

    /** 追加 secondArgument，并把传入子节点的父引用指向当前 SQLParametricMethodInvokeExpr，使其能回溯所属语法结构。 */
    public void addSecondArgument(SQLExpr arg) {
        if (arg != null) {
            arg.setParent(this);
        }
        this.secondArguments.add(arg);
    }
}
