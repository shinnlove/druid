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
package com.alibaba.druid.sql.dialect.odps.ast;

import com.alibaba.druid.sql.dialect.odps.visitor.OdpsASTVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** odps 方言的 COPY STMT 语法节点，保存实参列表。 */
public class OdpsCopyStmt extends OdpsStatementImpl {
    private String arguments;

    /** 将通用访问器分派到 OdpsASTVisitor 的重载，具体方言节点从该入口继续遍历。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        accept0((OdpsASTVisitor) visitor);
    }

    /** 将当前 OdpsCopyStmt 交给 OdpsASTVisitor，最后回调 endVisit。 */
    public void accept0(OdpsASTVisitor visitor) {
        visitor.visit(this);
        visitor.endVisit(this);
    }

    /** 读取实参列表，结果来自当前对象的 arguments 字段。 */
    public String getArguments() {
        return arguments;
    }

    /** 更新实参列表，后续读取使用当前字段 arguments。 */
    public void setArguments(String arguments) {
        this.arguments = arguments;
    }
}
