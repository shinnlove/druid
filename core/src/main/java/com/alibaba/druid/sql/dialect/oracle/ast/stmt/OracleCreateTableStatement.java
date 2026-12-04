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
import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.SQLObject;
import com.alibaba.druid.sql.ast.statement.SQLCreateTableStatement;
import com.alibaba.druid.sql.ast.statement.SQLExternalRecordFormat;
import com.alibaba.druid.sql.dialect.oracle.ast.OracleSQLObject;
import com.alibaba.druid.sql.dialect.oracle.ast.OracleSegmentAttributes;
import com.alibaba.druid.sql.dialect.oracle.ast.OracleSegmentAttributesImpl;
import com.alibaba.druid.sql.dialect.oracle.ast.clause.OracleLobStorageClause;
import com.alibaba.druid.sql.dialect.oracle.ast.clause.OracleStorageClause;
import com.alibaba.druid.sql.dialect.oracle.visitor.OracleASTVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** oracle 方言的 CREATE TABLE 语句节点，保存 inMemoryMetadata、cursorSpecificSegment、parallel 等。 */
public class OracleCreateTableStatement extends SQLCreateTableStatement implements OracleDDLStatement, OracleSegmentAttributes {
    private boolean inMemoryMetadata;

    private boolean cursorSpecificSegment;

    // NOPARALLEL
    private Boolean parallel;
    private SQLExpr parallelValue;

    private OracleStorageClause storage;
    private OracleLobStorageClause lobStorage;

    private Integer pctfree;
    private Integer pctused;
    private Integer initrans;
    private Integer maxtrans;
    private Integer pctincrease;

    private Integer compressLevel;
    private boolean compressForOltp;

    private Boolean cache;

    private DeferredSegmentCreation deferredSegmentCreation;

    private Boolean enableRowMovement;

    private List<SQLName> clusterColumns = new ArrayList<SQLName>();
    private SQLName cluster;

    private Organization organization;

    private SQLName of;
    private OIDIndex oidIndex;
    private boolean monitoring;
    private List<SQLName> including = new ArrayList<SQLName>();
    private OracleXmlColumnProperties xmlTypeColumnProperties;

    public void simplify() {
        tablespace = null;
        storage = null;
        lobStorage = null;

        pctfree = null;
        pctused = null;
        initrans = null;
        maxtrans = null;
        pctincrease = null;

        logging = null;
        compress = null;
        compressLevel = null;
        compressForOltp = false;

        onCommitPreserveRows = false;
        onCommitDeleteRows = false;

        super.simplify();
    }

    /** 构造时将 oracle 方言传给父类作为解析或输出上下文。 */
    public OracleCreateTableStatement() {
        super(DbType.oracle);
    }

    /** 取得 lobStorage 对应的 OracleLobStorageClause 子结构。 */
    public OracleLobStorageClause getLobStorage() {
        return lobStorage;
    }

    /** 把传入的 OracleLobStorageClause 直接保存为 lobStorage。 */
    public void setLobStorage(OracleLobStorageClause lobStorage) {
        this.lobStorage = lobStorage;
    }

    /** 取得 deferredSegmentCreation 的 DeferredSegmentCreation 表示，供解析后的节点读取使用。 */
    public DeferredSegmentCreation getDeferredSegmentCreation() {
        return deferredSegmentCreation;
    }

    /** 用传入的 DeferredSegmentCreation 替换当前 DeferredSegmentCreation 属性引用。 */
    public void setDeferredSegmentCreation(DeferredSegmentCreation deferredSegmentCreation) {
        this.deferredSegmentCreation = deferredSegmentCreation;
    }

    /** 读取缓存，结果来自当前对象的 cache 字段。 */
    public Boolean getCache() {
        return cache;
    }

    /** 更新缓存，后续读取使用当前字段 cache。 */
    public void setCache(Boolean cache) {
        this.cache = cache;
    }

    /** 读取 OracleCreateTableStatement 上保存的 onCommitDeleteRows 标志。 */
    public boolean isOnCommitDeleteRows() {
        return onCommitDeleteRows;
    }

