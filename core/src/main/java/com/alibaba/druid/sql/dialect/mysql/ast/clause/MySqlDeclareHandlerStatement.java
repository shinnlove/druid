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

import com.alibaba.druid.sql.ast.SQLStatement;
import com.alibaba.druid.sql.dialect.mysql.ast.statement.MySqlStatementImpl;
import com.alibaba.druid.sql.dialect.mysql.visitor.MySqlASTVisitor;

import java.util.ArrayList;
import java.util.List;

/**
 * mysql 方言的 DECLARE HANDLER 语句节点，保存 handleType、spStatement、conditionValues。
 *
 * @author zhujun [455910092@qq.com]
 */
public class MySqlDeclareHandlerStatement extends MySqlStatementImpl {
    //DECLARE handler_type HANDLER FOR condition_value[,...] sp_statement

    //handler type
    private MySqlHandlerType handleType;
    //sp statement
    private SQLStatement spStatement;

    private List<ConditionValue> conditionValues;

    public MySqlDeclareHandlerStatement() {
        conditionValues = new ArrayList<ConditionValue>();
    }

    /** 返回对象持有的 conditionValues 集合，调用方取得的是同一个容器引用。 */
    public List<ConditionValue> getConditionValues() {
        return conditionValues;
    }

    /** 将 conditionValues 切换为传入的集合引用，元素沿用调用方传入的实例。 */
    public void setConditionValues(List<ConditionValue> conditionValues) {
        this.conditionValues = conditionValues;
    }

    /** 取得 handleType 对应的 MySqlHandlerType 子结构。 */
    public MySqlHandlerType getHandleType() {
        return handleType;
    }

    /** 把传入的 MySqlHandlerType 直接保存为 handleType。 */
    public void setHandleType(MySqlHandlerType handleType) {
        this.handleType = handleType;
    }

    /** 取得 spStatement 对应的 SQLStatement 子结构。 */
    public SQLStatement getSpStatement() {
        return spStatement;
    }

    /** 把传入的 SQLStatement 直接保存为 spStatement。 */
    public void setSpStatement(SQLStatement spStatement) {
        this.spStatement = spStatement;
    }

    /** 将当前 MySqlDeclareHandlerStatement 交给 MySqlASTVisitor。访问器要求继续时，依次访问 spStatement，最后回调 endVisit。 */
    @Override
    public void accept0(MySqlASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, spStatement);
        }
        visitor.endVisit(this);
    }

}
