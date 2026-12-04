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

import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.statement.SQLAlterDatabaseItem;
import com.alibaba.druid.sql.dialect.mysql.ast.MySqlObjectImpl;
import com.alibaba.druid.sql.dialect.mysql.visitor.MySqlASTVisitor;

/** mysql 方言的 ALTER DATABASE KILL JOB 语法节点，保存 jobType、jobId。 */
public class MySqlAlterDatabaseKillJob extends MySqlObjectImpl implements SQLAlterDatabaseItem {
    private SQLName jobType;
    private SQLName jobId;

    /** 将当前 MySqlAlterDatabaseKillJob 交给 MySqlASTVisitor。访问器要求继续时，依次访问 jobType、jobId，最后回调 endVisit。 */
    @Override
    public void accept0(MySqlASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, jobType);
            acceptChild(visitor, jobId);
        }
        visitor.endVisit(this);
    }

    /** 取得 jobType 对应的 SQLName 子结构。 */
    public SQLName getJobType() {
        return jobType;
    }

    /** 把传入的 SQLName 直接保存为 jobType。 */
    public void setJobType(SQLName jobType) {
        this.jobType = jobType;
    }

    /** 取得 jobId 对应的 SQLName 子结构。 */
    public SQLName getJobId() {
        return jobId;
    }

    /** 把传入的 SQLName 直接保存为 jobId。 */
    public void setJobId(SQLName jobId) {
        this.jobId = jobId;
    }
}
