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
package com.alibaba.druid.sql.dialect.mysql.ast.statement;

import com.alibaba.druid.sql.dialect.mysql.visitor.MySqlASTVisitor;

/** mysql 方言的 SHOW ENGINES 语句节点，保存存储设置。 */
public class MySqlShowEnginesStatement extends MySqlStatementImpl implements MySqlShowStatement {
    private boolean storage;

    /** 将当前 MySqlShowEnginesStatement 交给 MySqlASTVisitor，最后回调 endVisit。 */
    public void accept0(MySqlASTVisitor visitor) {
        visitor.visit(this);
        visitor.endVisit(this);
    }

    /** 读取存储设置，结果来自当前对象的 storage 字段。 */
    public boolean isStorage() {
        return storage;
    }

    /** 更新存储设置，后续读取使用当前字段 storage。 */
    public void setStorage(boolean storage) {
        this.storage = storage;
    }

}
