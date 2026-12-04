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
package com.alibaba.druid.sql.dialect.oracle.ast;

import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.SQLObject;
import com.alibaba.druid.sql.ast.SQLObjectImpl;

/**
 * oracle 方言的 SEGMENT ATTRIBUTES 语法节点，保存 pctfree、pctused、initrans 等。
 *
 * Created by wenshao on 21/05/2017.
 */
public abstract class OracleSegmentAttributesImpl extends SQLObjectImpl implements OracleSegmentAttributes {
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

    protected SQLName tablespace;
    protected SQLObject storage;

    /** 取得 tablespace 对应的 SQLName 子结构。 */
    public SQLName getTablespace() {
        return tablespace;
    }

    /** 设置 tablespace，并把传入子节点的父引用指向当前 OracleSegmentAttributesImpl，使其能回溯所属语法结构。 */
    public void setTablespace(SQLName x) {
        if (x != null) {
            x.setParent(this);
        }
        this.tablespace = x;
    }

    /** 读取 OracleSegmentAttributesImpl 上保存的 compress 标志。 */
    public Boolean getCompress() {
        return compress;
    }

    /** 将 compress 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setCompress(Boolean compress) {
        this.compress = compress;
    }

    /** 读取 OracleSegmentAttributesImpl 保存的 compressLevel 数值。 */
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

    /** 读取 OracleSegmentAttributesImpl 上保存的 logging 标志。 */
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

    /** 读取 OracleSegmentAttributesImpl 上保存的 compressForOltp 标志。 */
    public boolean isCompressForOltp() {
        return compressForOltp;
    }

    /** 将 compressForOltp 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setCompressForOltp(boolean compressForOltp) {
        this.compressForOltp = compressForOltp;
    }

    /** 将当前节点内容复制到目标对象，tablespace、存储设置使用各自的 clone 复制。 */
    public void cloneTo(OracleSegmentAttributesImpl x) {
        x.pctfree = pctfree;
        x.pctused = pctused;
        x.initrans = initrans;

        x.maxtrans = maxtrans;
        x.pctincrease = pctincrease;
        x.freeLists = freeLists;
        x.compress = compress;
        x.compressLevel = compressLevel;
        x.compressForOltp = compressForOltp;
        x.pctthreshold = pctthreshold;

        x.logging = logging;

        if (tablespace != null) {
            x.setTablespace(tablespace.clone());
        }

        if (storage != null) {
            x.setStorage(storage.clone());
        }
    }
}
