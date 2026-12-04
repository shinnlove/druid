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

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.ast.*;
import com.alibaba.druid.sql.ast.statement.SQLCreateIndexStatement;
import com.alibaba.druid.sql.ast.statement.SQLCreateStatement;
import com.alibaba.druid.sql.dialect.oracle.ast.OraclePartitionSingle;
import com.alibaba.druid.sql.dialect.oracle.ast.OracleSegmentAttributes;
import com.alibaba.druid.sql.dialect.oracle.visitor.OracleASTVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** oracle 方言的 CREATE INDEX 语句节点，保存 online、indexOnlyTopLevel、cluster 等。 */
public class OracleCreateIndexStatement extends SQLCreateIndexStatement implements OracleDDLStatement, OracleSegmentAttributes, SQLCreateStatement {
    private boolean online;

    private boolean indexOnlyTopLevel;
    private boolean cluster;

    private boolean noParallel;

    private SQLExpr parallel;

    private Integer pctfree;
    private Integer pctused;
    private Integer initrans;

    private Integer maxtrans;
    private Integer pctincrease;
    private Integer freeLists;
    private Boolean compress;
    private Integer compressLevel;
    private boolean compressForOltp;
    private Integer pctthreshold;

    private Boolean logging;
    private Boolean sort;
    private boolean reverse;

    protected SQLName tablespace;
    protected SQLObject storage;

    private Boolean enable;

    private boolean computeStatistics;

    /** 构造时将 oracle 方言传给父类作为解析或输出上下文。 */
    public OracleCreateIndexStatement() {
        super(DbType.oracle);
    }

    /** 取得 parallel 对应的 SQLExpr 子结构。 */
    public SQLExpr getParallel() {
        return parallel;
    }

    /** 把传入的 SQLExpr 直接保存为 parallel。 */
    public void setParallel(SQLExpr parallel) {
        this.parallel = parallel;
    }

    /** 读取 OracleCreateIndexStatement 上保存的 noParallel 标志。 */
    public boolean isNoParallel() {
        return noParallel;
    }

    /** 将 noParallel 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setNoParallel(boolean noParallel) {
        this.noParallel = noParallel;
    }

    /** 读取 OracleCreateIndexStatement 上保存的 indexOnlyTopLevel 标志。 */
    public boolean isIndexOnlyTopLevel() {
        return indexOnlyTopLevel;
    }

    /** 将 indexOnlyTopLevel 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setIndexOnlyTopLevel(boolean indexOnlyTopLevel) {
        this.indexOnlyTopLevel = indexOnlyTopLevel;
    }

    /** 读取 OracleCreateIndexStatement 上保存的 sort 标志。 */
    public Boolean getSort() {
        return sort;
    }

    /** 将 sort 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setSort(Boolean sort) {
        this.sort = sort;
    }

    /** 读取 OracleCreateIndexStatement 上保存的 reverse 标志。 */
    public boolean isReverse() {
        return reverse;
    }

    /** 将 reverse 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setReverse(boolean reverse) {
        this.reverse = reverse;
    }

    private boolean local;
    private List<SQLName> localStoreIn = new ArrayList<SQLName>();
    private List<OraclePartitionSingle> localPartitions = new ArrayList<>();

    private boolean global;
    private List<SQLPartitionBy> globalPartitions = new ArrayList<SQLPartitionBy>();

    /** 将通用访问器分派到 OracleASTVisitor 的重载，具体方言节点从该入口继续遍历。 */
    protected void accept0(SQLASTVisitor visitor) {
        accept0((OracleASTVisitor) visitor);
    }

