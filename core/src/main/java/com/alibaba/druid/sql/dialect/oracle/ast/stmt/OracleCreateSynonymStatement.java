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
package com.alibaba.druid.sql.dialect.oracle.ast.stmt;

import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.statement.SQLCreateStatement;
import com.alibaba.druid.sql.dialect.oracle.visitor.OracleASTVisitor;

/** oracle 方言的 CREATE SYNONYM 语句节点，保存 orReplace、名称节点、isPublic 等。 */
public class OracleCreateSynonymStatement extends OracleStatementImpl implements SQLCreateStatement {
    private boolean orReplace;
    private SQLName name;
    private boolean isPublic;
    private SQLName object;

    /** 将当前 OracleCreateSynonymStatement 交给 OracleASTVisitor。访问器要求继续时，依次访问名称节点、object。 */
    @Override
    public void accept0(OracleASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, name);
            acceptChild(visitor, object);
        }
    }

    /** 读取 OracleCreateSynonymStatement 上保存的 isPublic 标志。 */
    public boolean isPublic() {
        return isPublic;
    }

    /** 将 isPublic 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setPublic(boolean value) {
        isPublic = value;
    }

    /** 取得名称节点对应的 SQLName 子结构。 */
    public SQLName getName() {
        return name;
    }

    /** 设置名称节点，并把传入子节点的父引用指向当前 OracleCreateSynonymStatement，使其能回溯所属语法结构。 */
    public void setName(SQLName name) {
        if (name != null) {
            name.setParent(this);
        }
        this.name = name;
    }

    /** 取得 object 对应的 SQLName 子结构。 */
    public SQLName getObject() {
        return object;
    }

    /** 设置 object，并把传入子节点的父引用指向当前 OracleCreateSynonymStatement，使其能回溯所属语法结构。 */
    public void setObject(SQLName object) {
        if (object != null) {
            object.setParent(this);
        }
        this.object = object;
    }

    /** 读取 OracleCreateSynonymStatement 上保存的 orReplace 标志。 */
    public boolean isOrReplace() {
        return orReplace;
    }

    /** 将 orReplace 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setOrReplace(boolean orReplace) {
        this.orReplace = orReplace;
    }
}
