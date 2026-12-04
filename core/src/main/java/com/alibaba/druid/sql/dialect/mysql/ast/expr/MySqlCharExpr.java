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

import com.alibaba.druid.sql.ast.expr.SQLCharExpr;
import com.alibaba.druid.sql.dialect.mysql.visitor.MySqlASTVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** mysql 方言的 CHAR 表达式节点，保存字符集、排序规则、类型标记等。 */
public class MySqlCharExpr extends SQLCharExpr implements MySqlExpr {
    private String charset;
    private String collate;

    private String type;
    protected boolean parenthesized;
    public MySqlCharExpr() {
    }

    /** 通过父类构造入口传递 text。 */
    public MySqlCharExpr(String text) {
        super(text);
    }

    /** 初始化 MySqlCharExpr，保存字符集。 */
    public MySqlCharExpr(String text, String charset) {
        super(text);
        this.charset = charset;
    }

    /** 初始化 MySqlCharExpr，保存字符集、排序规则。 */
    public MySqlCharExpr(String text, String charset, String collate) {
        super(text);
        this.charset = charset;
        this.collate = collate;
    }

    /** 读取字符集，结果来自当前对象的 charset 字段。 */
    public String getCharset() {
        return charset;
    }

    /** 更新字符集，后续读取使用当前字段 charset。 */
    public void setCharset(String charset) {
        this.charset = charset;
    }

    /** 读取排序规则，结果来自当前对象的 collate 字段。 */
    public String getCollate() {
        return collate;
    }

    /** 更新排序规则，后续读取使用当前字段 collate。 */
    public void setCollate(String collate) {
        this.collate = collate;
    }

    /** 读取类型标记，结果来自当前对象的 type 字段。 */
    public String getType() {
        return type;
    }

    /** 更新类型标记，后续读取使用当前字段 type。 */
    public void setType(String type) {
        this.type = type;
    }

    /** 读取 MySqlCharExpr 上保存的 parenthesized 标志。 */
    @Override
    public boolean isParenthesized() {
        return parenthesized;
    }

    /** 将 parenthesized 标志保存在当前语法节点上，供访问该节点时读取。 */
    @Override
    public void setParenthesized(boolean parenthesized) {
        this.parenthesized = parenthesized;
    }

    /** 本类 toString 会调用此方法，处理其中的 output 步骤。 */
    public void output(StringBuilder buf) {
        if (charset != null) {
            buf.append(charset);
            buf.append(' ');
        }
        if (super.text != null) {
            super.output(buf);
        }

        if (collate != null) {
            buf.append(" COLLATE ");
            buf.append(collate);
        }
    }

    /** 将通用访问器分派到 MySqlASTVisitor 的重载，具体方言节点从该入口继续遍历。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor instanceof MySqlASTVisitor) {
            accept0((MySqlASTVisitor) visitor);
        } else {
            visitor.visit(this);
            visitor.endVisit(this);
        }
    }

    /** 将当前 MySqlCharExpr 交给 MySqlASTVisitor，最后回调 endVisit。 */
    public void accept0(MySqlASTVisitor visitor) {
        visitor.visit(this);
        visitor.endVisit(this);
    }

    public String toString() {
        StringBuilder buf = new StringBuilder();
        output(buf);
        return buf.toString();
    }

    /** 构造 MySqlCharExpr 的副本，将当前实现选择保留的内容带入返回节点。 */
    public MySqlCharExpr clone() {
        MySqlCharExpr x = new MySqlCharExpr(text);
        x.collate = collate;
        x.charset = charset;
        x.type = type;

        return x;
    }
}
