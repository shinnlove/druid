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
import com.alibaba.druid.sql.ast.expr.SQLIntegerExpr;
import com.alibaba.druid.sql.ast.statement.SQLExprTableSource;
import com.alibaba.druid.sql.dialect.mysql.visitor.MySqlASTVisitor;

import java.util.ArrayList;
import java.util.List;

/**
 * mysql 方言的 FLUSH 语句节点，保存 noWriteToBinlog、local、tables 等。
 *
 * Created by wenshao on 16/08/2017.
 */
public class MySqlFlushStatement extends MySqlStatementImpl {
    private boolean noWriteToBinlog;
    private boolean local;

    private final List<SQLExprTableSource> tables = new ArrayList<SQLExprTableSource>();

    private boolean withReadLock;
    private boolean forExport;

    private boolean binaryLogs;
    private boolean desKeyFile;
    private boolean engineLogs;
    private boolean errorLogs;
    private boolean generalLogs;
    private boolean hots;
    private boolean logs;
    private boolean master;
    private boolean privileges;
    private boolean optimizerCosts;
    private boolean queryCache;
    private boolean relayLogs;
    private SQLExpr relayLogsForChannel;
    private boolean slowLogs;
    private boolean status;
    private boolean userResources;
    private boolean tableOption;
    private SQLIntegerExpr version; // for ads

    /** 读取 MySqlFlushStatement 上保存的 noWriteToBinlog 标志。 */
    public boolean isNoWriteToBinlog() {
        return noWriteToBinlog;
    }

    /** 将 noWriteToBinlog 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setNoWriteToBinlog(boolean noWriteToBinlog) {
        this.noWriteToBinlog = noWriteToBinlog;
    }

    /** 读取 MySqlFlushStatement 上保存的 local 标志。 */
    public boolean isLocal() {
        return local;
    }

    /** 将 local 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setLocal(boolean local) {
        this.local = local;
    }

    /** 返回对象持有的 tables 集合，调用方取得的是同一个容器引用。 */
    public List<SQLExprTableSource> getTables() {
        return tables;
    }

    /** 读取 MySqlFlushStatement 上保存的 withReadLock 标志。 */
    public boolean isWithReadLock() {
        return withReadLock;
    }

    /** 将 withReadLock 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setWithReadLock(boolean withReadLock) {
        this.withReadLock = withReadLock;
    }

    /** 读取 MySqlFlushStatement 上保存的 forExport 标志。 */
    public boolean isForExport() {
        return forExport;
    }

    /** 将 forExport 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setForExport(boolean forExport) {
        this.forExport = forExport;
    }

    /** 读取 MySqlFlushStatement 上保存的 binaryLogs 标志。 */
    public boolean isBinaryLogs() {
        return binaryLogs;
    }

    /** 将 binaryLogs 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setBinaryLogs(boolean binaryLogs) {
        this.binaryLogs = binaryLogs;
    }

    /** 读取 MySqlFlushStatement 上保存的 desKeyFile 标志。 */
    public boolean isDesKeyFile() {
        return desKeyFile;
    }

    /** 将 desKeyFile 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setDesKeyFile(boolean desKeyFile) {
        this.desKeyFile = desKeyFile;
    }

    /** 读取 MySqlFlushStatement 上保存的 engineLogs 标志。 */
    public boolean isEngineLogs() {
        return engineLogs;
    }

    /** 将 engineLogs 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setEngineLogs(boolean engineLogs) {
        this.engineLogs = engineLogs;
    }

    /** 读取 MySqlFlushStatement 上保存的 generalLogs 标志。 */
    public boolean isGeneralLogs() {
        return generalLogs;
    }

    /** 将 generalLogs 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setGeneralLogs(boolean generalLogs) {
        this.generalLogs = generalLogs;
    }

    /** 读取 MySqlFlushStatement 上保存的 hots 标志。 */
    public boolean isHots() {
        return hots;
    }

    /** 将 hots 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setHots(boolean hots) {
        this.hots = hots;
    }

    /** 读取 MySqlFlushStatement 上保存的 logs 标志。 */
    public boolean isLogs() {
        return logs;
    }

