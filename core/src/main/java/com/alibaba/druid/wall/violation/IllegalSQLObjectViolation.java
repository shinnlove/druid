/*
 * Copyright 1999-2018 Alibaba Group Holding Ltd.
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
package com.alibaba.druid.wall.violation;

import com.alibaba.druid.wall.Violation;

public class IllegalSQLObjectViolation implements Violation {
    private final String message;
    private final String sqlPart;
    private final int errorCode;

    /** 初始化 IllegalSQLObjectViolation，保存 errorCode、message、sqlPart。 */
    public IllegalSQLObjectViolation(int errorCode, String message, String sqlPart) {
        this.errorCode = errorCode;
        this.message = message;
        this.sqlPart = sqlPart;
    }

    /** 返回 sqlPart 字段，同一属性也由 IllegalSQLObjectViolation、toString 访问。 */
    public String getSqlPart() {
        return sqlPart;
    }

    public String toString() {
        return this.sqlPart;
    }

    /** 返回 message 字段，同一属性也由 IllegalSQLObjectViolation 访问。 */
    public String getMessage() {
        return message;
    }

    /** 返回 errorCode 字段，同一属性也由 IllegalSQLObjectViolation 访问。 */
    @Override
    public int getErrorCode() {
        return errorCode;
    }

}
