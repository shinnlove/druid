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

import com.alibaba.druid.sql.dialect.oracle.ast.OracleSQLObjectImpl;
import com.alibaba.druid.sql.dialect.oracle.visitor.OracleASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** oracle 方言的 ALTER TABLESPACE ADD DATA FILE 语法节点，保存 files。 */
public class OracleAlterTablespaceAddDataFile extends OracleSQLObjectImpl implements OracleAlterTablespaceItem {
    private List<OracleFileSpecification> files = new ArrayList<OracleFileSpecification>();

    /** 将当前 OracleAlterTablespaceAddDataFile 交给 OracleASTVisitor。访问器要求继续时，依次访问 files，最后回调 endVisit。 */
    @Override
    public void accept0(OracleASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, files);
        }
        visitor.endVisit(this);
    }

    /** 返回对象持有的 files 集合，调用方取得的是同一个容器引用。 */
    public List<OracleFileSpecification> getFiles() {
        return files;
    }

    /** 将 files 切换为传入的集合引用，元素沿用调用方传入的实例。 */
    public void setFiles(List<OracleFileSpecification> files) {
        this.files = files;
    }

}
