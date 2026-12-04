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
package com.alibaba.druid.sql.ast.statement;

import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.SQLStatementImpl;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** 通用 SQL 的 CANCEL JOB 语句节点，保存 jobName、isImport。 */
public class SQLCancelJobStatement extends SQLStatementImpl {
    private SQLName jobName;
    private boolean isImport;

    /** 将当前 SQLCancelJobStatement 交给 SQLASTVisitor。访问器要求继续时，依次访问 jobName，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, this.jobName);
        }
        visitor.endVisit(this);
    }

    /** 取得 jobName 对应的 SQLName 子结构。 */
    public SQLName getJobName() {
        return jobName;
    }

    /** 把传入的 SQLName 直接保存为 jobName。 */
    public void setJobName(SQLName jobName) {
        this.jobName = jobName;
    }

    /** 读取 SQLCancelJobStatement 上保存的 isImport 标志。 */
    public boolean isImport() {
        return isImport;
    }

    /** 将 isImport 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setImport(boolean anImport) {
        isImport = anImport;
    }
}
