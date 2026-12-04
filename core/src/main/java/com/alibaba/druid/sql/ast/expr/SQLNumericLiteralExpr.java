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
package com.alibaba.druid.sql.ast.expr;

import com.alibaba.druid.sql.ast.SQLDataType;

import java.util.Collections;
import java.util.List;

/** 通用 SQL 的 NUMERIC LITERAL 表达式节点。 */
public abstract class SQLNumericLiteralExpr extends SQLTypeExpr {
    /** 通过父类构造入口传递 sqlDataType。 */
    public SQLNumericLiteralExpr(SQLDataType sqlDataType) {
        super(sqlDataType);
    }

    public abstract Number getNumber();

    public abstract void setNumber(Number number);

    public abstract SQLNumericLiteralExpr clone();

    /** 由 Collections.emptyList 完成返回值计算。 */
    @Override
    public List getChildren() {
        return Collections.emptyList();
    }
}
