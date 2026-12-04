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
package com.alibaba.druid.sql.dialect.mysql.ast;

/** mysql 方言语法树中的 MySqlIndexHint 契约，用作语法节点的类型标记。 */
public interface MySqlIndexHint extends MySqlHint {
    /** 列举 mysql 方言节点的 Option 取值，包括 JOIN、ORDER_BY、GROUP_BY。 */
    public static enum Option {
        JOIN("JOIN"),
        ORDER_BY("ORDER BY"),
        GROUP_BY("GROUP BY");

        public final String name;
        public final String nameLCase;

        /** 初始化 Option，保存名称节点。 */
        Option(String name) {
            this.name = name;
            this.nameLCase = name.toLowerCase();
        }
    }
}
