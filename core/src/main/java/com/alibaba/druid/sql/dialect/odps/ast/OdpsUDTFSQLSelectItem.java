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

import com.alibaba.druid.sql.ast.statement.SQLSelectItem;
import com.alibaba.druid.sql.dialect.odps.visitor.OdpsASTVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;

/** odps 方言的 UDTFSQL SELECT ITEM 语法节点。 */
public class OdpsUDTFSQLSelectItem extends SQLSelectItem implements OdpsObject {
    public OdpsUDTFSQLSelectItem() {
        super.aliasList = new ArrayList<String>();
    }

    /** 此实现没有提供该操作，调用 setAlias 会抛出 UnsupportedOperationException。 */
    public void setAlias(String alias) {
        throw new UnsupportedOperationException();
    }

    /** 将通用访问器分派到 OdpsASTVisitor 的重载，具体方言节点从该入口继续遍历。 */
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor instanceof OdpsASTVisitor) {
            accept0((OdpsASTVisitor) visitor);
        } else {
            super.accept0(visitor);
        }
    }

    /** 将当前 OdpsUDTFSQLSelectItem 交给 OdpsASTVisitor。访问器要求继续时，依次访问表达式，最后回调 endVisit。 */
    public void accept0(OdpsASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, this.expr);
        }
        visitor.endVisit(this);
    }

}
