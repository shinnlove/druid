package com.alibaba.druid.sql.dialect.oracle.ast;

import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLObject;
import com.alibaba.druid.sql.ast.SQLPartitionSingle;
import com.alibaba.druid.sql.ast.SQLSubPartition;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** oracle 方言的 PARTITION SINGLE 语法节点，保存 segmentCreationImmediate、segmentCreationDeferred、lobStorage 等。 */
public class OraclePartitionSingle extends SQLPartitionSingle implements OracleSegmentAttributes {
    protected boolean segmentCreationImmediate;
    protected boolean segmentCreationDeferred;
    protected SQLObject lobStorage;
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
    protected SQLObject storage;
    /** 取得 locality 对应的 SQLExpr 子结构。 */
    public SQLExpr getLocality() {
        return locality;
    }

    /** 设置 locality，并把传入子节点的父引用指向当前 OraclePartitionSingle，使其能回溯所属语法结构。 */
    public void setLocality(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.locality = x;
    }
    /** 取得 lobStorage 对应的 SQLObject 子结构。 */
    public SQLObject getLobStorage() {
        return lobStorage;
    }

    /** 设置 lobStorage，并把传入子节点的父引用指向当前 OraclePartitionSingle，使其能回溯所属语法结构。 */
    public void setLobStorage(SQLObject lobStorage) {
        if (lobStorage != null) {
            lobStorage.setParent(this);
        }
        this.lobStorage = lobStorage;
    }

    /** 读取 OraclePartitionSingle 上保存的 segmentCreationImmediate 标志。 */
    public boolean isSegmentCreationImmediate() {
        return segmentCreationImmediate;
    }

    /** 将 segmentCreationImmediate 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setSegmentCreationImmediate(boolean segmentCreationImmediate) {
        this.segmentCreationImmediate = segmentCreationImmediate;
    }

    /** 读取 OraclePartitionSingle 上保存的 segmentCreationDeferred 标志。 */
    public boolean isSegmentCreationDeferred() {
        return segmentCreationDeferred;
    }

    /** 将 segmentCreationDeferred 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setSegmentCreationDeferred(boolean segmentCreationDeferred) {
        this.segmentCreationDeferred = segmentCreationDeferred;
    }

    @Override
    public Integer getPctfree() {
        return pctfree;
    }

    /** 将 pctfree 数值保存在当前语法节点上，供访问该节点时读取。 */
    @Override
    public void setPctfree(Integer pctfree) {
        this.pctfree = pctfree;
    }

    @Override
    public Integer getPctused() {
        return pctused;
    }

    /** 将 pctused 数值保存在当前语法节点上，供访问该节点时读取。 */
    @Override
    public void setPctused(Integer pctused) {
        this.pctused = pctused;
    }

    @Override
    public Integer getInitrans() {
        return initrans;
    }

    /** 将 initrans 数值保存在当前语法节点上，供访问该节点时读取。 */
    @Override
    public void setInitrans(Integer initrans) {
        this.initrans = initrans;
    }

    @Override
    public Integer getMaxtrans() {
        return maxtrans;
    }

    /** 将 maxtrans 数值保存在当前语法节点上，供访问该节点时读取。 */
    @Override
    public void setMaxtrans(Integer maxtrans) {
        this.maxtrans = maxtrans;
    }

    @Override
    public Integer getPctincrease() {
        return pctincrease;
    }

    /** 将 pctincrease 数值保存在当前语法节点上，供访问该节点时读取。 */
    @Override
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

    /** 读取 OraclePartitionSingle 上保存的 compress 标志。 */
    @Override
    public Boolean getCompress() {
        return compress;
    }

    /** 将 compress 标志保存在当前语法节点上，供访问该节点时读取。 */
    @Override
    public void setCompress(Boolean compress) {
        this.compress = compress;
    }

    /** 读取 OraclePartitionSingle 保存的 compressLevel 数值。 */
    @Override
    public Integer getCompressLevel() {
        return compressLevel;
    }

    /** 将 compressLevel 数值保存在当前语法节点上，供访问该节点时读取。 */
    @Override
    public void setCompressLevel(Integer compressLevel) {
        this.compressLevel = compressLevel;
    }

    /** 读取 OraclePartitionSingle 上保存的 compressForOltp 标志。 */
    @Override
    public boolean isCompressForOltp() {
        return compressForOltp;
    }

    /** 将 compressForOltp 标志保存在当前语法节点上，供访问该节点时读取。 */
    @Override
    public void setCompressForOltp(boolean compressForOltp) {
        this.compressForOltp = compressForOltp;
    }

    public Integer getPctthreshold() {
        return pctthreshold;
    }

    /** 将 pctthreshold 数值保存在当前语法节点上，供访问该节点时读取。 */
    public void setPctthreshold(Integer pctthreshold) {
        this.pctthreshold = pctthreshold;
    }

    /** 读取 OraclePartitionSingle 上保存的 logging 标志。 */
    @Override
    public Boolean getLogging() {
        return logging;
    }

    /** 将 logging 标志保存在当前语法节点上，供访问该节点时读取。 */
    @Override
    public void setLogging(Boolean logging) {
        this.logging = logging;
    }

    /** 取得存储设置对应的 SQLObject 子结构。 */
    @Override
    public SQLObject getStorage() {
        return storage;
    }

    /** 把传入的 SQLObject 直接保存为存储设置。 */
    @Override
    public void setStorage(SQLObject storage) {
        this.storage = storage;
    }

    /** 构造 OraclePartitionSingle 的副本，名称节点、subPartitionsCount 计数、p 等使用各自的 clone 复制。 */
    @Override
    public OraclePartitionSingle clone() {
        OraclePartitionSingle x = new OraclePartitionSingle();

        if (name != null) {
            x.setName(name.clone());
        }

        if (subPartitionsCount != null) {
            x.setSubPartitionsCount(subPartitionsCount.clone());
        }

        for (SQLSubPartition p : subPartitions) {
            SQLSubPartition p2 = p.clone();
            p2.setParent(x);
            x.subPartitions.add(p2);
        }

        if (values != null) {
            x.setValues(values.clone());
        }

        x.segmentCreationImmediate = segmentCreationImmediate;
        x.segmentCreationDeferred = segmentCreationDeferred;

        if (lobStorage != null) {
            x.setLobStorage(lobStorage.clone());
        }

        return x;
    }

    /**
     * 将当前 OraclePartitionSingle 交给 SQLASTVisitor。访问器要求继续时，依次访问名称节点、值列表、tablespace、subPartitionsCount 计数等，最后回调 endVisit。
     */
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, name);
            acceptChild(visitor, values);
            acceptChild(visitor, tablespace);
            acceptChild(visitor, subPartitionsCount);
            acceptChild(visitor, storage);
            acceptChild(visitor, subPartitions);
            acceptChild(visitor, locality);
            acceptChild(visitor, lobStorage);
        }
        visitor.endVisit(this);
    }
}
