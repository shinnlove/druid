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
import com.alibaba.druid.sql.visitor.SQLASTVisitor;
import com.alibaba.druid.util.HexBin;

import java.nio.charset.StandardCharsets;

/** 通用 SQL 的 HEX 表达式节点，保存 hex。 */
public class SQLHexExpr extends SQLExprImpl implements SQLLiteralExpr, SQLValuableExpr {
    private final String hex;

    /** 初始化 SQLHexExpr，保存 hex。 */
    public SQLHexExpr(String hex) {
        this.hex = hex;
    }

    /** 返回 hex 字段，同一属性也由 SQLHexExpr、output 等访问。 */
    public String getHex() {
        return hex;
    }

    public void output(StringBuilder buf) {
        if (this.hex == null || this.hex.isEmpty()) {
            // 0x must have at least one digit; an empty hex literal is written X'' (issue #5244)
            buf.append("X''");
        } else {
            buf.append("0x");
            buf.append(this.hex);
        }

        String charset = (String) getAttribute("USING");
        if (charset != null) {
            buf.append(" USING ");
            buf.append(charset);
        }
    }

    /** 将当前 SQLHexExpr 交给 SQLASTVisitor，最后回调 endVisit。 */
    protected void accept0(SQLASTVisitor visitor) {
        visitor.visit(this);
        visitor.endVisit(this);
    }

    /** 按 hex 组合哈希值，供基于哈希的集合使用。 */
    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((hex == null) ? 0 : hex.hashCode());
        return result;
    }

    /** 比较节点时使用 hex。 */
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
        SQLHexExpr other = (SQLHexExpr) obj;
        if (hex == null) {
            if (other.hex != null) {
                return false;
            }
        } else if (!hex.equals(other.hex)) {
            return false;
        }
        return true;
    }

    /** 由 HexBin.decode 完成返回值计算。 */
    public byte[] toBytes() {
        return HexBin.decode(this.hex);
    }

    /** 构造 SQLHexExpr 的副本，将当前实现选择保留的内容带入返回节点。 */
    public SQLHexExpr clone() {
        return new SQLHexExpr(hex);
    }

    public byte[] getValue() {
        return toBytes();
    }

    /** 返回 SQLCharExpr 实例，供调用方继续使用。 */
    public SQLCharExpr toCharExpr() {
        byte[] bytes = toBytes();
        if (bytes == null) {
            return null;
        }
        String str = new String(bytes, StandardCharsets.UTF_8);
        return new SQLCharExpr(str);
    }
}
