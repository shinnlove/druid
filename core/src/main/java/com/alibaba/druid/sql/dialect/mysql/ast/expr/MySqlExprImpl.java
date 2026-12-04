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
package com.alibaba.druid.sql.dialect.mysql.ast.expr;

import com.alibaba.druid.sql.ast.SQLCommentHint;
import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.dialect.mysql.ast.MySqlObjectImpl;

/** mysql 方言的 EXPR 表达式节点，保存提示元素。 */
public abstract class MySqlExprImpl extends MySqlObjectImpl implements SQLExpr {
    protected SQLCommentHint hint;

    /** 此实现没有提供该操作，调用 clone 会抛出 UnsupportedOperationException。 */
    public SQLExpr clone() {
        throw new UnsupportedOperationException();
    }

    /** 取得提示元素对应的 SQLCommentHint 子结构。 */
    public SQLCommentHint getHint() {
        return hint;
    }

    /** 把传入的 SQLCommentHint 直接保存为提示元素。 */
    public void setHint(SQLCommentHint hint) {
        this.hint = hint;
    }
}
