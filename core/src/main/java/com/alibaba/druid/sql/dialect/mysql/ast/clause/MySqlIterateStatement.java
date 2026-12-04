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
package com.alibaba.druid.sql.dialect.mysql.ast.clause;

import com.alibaba.druid.sql.dialect.mysql.ast.statement.MySqlStatementImpl;
import com.alibaba.druid.sql.dialect.mysql.visitor.MySqlASTVisitor;

/**
 * mysql 方言的 ITERATE 语句节点，保存 labelName。
 *
 * @author zz [455910092@qq.com]
 */
public class MySqlIterateStatement extends MySqlStatementImpl {
    private String labelName;

    /** 将当前 MySqlIterateStatement 交给 MySqlASTVisitor，最后回调 endVisit。 */
    @Override
    public void accept0(MySqlASTVisitor visitor) {
        visitor.visit(this);
        visitor.endVisit(this);
    }

    /** 读取 MySqlIterateStatement 保存的 labelName 字符串。 */
    public String getLabelName() {
        return labelName;
    }

    /** 将 labelName 文本保存在当前语法节点上，供访问该节点时读取。 */
    public void setLabelName(String labelName) {
        this.labelName = labelName;
    }

}
