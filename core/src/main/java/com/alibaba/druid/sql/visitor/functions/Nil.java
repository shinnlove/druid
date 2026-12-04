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

import com.alibaba.druid.sql.ast.expr.SQLMethodInvokeExpr;
import com.alibaba.druid.sql.visitor.SQLEvalVisitor;

/** 在表达式求值访问器中实现 NIL 函数语义。从 eval 可查看实参处理。 */
public class Nil implements Function {
    public static final Nil instance = new Nil();

    /** 为 SQL 函数 NIL 处理实参并计算结果。 */
    @Override
    public Object eval(SQLEvalVisitor visitor, SQLMethodInvokeExpr x) {
        return null;
    }

}