    /** 将当前 OracleCreateIndexStatement 交给 OracleASTVisitor。访问器要求继续时，依次访问 parallel，最后回调 endVisit。 */
    @Override
    public void accept0(OracleASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, getName());
            acceptChild(visitor, getTable());
            acceptChild(visitor, getItems());
            acceptChild(visitor, getTablespace());
            acceptChild(visitor, parallel);
        }
        visitor.endVisit(this);
    }

    /** 读取 OracleCreateIndexStatement 上保存的 enable 标志。 */
    public Boolean getEnable() {
        return enable;
    }

    /** 将 enable 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setEnable(Boolean enable) {
        this.enable = enable;
    }

    /** 读取 OracleCreateIndexStatement 上保存的 computeStatistics 标志。 */
    public boolean isComputeStatistics() {
        return computeStatistics;
    }

    /** 将 computeStatistics 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setComputeStatistics(boolean computeStatistics) {
        this.computeStatistics = computeStatistics;
    }

    /** 读取 OracleCreateIndexStatement 上保存的 online 标志。 */
    public boolean isOnline() {
        return online;
    }

    /** 将 online 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setOnline(boolean online) {
        this.online = online;
    }

    /** 读取 OracleCreateIndexStatement 上保存的 cluster 标志。 */
    public boolean isCluster() {
        return cluster;
    }

    /** 将 cluster 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setCluster(boolean cluster) {
        this.cluster = cluster;
    }

    //////////////

    /** 取得 tablespace 对应的 SQLName 子结构。 */
    public SQLName getTablespace() {
        return tablespace;
    }

    /** 设置 tablespace，并把传入子节点的父引用指向当前 OracleCreateIndexStatement，使其能回溯所属语法结构。 */
    public void setTablespace(SQLName tablespace) {
        if (tablespace != null) {
            tablespace.setParent(this);
        }
        this.tablespace = tablespace;
    }

    /** 读取 OracleCreateIndexStatement 上保存的 compress 标志。 */
    public Boolean getCompress() {
        return compress;
    }

    /** 将 compress 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setCompress(Boolean compress) {
        this.compress = compress;
    }

    /** 读取 OracleCreateIndexStatement 保存的 compressLevel 数值。 */
    public Integer getCompressLevel() {
        return compressLevel;
    }

    /** 将 compressLevel 数值保存在当前语法节点上，供访问该节点时读取。 */
    public void setCompressLevel(Integer compressLevel) {
        this.compressLevel = compressLevel;
    }

    public Integer getPctthreshold() {
        return pctthreshold;
    }

    /** 将 pctthreshold 数值保存在当前语法节点上，供访问该节点时读取。 */
    public void setPctthreshold(Integer pctthreshold) {
        this.pctthreshold = pctthreshold;
    }

    public Integer getPctfree() {
        return pctfree;
    }

    /** 将 pctfree 数值保存在当前语法节点上，供访问该节点时读取。 */
    public void setPctfree(Integer ptcfree) {
        this.pctfree = ptcfree;
    }

    public Integer getPctused() {
        return pctused;
    }

    /** 将 pctused 数值保存在当前语法节点上，供访问该节点时读取。 */
    public void setPctused(Integer ptcused) {
        this.pctused = ptcused;
    }

    public Integer getInitrans() {
        return initrans;
    }

    /** 将 initrans 数值保存在当前语法节点上，供访问该节点时读取。 */
    public void setInitrans(Integer initrans) {
        this.initrans = initrans;
    }

    public Integer getMaxtrans() {
        return maxtrans;
    }

    /** 将 maxtrans 数值保存在当前语法节点上，供访问该节点时读取。 */
    public void setMaxtrans(Integer maxtrans) {
        this.maxtrans = maxtrans;
    }

    public Integer getPctincrease() {
        return pctincrease;
    }

    /** 将 pctincrease 数值保存在当前语法节点上，供访问该节点时读取。 */
    public void setPctincrease(Integer pctincrease) {
        this.pctincrease = pctincrease;
    }

    public Integer getFreeLists() {
        return freeLists;
    }

    /** 将 freeLists 数值保存在当前语法节点上，供访问该节点时读取。 */
    public void setFreeLists(Integer freeLists) {
        this.freeLists = freeLists;
    }

    /** 读取 OracleCreateIndexStatement 上保存的 logging 标志。 */
    public Boolean getLogging() {
        return logging;
    }

    /** 将 logging 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setLogging(Boolean logging) {
        this.logging = logging;
    }

    /** 取得存储设置对应的 SQLObject 子结构。 */
    public SQLObject getStorage() {
        return storage;
    }

    /** 把传入的 SQLObject 直接保存为存储设置。 */
    public void setStorage(SQLObject storage) {
        this.storage = storage;
    }

    /** 读取 OracleCreateIndexStatement 上保存的 compressForOltp 标志。 */
    public boolean isCompressForOltp() {
        return compressForOltp;
    }

    /** 将 compressForOltp 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setCompressForOltp(boolean compressForOltp) {
        this.compressForOltp = compressForOltp;
    }

    /** 返回对象持有的 localPartitions 集合，调用方取得的是同一个容器引用。 */
    public List<OraclePartitionSingle> getLocalPartitions() {
        return localPartitions;
    }

    /** 读取 OracleCreateIndexStatement 上保存的 local 标志。 */
    public boolean isLocal() {
        return local;
    }

    /** 将 local 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setLocal(boolean local) {
        this.local = local;
    }

    /** 返回对象持有的 localStoreIn 集合，调用方取得的是同一个容器引用。 */
    public List<SQLName> getLocalStoreIn() {
        return localStoreIn;
    }

    /** 返回对象持有的 globalPartitions 集合，调用方取得的是同一个容器引用。 */
    public List<SQLPartitionBy> getGlobalPartitions() {
        return globalPartitions;
    }

    /** 读取全局标志，结果来自当前对象的 global 字段。 */
    public boolean isGlobal() {
        return global;
    }

    /** 更新全局标志，后续读取使用当前字段 global。 */
    public void setGlobal(boolean global) {
        this.global = global;
    }
}
