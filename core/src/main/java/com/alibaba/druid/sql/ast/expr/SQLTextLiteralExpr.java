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

import com.alibaba.druid.sql.ast.SQLExprImpl;

import java.util.Collections;
import java.util.List;

/** 通用 SQL 的 TEXT LITERAL 表达式节点，保存文本。 */
public abstract class SQLTextLiteralExpr extends SQLExprImpl implements SQLLiteralExpr {
    protected String text;

    public SQLTextLiteralExpr() {
    }

    /** 初始化 SQLTextLiteralExpr，保存文本。 */
    public SQLTextLiteralExpr(String text) {
        this.text = text;
    }

    /** 读取文本，结果来自当前对象的 text 字段。 */
    public String getText() {
        return this.text;
    }

    /** 更新文本，后续读取使用当前字段 text。 */
    public void setText(String text) {
        this.text = text;
    }

    /** 按文本组合哈希值，供基于哈希的集合使用。 */
    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((text == null) ? 0 : text.hashCode());
        return result;
    }

    /** 比较节点时使用文本。 */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null) {
            return false;
        }
        if (getClass() != obj.getClass()) {
            return false;
        }
        SQLTextLiteralExpr other = (SQLTextLiteralExpr) obj;
        if (text == null) {
            if (other.text != null) {
                return false;
            }
        } else if (!text.equals(other.text)) {
            return false;
        }
        return true;
    }

    public abstract SQLTextLiteralExpr clone();

    /** 由 Collections.emptyList 完成返回值计算。 */
    @Override
    public List getChildren() {
        return Collections.emptyList();
    }
}
