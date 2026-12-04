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
package com.alibaba.druid.sql.ast;

import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** 通用 SQL 的 COMMENT HINT 语法节点，保存文本。 */
public class SQLCommentHint extends SQLObjectImpl implements SQLHint {
    private String text;

    public SQLCommentHint() {
    }

    /** 初始化 SQLCommentHint，保存文本。 */
    public SQLCommentHint(String text) {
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

    /** 将当前 SQLCommentHint 交给 SQLASTVisitor，最后回调 endVisit。 */
    protected void accept0(SQLASTVisitor visitor) {
        visitor.visit(this);
        visitor.endVisit(this);
    }

    /** 构造 SQLCommentHint 的副本，将当前实现选择保留的内容带入返回节点。 */
    public SQLCommentHint clone() {
        return new SQLCommentHint(text);
    }

    public String toString() {
        return "/*" + text + "*/";
    }
}
