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
package com.alibaba.druid.sql.dialect.oracle.ast.expr;

import com.alibaba.druid.sql.SQLUtils;
import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLObject;
import com.alibaba.druid.sql.dialect.oracle.ast.OracleSQLObjectImpl;
import com.alibaba.druid.sql.dialect.oracle.visitor.OracleASTVisitor;

import java.util.Collections;
import java.util.List;

/** oracle 方言的 SYSDATE 表达式节点，保存选项。 */
public class OracleSysdateExpr extends OracleSQLObjectImpl implements SQLExpr {
    private String option;

    /** 读取选项，结果来自当前对象的 option 字段。 */
    public String getOption() {
        return option;
    }

    /** 更新选项，后续读取使用当前字段 option。 */
    public void setOption(String option) {
        this.option = option;
    }

    /** 将当前 OracleSysdateExpr 交给 OracleASTVisitor，最后回调 endVisit。 */
    @Override
    public void accept0(OracleASTVisitor visitor) {
        visitor.visit(this);
        visitor.endVisit(this);
    }

    /** 构造 OracleSysdateExpr 的副本，将当前实现选择保留的内容带入返回节点。 */
    public OracleSysdateExpr clone() {
        OracleSysdateExpr x = new OracleSysdateExpr();
        x.option = option;
        return x;
    }

    /** 按当前节点支持的结构返回子项，以便遍历者逐项处理。 */
    @Override
    public List<SQLObject> getChildren() {
        return Collections.<SQLObject>emptyList();
    }

    /** 由 SQLUtils.toOracleString 完成返回值计算。 */
    public String toString() {
        return SQLUtils.toOracleString(this);
    }
}