    /** 将 logs 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setLogs(boolean logs) {
        this.logs = logs;
    }

    /** 读取 MySqlFlushStatement 上保存的 privileges 标志。 */
    public boolean isPrivileges() {
        return privileges;
    }

    /** 将 privileges 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setPrivileges(boolean privileges) {
        this.privileges = privileges;
    }

    /** 读取 MySqlFlushStatement 上保存的 optimizerCosts 标志。 */
    public boolean isOptimizerCosts() {
        return optimizerCosts;
    }

    /** 将 optimizerCosts 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setOptimizerCosts(boolean optimizerCosts) {
        this.optimizerCosts = optimizerCosts;
    }

    /** 读取 MySqlFlushStatement 上保存的 queryCache 标志。 */
    public boolean isQueryCache() {
        return queryCache;
    }

    /** 将 queryCache 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setQueryCache(boolean queryCache) {
        this.queryCache = queryCache;
    }

    /** 读取 MySqlFlushStatement 上保存的 relayLogs 标志。 */
    public boolean isRelayLogs() {
        return relayLogs;
    }

    /** 将 relayLogs 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setRelayLogs(boolean relayLogs) {
        this.relayLogs = relayLogs;
    }

    /** 取得 relayLogsForChannel 对应的 SQLExpr 子结构。 */
    public SQLExpr getRelayLogsForChannel() {
        return relayLogsForChannel;
    }

    /** 把传入的 SQLExpr 直接保存为 relayLogsForChannel。 */
    public void setRelayLogsForChannel(SQLExpr relayLogsForChannel) {
        this.relayLogsForChannel = relayLogsForChannel;
    }

    /** 读取 MySqlFlushStatement 上保存的 slowLogs 标志。 */
    public boolean isSlowLogs() {
        return slowLogs;
    }

    /** 将 slowLogs 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setSlowLogs(boolean showLogs) {
        this.slowLogs = showLogs;
    }

    /** 读取 MySqlFlushStatement 上保存的 status 标志。 */
    public boolean isStatus() {
        return status;
    }

    /** 将 status 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setStatus(boolean status) {
        this.status = status;
    }

    /** 读取 MySqlFlushStatement 上保存的 userResources 标志。 */
    public boolean isUserResources() {
        return userResources;
    }

    /** 将 userResources 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setUserResources(boolean userResources) {
        this.userResources = userResources;
    }

    /** 读取 MySqlFlushStatement 上保存的 errorLogs 标志。 */
    public boolean isErrorLogs() {
        return errorLogs;
    }

    /** 将 errorLogs 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setErrorLogs(boolean errorLogs) {
        this.errorLogs = errorLogs;
    }

    /** 读取 MySqlFlushStatement 上保存的 tableOption 标志。 */
    public boolean isTableOption() {
        return tableOption;
    }

    /** 将 tableOption 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setTableOption(boolean tableOption) {
        this.tableOption = tableOption;
    }

    /** 将当前 MySqlFlushStatement 交给 MySqlASTVisitor。访问器要求继续时，依次访问 tables、relayLogsForChannel，最后回调 endVisit。 */
    public void accept0(MySqlASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, tables);
            acceptChild(visitor, relayLogsForChannel);
        }
        visitor.endVisit(this);
    }

    public void addTable(SQLName name) {
        if (name == null) {
            return;
        }
        this.addTable(new SQLExprTableSource(name));
    }

    /** 追加表节点，并把传入子节点的父引用指向当前 MySqlFlushStatement，使其能回溯所属语法结构。 */
    public void addTable(SQLExprTableSource table) {
        if (table == null) {
            return;
        }
        table.setParent(this);
        this.tables.add(table);
    }

    /** 取得 version 对应的 SQLIntegerExpr 子结构。 */
    public SQLIntegerExpr getVersion() {
        return version;
    }

    /** 把传入的 SQLIntegerExpr 直接保存为 version。 */
    public void setVersion(SQLIntegerExpr version) {
        this.version = version;
    }

    /** 读取 MySqlFlushStatement 上保存的 master 标志。 */
    public boolean isMaster() {
        return master;
    }

    /** 将 master 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setMaster(boolean master) {
        this.master = master;
    }
}