    /** 将 onCommitDeleteRows 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setOnCommitDeleteRows(boolean onCommitDeleteRows) {
        this.onCommitDeleteRows = onCommitDeleteRows;
    }

    /** 读取 OracleCreateTableStatement 保存的 compressLevel 数值。 */
    public Integer getCompressLevel() {
        return compressLevel;
    }

    /** 将 compressLevel 数值保存在当前语法节点上，供访问该节点时读取。 */
    public void setCompressLevel(Integer compressLevel) {
        this.compressLevel = compressLevel;
    }

    public Integer getPctfree() {
        return pctfree;
    }

    /** 将 pctfree 数值保存在当前语法节点上，供访问该节点时读取。 */
    public void setPctfree(Integer pctfree) {
        this.pctfree = pctfree;
    }

    public Integer getPctused() {
        return pctused;
    }

    /** 将 pctused 数值保存在当前语法节点上，供访问该节点时读取。 */
    public void setPctused(Integer pctused) {
        this.pctused = pctused;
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

    /** 读取 OracleCreateTableStatement 上保存的 parallel 标志。 */
    public Boolean getParallel() {
        return parallel;
    }

    /** 将 parallel 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setParallel(Boolean parallel) {
        this.parallel = parallel;
    }

    /** 取得 parallelValue 对应的 SQLExpr 子结构。 */
    public SQLExpr getParallelValue() {
        return parallelValue;
    }

    /** 设置 parallelValue，并把传入子节点的父引用指向当前 OracleCreateTableStatement，使其能回溯所属语法结构。 */
    public void setParallelValue(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.parallelValue = x;
    }

    /** 读取 OracleCreateTableStatement 上保存的 cursorSpecificSegment 标志。 */
    public boolean isCursorSpecificSegment() {
        return cursorSpecificSegment;
    }

    /** 将 cursorSpecificSegment 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setCursorSpecificSegment(boolean cursorSpecificSegment) {
        this.cursorSpecificSegment = cursorSpecificSegment;
    }

    /** 读取 OracleCreateTableStatement 上保存的 inMemoryMetadata 标志。 */
    public boolean isInMemoryMetadata() {
        return inMemoryMetadata;
    }

    /** 将 inMemoryMetadata 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setInMemoryMetadata(boolean inMemoryMetadata) {
        this.inMemoryMetadata = inMemoryMetadata;
    }

    /** 将通用访问器分派到 OracleASTVisitor 的重载，具体方言节点从该入口继续遍历。 */
    protected void accept0(SQLASTVisitor v) {
        if (v instanceof OracleASTVisitor) {
            accept0((OracleASTVisitor) v);
        } else {
            super.accept0(v);
        }
    }

    /** 取得存储设置对应的 OracleStorageClause 子结构。 */
    public OracleStorageClause getStorage() {
        return storage;
    }

    /** 设置存储设置，并把传入子节点的父引用指向当前 OracleCreateTableStatement，使其能回溯所属语法结构。 */
    public void setStorage(SQLObject storage) {
        if (storage != null) {
            storage.setParent(this);
        }
        this.storage = (OracleStorageClause) storage;
    }

    /** 取得 of 对应的 SQLName 子结构。 */
    public SQLName getOf() {
        return of;
    }

    /** 设置 of，并把传入子节点的父引用指向当前 OracleCreateTableStatement，使其能回溯所属语法结构。 */
    public void setOf(SQLName of) {
        if (of != null) {
            of.setParent(this);
        }
        this.of = of;
    }

    /** 取得 oidIndex 的 OIDIndex 表示，供解析后的节点读取使用。 */
    public OIDIndex getOidIndex() {
        return oidIndex;
    }

    /** 设置 oidIndex，并把传入子节点的父引用指向当前 OracleCreateTableStatement，使其能回溯所属语法结构。 */
    public void setOidIndex(OIDIndex oidIndex) {
        if (oidIndex != null) {
            oidIndex.setParent(this);
        }
        this.oidIndex = oidIndex;
    }

    /** 读取 OracleCreateTableStatement 上保存的 monitoring 标志。 */
    public boolean isMonitoring() {
        return monitoring;
    }

    /** 将 monitoring 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setMonitoring(boolean monitoring) {
        this.monitoring = monitoring;
    }

    /** 读取 OracleCreateTableStatement 上保存的 compressForOltp 标志。 */
    public boolean isCompressForOltp() {
        return compressForOltp;
    }

    /** 将 compressForOltp 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setCompressForOltp(boolean compressForOltp) {
        this.compressForOltp = compressForOltp;
    }

    /** 读取 OracleCreateTableStatement 上保存的 enableRowMovement 标志。 */
    public Boolean getEnableRowMovement() {
        return enableRowMovement;
    }

    /** 将 enableRowMovement 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setEnableRowMovement(Boolean enableRowMovement) {
        this.enableRowMovement = enableRowMovement;
    }

    /** 返回对象持有的 clusterColumns 集合，调用方取得的是同一个容器引用。 */
    public List<SQLName> getClusterColumns() {
        return clusterColumns;
    }

    /** 取得 cluster 对应的 SQLName 子结构。 */
    public SQLName getCluster() {
        return cluster;
    }

    /** 设置 cluster，并把传入子节点的父引用指向当前 OracleCreateTableStatement，使其能回溯所属语法结构。 */
    public void setCluster(SQLName x) {
        if (x != null) {
            x.setParent(this);
        }
        this.cluster = x;
    }

    /** 返回对象持有的 including 集合，调用方取得的是同一个容器引用。 */
    public List<SQLName> getIncluding() {
        return including;
    }

    /** 取得 organization 的 Organization 表示，供解析后的节点读取使用。 */
    public Organization getOrganization() {
        return organization;
    }

    /** 设置 organization，并把传入子节点的父引用指向当前 OracleCreateTableStatement，使其能回溯所属语法结构。 */
    public void setOrganization(Organization organization) {
        if (organization != null) {
            organization.setParent(this);
        }
        this.organization = organization;
    }

    /** 将当前 OracleCreateTableStatement 交给 OracleASTVisitor。访问器要求继续时，依次访问表来源、of、列与约束的定义列表、tablespace 等，最后回调 endVisit。 */
    public void accept0(OracleASTVisitor visitor) {
        if (visitor.visit(this)) {
            this.acceptChild(visitor, tableSource);
            this.acceptChild(visitor, of);
            this.acceptChild(visitor, tableElementList);
            this.acceptChild(visitor, tablespace);
            this.acceptChild(visitor, select);
            this.acceptChild(visitor, storage);
            this.acceptChild(visitor, partitionBy);
        }
        visitor.endVisit(this);
    }

    /** 列举 oracle 方言节点的 DeferredSegmentCreation 取值，包括 IMMEDIATE、DEFERRED。 */
    public static enum DeferredSegmentCreation {
        IMMEDIATE, DEFERRED
    }

    /** oracle 方言的 ORGANIZATION 语法节点，保存类型标记、externalType、externalDirectory 等。 */
    public static class Organization extends OracleSegmentAttributesImpl implements OracleSegmentAttributes, OracleSQLObject {
        public String type;

        private SQLName externalType;
        private SQLExpr externalDirectory;
        private SQLExternalRecordFormat externalDirectoryRecordFormat;
        private List<SQLExpr> externalDirectoryLocation = new ArrayList<SQLExpr>();
        private SQLExpr externalRejectLimit;

        /** 将通用访问器分派到 OracleASTVisitor 的重载，具体方言节点从该入口继续遍历。 */
        protected void accept0(SQLASTVisitor visitor) {
            this.accept0((OracleASTVisitor) visitor);
        }

        /** 将当前 Organization 交给 OracleASTVisitor。访问器要求继续时，依次访问 tablespace、存储设置，最后回调 endVisit。 */
        public void accept0(OracleASTVisitor visitor) {
            if (visitor.visit(this)) {
                acceptChild(visitor, tablespace);
                acceptChild(visitor, storage);
            }
            visitor.endVisit(this);
        }

        /** 读取类型标记，结果来自当前对象的 type 字段。 */
        public String getType() {
            return type;
        }

        /** 更新类型标记，后续读取使用当前字段 type。 */
        public void setType(String type) {
            this.type = type;
        }

        /** 取得 externalType 对应的 SQLName 子结构。 */
        public SQLName getExternalType() {
            return externalType;
        }

        /** 把传入的 SQLName 直接保存为 externalType。 */
        public void setExternalType(SQLName externalType) {
            this.externalType = externalType;
        }

        /** 取得 externalDirectory 对应的 SQLExpr 子结构。 */
        public SQLExpr getExternalDirectory() {
            return externalDirectory;
        }

        /** 把传入的 SQLExpr 直接保存为 externalDirectory。 */
        public void setExternalDirectory(SQLExpr externalDirectory) {
            this.externalDirectory = externalDirectory;
        }

        /** 取得 externalDirectoryRecordFormat 对应的 SQLExternalRecordFormat 子结构。 */
        public SQLExternalRecordFormat getExternalDirectoryRecordFormat() {
            return externalDirectoryRecordFormat;
        }

        /** 设置 externalDirectoryRecordFormat，并把传入子节点的父引用指向当前 Organization，使其能回溯所属语法结构。 */
        public void setExternalDirectoryRecordFormat(SQLExternalRecordFormat recordFormat) {
            if (recordFormat != null) {
                recordFormat.setParent(this);
            }
            this.externalDirectoryRecordFormat = recordFormat;
        }

        /** 取得 externalRejectLimit 对应的 SQLExpr 子结构。 */
        public SQLExpr getExternalRejectLimit() {
            return externalRejectLimit;
        }

        /** 设置 externalRejectLimit，并把传入子节点的父引用指向当前 Organization，使其能回溯所属语法结构。 */
        public void setExternalRejectLimit(SQLExpr externalRejectLimit) {
            if (externalRejectLimit != null) {
                externalRejectLimit.setParent(this);
            }
            this.externalRejectLimit = externalRejectLimit;
        }

        /** 返回对象持有的 externalDirectoryLocation 集合，调用方取得的是同一个容器引用。 */
        public List<SQLExpr> getExternalDirectoryLocation() {
            return externalDirectoryLocation;
        }
    }

    /** 取得 xmlTypeColumnProperties 对应的 OracleXmlColumnProperties 子结构。 */
    public OracleXmlColumnProperties getXmlTypeColumnProperties() {
        return xmlTypeColumnProperties;
    }

    /** 设置 xmlTypeColumnProperties，并把传入子节点的父引用指向当前 OracleCreateTableStatement，使其能回溯所属语法结构。 */
    public void setXmlTypeColumnProperties(OracleXmlColumnProperties x) {
        if (x != null) {
            x.setParent(this);
        }
        this.xmlTypeColumnProperties = x;
    }

    /** oracle 方言的 OID INDEX 语法节点，保存名称节点。 */
    public static class OIDIndex extends OracleSegmentAttributesImpl implements OracleSQLObject {
        private SQLName name;

        /** 将当前 OIDIndex 交给 OracleASTVisitor。访问器要求继续时，依次访问名称节点、tablespace、存储设置，最后回调 endVisit。 */
        @Override
        public void accept0(OracleASTVisitor visitor) {
            if (visitor.visit(this)) {
                acceptChild(visitor, name);
                acceptChild(visitor, tablespace);
                acceptChild(visitor, storage);
            }
            visitor.endVisit(this);
        }

        /** 将通用访问器分派到 OracleASTVisitor 的重载，具体方言节点从该入口继续遍历。 */
        protected void accept0(SQLASTVisitor visitor) {
            accept0((OracleASTVisitor) visitor);
        }

        /** 取得名称节点对应的 SQLName 子结构。 */
        public SQLName getName() {
            return name;
        }

        /** 设置名称节点，并把传入子节点的父引用指向当前 OIDIndex，使其能回溯所属语法结构。 */
        public void setName(SQLName name) {
            if (name != null) {
                name.setParent(this);
            }
            this.name = name;
        }
    }

}
