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
package com.alibaba.druid.sql.dialect.mysql.visitor;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.dialect.mysql.ast.expr.MySqlCharExpr;
import com.alibaba.druid.sql.visitor.SQLASTParameterizedVisitor;

import java.util.List;

/** 接收 mysql 方言语法树的节点回调。visit 的参数类型决定具体分派，跟踪单个语法节点时可直接定位到对应重载。 */
public class MySqlParameterizedVisitor extends SQLASTParameterizedVisitor implements MySqlASTVisitor {
    /** 构造时将 mysql 方言传给父类作为解析或输出上下文。 */
    public MySqlParameterizedVisitor() {
        super(DbType.mysql);
    }

    /** 构造时将 mysql 方言传给父类作为解析或输出上下文。 */
    public MySqlParameterizedVisitor(List<Object> outParameters) {
        super(DbType.mysql, outParameters);
    }

    /** 处理 MySqlCharExpr 节点，返回 false 的分支会停止该节点的默认子树遍历。 */
    @Override
    public boolean visit(MySqlCharExpr x) {
        parameterizeAndExportPara(x);
        return false;
    }

}
