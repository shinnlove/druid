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

import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.expr.SQLCharExpr;
import com.alibaba.druid.sql.ast.expr.SQLIntegerExpr;
import com.alibaba.druid.sql.ast.statement.SQLAlterStatement;
import com.alibaba.druid.sql.dialect.mysql.visitor.MySqlASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** mysql 方言的 ALTER USER 语句节点，保存 IF EXISTS 标志、alterUsers、passwordOption。 */
public class MySqlAlterUserStatement extends MySqlStatementImpl implements SQLAlterStatement {
    private boolean ifExists;

    private final List<AlterUser> alterUsers = new ArrayList<AlterUser>();

    private PasswordOption passwordOption;

    /** 将当前 MySqlAlterUserStatement 交给 MySqlASTVisitor，子节点的遍历由 acceptChild 负责，最后回调 endVisit。 */
    public void accept0(MySqlASTVisitor visitor) {
        if (visitor.visit(this)) {
            for (AlterUser alterUser : alterUsers) {
                acceptChild(visitor, alterUser.user);
            }
            if (passwordOption != null && passwordOption.getIntervalDays() != null) {
                acceptChild(visitor, passwordOption.getIntervalDays());
            }
        }
        visitor.endVisit(this);
    }

    /** 读取 IF EXISTS 标志，结果来自当前对象的 ifExists 字段。 */
    public boolean isIfExists() {
        return ifExists;
    }

    /** 更新 IF EXISTS 标志，后续读取使用当前字段 ifExists。 */
    public void setIfExists(boolean ifExists) {
        this.ifExists = ifExists;
    }

    public List<SQLExpr> getUsers() {
        List<SQLExpr> users = new ArrayList<SQLExpr>();
        for (AlterUser alterUser : alterUsers) {
            users.add(alterUser.user);
        }
        return users;
    }

    /** 返回对象持有的 alterUsers 集合，调用方取得的是同一个容器引用。 */
    public List<AlterUser> getAlterUsers() {
        return alterUsers;
    }

    /** 取得 passwordOption 的 PasswordOption 表示，供解析后的节点读取使用。 */
    public PasswordOption getPasswordOption() {
        return passwordOption;
    }

    /** 用传入的 PasswordOption 替换当前 PasswordOption 属性引用。 */
    public void setPasswordOption(PasswordOption passwordOption) {
        this.passwordOption = passwordOption;
    }

    /** mysql 方言的 AUTH OPTION 语法节点，保存 authString。 */
    public static class AuthOption {
        private SQLCharExpr authString;

        /** 取得 authString 对应的 SQLCharExpr 子结构。 */
        public SQLCharExpr getAuthString() {
            return authString;
        }

        /** 把传入的 SQLCharExpr 直接保存为 authString。 */
        public void setAuthString(SQLCharExpr authString) {
            this.authString = authString;
        }
    }

    /** mysql 方言的 ALTER USER 语法节点，保存用户标识、authOption、accountLockOption。 */
    public static class AlterUser {
        private SQLExpr user;
        private AuthOption authOption;

        private String accountLockOption;
        /** 取得用户标识对应的 SQLExpr 子结构。 */
        public SQLExpr getUser() {
            return user;
        }

        /** 把传入的 SQLExpr 直接保存为用户标识。 */
        public void setUser(SQLExpr user) {
            this.user = user;
        }

        /** 取得 authOption 的 AuthOption 表示，供解析后的节点读取使用。 */
        public AuthOption getAuthOption() {
            return authOption;
        }

        /** 用传入的 AuthOption 替换当前 AuthOption 属性引用。 */
        public void setAuthOption(AuthOption authOption) {
            this.authOption = authOption;
        }

        public String getAccountLockOption() {
            return accountLockOption;
        }

        /** 将 accountLockOption 文本保存在当前语法节点上，供访问该节点时读取。 */
        public void setAccountLockOption(String accountLockOption) {
            this.accountLockOption = accountLockOption;
        }
    }

    /** mysql 方言的 PASSWORD OPTION 语法节点，保存 expire、intervalDays。 */
    public static class PasswordOption {
        private PasswordExpire expire;
        private SQLIntegerExpr intervalDays;

        /** 取得 expire 的 PasswordExpire 表示，供解析后的节点读取使用。 */
        public PasswordExpire getExpire() {
            return expire;
        }

        /** 用传入的 PasswordExpire 替换当前 Expire 属性引用。 */
        public void setExpire(PasswordExpire expire) {
            this.expire = expire;
        }

        /** 取得 intervalDays 对应的 SQLIntegerExpr 子结构。 */
        public SQLIntegerExpr getIntervalDays() {
            return intervalDays;
        }

        /** 把传入的 SQLIntegerExpr 直接保存为 intervalDays。 */
        public void setIntervalDays(SQLIntegerExpr intervalDays) {
            this.intervalDays = intervalDays;
        }
    }

    /** 列举 mysql 方言节点的 PasswordExpire 取值，包括 PASSWORD_EXPIRE、PASSWORD_EXPIRE_DEFAULT、PASSWORD_EXPIRE_NEVER 等。 */
    public enum PasswordExpire {
        PASSWORD_EXPIRE,
        PASSWORD_EXPIRE_DEFAULT,
        PASSWORD_EXPIRE_NEVER,
        PASSWORD_EXPIRE_INTERVAL
    }
}
