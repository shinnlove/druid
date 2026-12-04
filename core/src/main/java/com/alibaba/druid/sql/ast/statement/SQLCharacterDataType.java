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
package com.alibaba.druid.sql.ast.statement;

import com.alibaba.druid.sql.SQLUtils;
import com.alibaba.druid.sql.ast.SQLCommentHint;
import com.alibaba.druid.sql.ast.SQLDataTypeImpl;
import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.expr.SQLIntegerExpr;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;
import com.alibaba.druid.util.FnvHash;

import java.sql.Types;
import java.util.List;

/** 通用 SQL 的 CHARACTER DATA TYPE 语法节点，保存 charSetName、排序规则、charType 等。 */
public class SQLCharacterDataType extends SQLDataTypeImpl {
    private String charSetName;
    private String collate;

    private String charType;
    private boolean hasBinary;

    public List<SQLCommentHint> hints;

    public static final String CHAR_TYPE_BYTE = "BYTE";
    public static final String CHAR_TYPE_CHAR = "CHAR";

    /** 通过父类构造入口传递 name。 */
    public SQLCharacterDataType(String name) {
        super(name);
    }

    /** 通过父类构造入口传递 name, precision。 */
    public SQLCharacterDataType(String name, int precision) {
        super(name, precision);
    }

    /** 读取 SQLCharacterDataType 保存的 charSetName 字符串。 */
    public String getCharSetName() {
        return charSetName;
    }

    /** 将 charSetName 文本保存在当前语法节点上，供访问该节点时读取。 */
    public void setCharSetName(String charSetName) {
        this.charSetName = charSetName;
    }

    /** 读取 SQLCharacterDataType 上保存的 hasBinary 标志。 */
    public boolean isHasBinary() {
        return hasBinary;
    }

    /** 将 hasBinary 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setHasBinary(boolean hasBinary) {
        this.hasBinary = hasBinary;
    }

    /** 读取排序规则，结果来自当前对象的 collate 字段。 */
    public String getCollate() {
        return collate;
    }

    /** 更新排序规则，后续读取使用当前字段 collate。 */
    public void setCollate(String collate) {
        this.collate = collate;
    }

    /** 读取 SQLCharacterDataType 保存的 charType 字符串。 */
    public String getCharType() {
        return charType;
    }

    /** 将 charType 文本保存在当前语法节点上，供访问该节点时读取。 */
    public void setCharType(String charType) {
        this.charType = charType;
    }

    /** 返回对象持有的 hints 集合，调用方取得的是同一个容器引用。 */
    public List<SQLCommentHint> getHints() {
        return hints;
    }

    /** 更新提示列表，后续读取使用当前字段 hints。 */
    public void setHints(List<SQLCommentHint> hints) {
        this.hints = hints;
    }

    /** 根据运行时类型分别处理 SQLIntegerExpr，对应分支可在此方法中定位。 */
    public int getLength() {
        if (this.arguments.size() == 1) {
            SQLExpr arg = this.arguments.get(0);
            if (arg instanceof SQLIntegerExpr) {
                return ((SQLIntegerExpr) arg).getNumber().intValue();
            }
        }

        return -1;
    }

    /** 将当前 SQLCharacterDataType 交给 SQLASTVisitor，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            for (int i = 0; i < arguments.size(); i++) {
                SQLExpr arg = arguments.get(i);
                if (arg != null) {
                    arg.accept(visitor);
                }
            }
        }

        visitor.endVisit(this);
    }

    /** 新建 SQLCharacterDataType，交给 cloneTo 复制节点内容后返回。 */
    public SQLCharacterDataType clone() {
        SQLCharacterDataType x = new SQLCharacterDataType(getName());

        super.cloneTo(x);

        x.charSetName = charSetName;
        x.collate = collate;
        x.charType = charType;
        x.hasBinary = hasBinary;

        return x;
    }

    /** 由 SQLUtils.toSQLString 完成返回值计算。 */
    @Override
    public String toString() {
        return SQLUtils.toSQLString(this);
    }

    public int jdbcType() {
        long nameNash = nameHashCode64();

        if (nameNash == FnvHash.Constants.NCHAR) {
            return Types.NCHAR;
        }

        if (nameNash == FnvHash.Constants.CHAR || nameNash == FnvHash.Constants.JSON) {
            return Types.CHAR;
        }

        if (nameNash == FnvHash.Constants.VARCHAR
                || nameNash == FnvHash.Constants.VARCHAR2
                || nameNash == FnvHash.Constants.STRING) {
            return Types.VARCHAR;
        }

        if (nameNash == FnvHash.Constants.NVARCHAR || nameNash == FnvHash.Constants.NVARCHAR2) {
            return Types.NVARCHAR;
        }

        return Types.OTHER;
    }
}
