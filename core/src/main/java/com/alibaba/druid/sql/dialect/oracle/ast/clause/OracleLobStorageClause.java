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
package com.alibaba.druid.sql.dialect.oracle.ast.clause;

import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.dialect.oracle.ast.OracleSQLObject;
import com.alibaba.druid.sql.dialect.oracle.ast.OracleSegmentAttributesImpl;
import com.alibaba.druid.sql.dialect.oracle.visitor.OracleASTVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** oracle 方言的 LOB STORAGE 语法节点，保存 segementName、子项列表、secureFile 等。 */
public class OracleLobStorageClause extends OracleSegmentAttributesImpl implements OracleSQLObject {
    private SQLName segementName;

    private final List<SQLName> items = new ArrayList<SQLName>();

    private boolean secureFile;
    private boolean basicFile;

    private Boolean enable;

    private SQLExpr chunk;

    private Boolean cache;
    private Boolean logging;

    private Boolean compress;
    private Boolean keepDuplicate;
    private boolean retention;

    private OracleStorageClause storageClause;

    private SQLExpr pctversion;

    /** 将通用访问器分派到 OracleASTVisitor 的重载，具体方言节点从该入口继续遍历。 */
    protected void accept0(SQLASTVisitor visitor) {
        this.accept0((OracleASTVisitor) visitor);
    }

    /** 将当前 OracleLobStorageClause 交给 OracleASTVisitor。访问器要求继续时，依次访问 segementName、子项列表、tablespace，最后回调 endVisit。 */
    @Override
    public void accept0(OracleASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, segementName);
            acceptChild(visitor, items);
            acceptChild(visitor, tablespace);
        }
        visitor.endVisit(this);
    }

    /** 将当前节点内容复制到目标对象，segementName、chunk、storageClause 等使用各自的 clone 复制。 */
    public void cloneTo(OracleLobStorageClause x) {
        super.cloneTo(x);

        if (segementName != null) {
            x.setSegementName(segementName.clone());
        }

        for (SQLName item : items) {
            SQLName item2 = item.clone();
            item2.setParent(x);
            x.items.add(item2);
        }

        x.secureFile = secureFile;
        x.basicFile = basicFile;
        x.enable = enable;

        if (chunk != null) {
            x.setChunk(chunk.clone());
        }

        x.cache = cache;
        x.logging = logging;
        x.compress = compress;
        x.keepDuplicate = keepDuplicate;
        x.retention = retention;

        if (storageClause != null) {
            x.setStorageClause(storageClause.clone());
        }

        if (pctversion != null) {
            x.setPctversion(pctversion.clone());
        }
    }

    /** 新建 OracleLobStorageClause，交给 cloneTo 复制节点内容后返回。 */
    public OracleLobStorageClause clone() {
        OracleLobStorageClause x = new OracleLobStorageClause();
        cloneTo(x);
        return x;
    }

    /** 读取 OracleLobStorageClause 上保存的 enable 标志。 */
    public Boolean getEnable() {
        return enable;
    }

    /** 将 enable 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setEnable(Boolean enable) {
        this.enable = enable;
    }

    /** 取得 chunk 对应的 SQLExpr 子结构。 */
    public SQLExpr getChunk() {
        return chunk;
    }

    /** 把传入的 SQLExpr 直接保存为 chunk。 */
    public void setChunk(SQLExpr chunk) {
        this.chunk = chunk;
    }

    /** 返回对象持有的 items 集合，调用方取得的是同一个容器引用。 */
    public List<SQLName> getItems() {
        return items;
    }

    /** 读取 OracleLobStorageClause 上保存的 secureFile 标志。 */
    public boolean isSecureFile() {
        return secureFile;
    }

    /** 将 secureFile 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setSecureFile(boolean secureFile) {
        this.secureFile = secureFile;
    }

    /** 读取 OracleLobStorageClause 上保存的 basicFile 标志。 */
    public boolean isBasicFile() {
        return basicFile;
    }

    /** 将 basicFile 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setBasicFile(boolean basicFile) {
        this.basicFile = basicFile;
    }

    /** 读取缓存，结果来自当前对象的 cache 字段。 */
    public Boolean getCache() {
        return cache;
    }

    /** 更新缓存，后续读取使用当前字段 cache。 */
    public void setCache(Boolean cache) {
        this.cache = cache;
    }

    /** 读取 OracleLobStorageClause 上保存的 logging 标志。 */
    public Boolean getLogging() {
        return logging;
    }

    /** 将 logging 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setLogging(Boolean logging) {
        this.logging = logging;
    }

    /** 读取 OracleLobStorageClause 上保存的 compress 标志。 */
    public Boolean getCompress() {
        return compress;
    }

    /** 将 compress 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setCompress(Boolean compress) {
        this.compress = compress;
    }

    /** 读取 OracleLobStorageClause 上保存的 keepDuplicate 标志。 */
    public Boolean getKeepDuplicate() {
        return keepDuplicate;
    }

    /** 将 keepDuplicate 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setKeepDuplicate(Boolean keepDuplicate) {
        this.keepDuplicate = keepDuplicate;
    }

    /** 读取 OracleLobStorageClause 上保存的 retention 标志。 */
    public boolean isRetention() {
        return retention;
    }

    /** 将 retention 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setRetention(boolean retention) {
        this.retention = retention;
    }

    /** 取得 storageClause 对应的 OracleStorageClause 子结构。 */
    public OracleStorageClause getStorageClause() {
        return storageClause;
    }

    /** 设置 storageClause，并把传入子节点的父引用指向当前 OracleLobStorageClause，使其能回溯所属语法结构。 */
    public void setStorageClause(OracleStorageClause storageClause) {
        if (storageClause != null) {
            storageClause.setParent(this);
        }
        this.storageClause = storageClause;
    }

    /** 取得 pctversion 对应的 SQLExpr 子结构。 */
    public SQLExpr getPctversion() {
        return pctversion;
    }

    /** 设置 pctversion，并把传入子节点的父引用指向当前 OracleLobStorageClause，使其能回溯所属语法结构。 */
    public void setPctversion(SQLExpr pctversion) {
        if (pctversion != null) {
            pctversion.setParent(this);
        }
        this.pctversion = pctversion;
    }

    /** 取得 segementName 对应的 SQLName 子结构。 */
    public SQLName getSegementName() {
        return segementName;
    }

    /** 把传入的 SQLName 直接保存为 segementName。 */
    public void setSegementName(SQLName segementName) {
        this.segementName = segementName;
    }
}
