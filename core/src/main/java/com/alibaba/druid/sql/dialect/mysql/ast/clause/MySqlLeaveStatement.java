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

import com.alibaba.druid.sql.ast.SQLObject;
import com.alibaba.druid.sql.dialect.mysql.ast.statement.MySqlStatementImpl;
import com.alibaba.druid.sql.dialect.mysql.visitor.MySqlASTVisitor;

import java.util.Collections;
import java.util.List;

/**
 * mysql 方言的 LEAVE 语句节点，保存 labelName。
 *
 * @author zz [455910092@qq.com]
 */
public class MySqlLeaveStatement extends MySqlStatementImpl {
    private String labelName;

    public MySqlLeaveStatement() {
    }

    /** 初始化 MySqlLeaveStatement，保存 labelName。 */
    public MySqlLeaveStatement(String labelName) {
        this.labelName = labelName;
    }

    /** 将当前 MySqlLeaveStatement 交给 MySqlASTVisitor，最后回调 endVisit。 */
    @Override
    public void accept0(MySqlASTVisitor visitor) {
        visitor.visit(this);
        visitor.endVisit(this);
    }

    /** 返回 labelName 字段，同一属性也由 MySqlLeaveStatement 访问。 */
    public String getLabelName() {
        return labelName;
    }

    /** 更新 labelName，同一字段也在 MySqlLeaveStatement 中使用。 */
    public void setLabelName(String labelName) {
        this.labelName = labelName;
    }

    /** 按当前节点支持的结构返回子项，以便遍历者逐项处理。 */
    @Override
    public List<SQLObject> getChildren() {
        return Collections.<SQLObject>emptyList();
    }

}
