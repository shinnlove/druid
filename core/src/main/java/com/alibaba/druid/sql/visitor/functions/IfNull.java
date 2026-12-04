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
package com.alibaba.druid.sql.visitor.functions;

import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.expr.SQLMethodInvokeExpr;
import com.alibaba.druid.sql.ast.expr.SQLValuableExpr;
import com.alibaba.druid.sql.visitor.SQLEvalVisitor;

import java.util.List;

import static com.alibaba.druid.sql.visitor.SQLEvalVisitor.EVAL_ERROR;
import static com.alibaba.druid.sql.visitor.SQLEvalVisitor.EVAL_VALUE;

/** 在表达式求值访问器中实现 IF NULL 函数语义。从 eval 可查看实参处理。 */
public class IfNull implements Function {
    public static final IfNull instance = new IfNull();

    /** 为 SQL 函数 IF NULL 处理实参并计算结果，分支可见 EVAL_ERROR、EVAL_VALUE 求值标识。 */
    public Object eval(SQLEvalVisitor visitor, SQLMethodInvokeExpr x) {
        final List<SQLExpr> arguments = x.getArguments();
        if (arguments.size() != 2) {
            return EVAL_ERROR;
        }

        SQLExpr condition = arguments.get(0);
        condition.accept(visitor);

        Object itemValue = condition.getAttributes().get(EVAL_VALUE);
        if (itemValue == null) {
            SQLExpr valueExpr = arguments.get(1);
            valueExpr.accept(visitor);
            return valueExpr.getAttributes().get(EVAL_VALUE);
        } else {
            return itemValue;
        }
    }

    /** 为 SQL 函数 IF NULL 处理实参并计算结果，分支可见 EVAL_ERROR 求值标识。 */
    public Object eval(SQLMethodInvokeExpr x) {
        List<SQLExpr> arguments = x.getArguments();

        if (arguments.size() != 2) {
            return EVAL_ERROR;
        }

        SQLExpr condition = arguments.get(0);
        SQLExpr valueExpr = arguments.get(1);

        if (condition instanceof SQLValuableExpr && valueExpr instanceof SQLValuableExpr) {
            Object itemValue = ((SQLValuableExpr) condition).getValue();
            if (itemValue == null || itemValue == SQLEvalVisitor.EVAL_VALUE_NULL) {
                return ((SQLValuableExpr) valueExpr).getValue();
            } else {
                return itemValue;
            }
        }
        return EVAL_ERROR;
    }
}
