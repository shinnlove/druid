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
import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.statement.SQLCreateStatement;
import com.alibaba.druid.sql.dialect.mysql.ast.MySqlObjectImpl;
import com.alibaba.druid.sql.dialect.mysql.visitor.MySqlASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** mysql 方言的 CREATE USER 语句节点，保存 users、IF NOT EXISTS 标志。 */
public class MySqlCreateUserStatement extends MySqlStatementImpl implements SQLCreateStatement {
    private List<UserSpecification> users = new ArrayList<UserSpecification>(2);

    private boolean ifNotExists;

    /** 返回对象持有的 users 集合，调用方取得的是同一个容器引用。 */
    public List<UserSpecification> getUsers() {
        return users;
    }

    /** 读取 IF NOT EXISTS 标志，结果来自当前对象的 ifNotExists 字段。 */
    public boolean isIfNotExists() {
        return ifNotExists;
    }

    /** 更新 IF NOT EXISTS 标志，后续读取使用当前字段 ifNotExists。 */
    public void setIfNotExists(boolean ifNotExists) {
        this.ifNotExists = ifNotExists;
    }

    /** 追加用户标识，并把传入子节点的父引用指向当前 MySqlCreateUserStatement，使其能回溯所属语法结构。 */
    public void addUser(UserSpecification user) {
        if (user != null) {
            user.setParent(this);
        }
        this.users.add(user);
    }

    /** 将当前 MySqlCreateUserStatement 交给 MySqlASTVisitor。访问器要求继续时，依次访问 users，最后回调 endVisit。 */
    @Override
    public void accept0(MySqlASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, users);
        }
        visitor.endVisit(this);
    }

    /** mysql 方言的 USER SPECIFICATION 语法节点，保存用户标识、passwordHash、randomPassword 等。 */
    public static class UserSpecification extends MySqlObjectImpl {
        private SQLExpr user;
        private boolean passwordHash;
        private boolean randomPassword;
        private SQLExpr password;
        private SQLExpr authPlugin;
        private boolean pluginAs;

        /** 取得用户标识对应的 SQLExpr 子结构。 */
        public SQLExpr getUser() {
            return user;
        }

        /** 将传入配置转换为 (SQLName) user 后写入 user。 */
        public void setUser(SQLExpr user) {
            this.user = (SQLName) user;
        }

        /** 读取 UserSpecification 上保存的 randomPassword 标志。 */
        public boolean isRandomPassword() {
            return randomPassword;
        }

        /** 将 randomPassword 标志保存在当前语法节点上，供访问该节点时读取。 */
        public void setRandomPassword(boolean randomPassword) {
            this.randomPassword = randomPassword;
        }

        /** 读取 UserSpecification 上保存的 passwordHash 标志。 */
        public boolean isPasswordHash() {
            return passwordHash;
        }

        /** 将 passwordHash 标志保存在当前语法节点上，供访问该节点时读取。 */
        public void setPasswordHash(boolean passwordHash) {
            this.passwordHash = passwordHash;
        }

        /** 取得口令对应的 SQLExpr 子结构。 */
        public SQLExpr getPassword() {
            return password;
        }

        /** 把传入的 SQLExpr 直接保存为口令。 */
        public void setPassword(SQLExpr password) {
            this.password = password;
        }

        /** 取得 authPlugin 对应的 SQLExpr 子结构。 */
        public SQLExpr getAuthPlugin() {
            return authPlugin;
        }

        /** 把传入的 SQLExpr 直接保存为 authPlugin。 */
        public void setAuthPlugin(SQLExpr authPlugin) {
            this.authPlugin = authPlugin;
        }

        /** 读取 UserSpecification 上保存的 pluginAs 标志。 */
        public boolean isPluginAs() {
            return pluginAs;
        }

        /** 将 pluginAs 标志保存在当前语法节点上，供访问该节点时读取。 */
        public void setPluginAs(boolean pluginAs) {
            this.pluginAs = pluginAs;
        }

        /** 将当前 UserSpecification 交给 MySqlASTVisitor。访问器要求继续时，依次访问用户标识、口令、authPlugin，最后回调 endVisit。 */
        @Override
        public void accept0(MySqlASTVisitor visitor) {
            if (visitor.visit(this)) {
                acceptChild(visitor, user);
                acceptChild(visitor, password);
                acceptChild(visitor, authPlugin);
            }
            visitor.endVisit(this);
        }

    }
}
