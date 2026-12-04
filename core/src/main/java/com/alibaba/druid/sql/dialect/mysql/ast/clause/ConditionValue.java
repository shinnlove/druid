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

/**
 * mysql 方言的 CONDITION VALUE 语法节点，保存类型标记、值。
 *
 * @author zhujun [455910092@qq.com]
 * 2016-04-16
 */
public class ConditionValue {
    // type for condition   SQLSTATE | SELF | SYSTEM | mysql_error_code
    private ConditionType type;

    //value for condition  condition_name | sqlstate | SQLWARNING | NOT FOUND | SQLEXCEPTION | mysql_error_code
    private String value;

    /** 读取类型标记，结果来自当前对象的 type 字段。 */
    public ConditionType getType() {
        return type;
    }

    /** 更新类型标记，后续读取使用当前字段 type。 */
    public void setType(ConditionType type) {
        this.type = type;
    }

    /** 读取值，结果来自当前对象的 value 字段。 */
    public String getValue() {
        return value;
    }

    /** 更新值，后续读取使用当前字段 value。 */
    public void setValue(String value) {
        this.value = value;
    }

    /** 列举 mysql 方言节点的 ConditionType 取值，包括 SQLSTATE、SELF、SYSTEM 等。 */
    public enum ConditionType {
        SQLSTATE,
        SELF,
        SYSTEM,
        MYSQL_ERROR_CODE
    }

}
