package com.alibaba.druid.sql.dialect.oracle.ast.stmt;

import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.dialect.oracle.ast.OracleSQLObjectImpl;
import com.alibaba.druid.sql.dialect.oracle.ast.clause.OracleStorageClause;
import com.alibaba.druid.sql.dialect.oracle.visitor.OracleASTVisitor;

/** oracle 方言的 LOB PARAMETERS 语法节点，保存 tableSpace、enableStorageInRow、chunk 等。 */
public class OracleLobParameters extends OracleSQLObjectImpl {
    private SQLName tableSpace;
    private Boolean enableStorageInRow;
    private SQLExpr chunk;
    private Boolean cache;
    private Boolean logging;
    private Boolean compress;
    private Boolean keepDuplicates;
    private OracleStorageClause storage;
    private SQLExpr pctVersion;

    @Override
    public void accept0(OracleASTVisitor visitor) {
    }

    /** 取得存储设置对应的 OracleStorageClause 子结构。 */
    public OracleStorageClause getStorage() {
        return storage;
    }

    /** 设置存储设置，并把传入子节点的父引用指向当前 OracleLobParameters，使其能回溯所属语法结构。 */
    public void setStorage(OracleStorageClause x) {
        if (x != null) {
            x.setParent(this);
        }
        this.storage = x;
    }

    /** 取得 tableSpace 对应的 SQLName 子结构。 */
    public SQLName getTableSpace() {
        return tableSpace;
    }

    /** 把传入的 SQLName 直接保存为 tableSpace。 */
    public void setTableSpace(SQLName tableSpace) {
        this.tableSpace = tableSpace;
    }

    /** 读取 OracleLobParameters 上保存的 enableStorageInRow 标志。 */
    public Boolean getEnableStorageInRow() {
        return enableStorageInRow;
    }

    /** 将 enableStorageInRow 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setEnableStorageInRow(Boolean enableStorageInRow) {
        this.enableStorageInRow = enableStorageInRow;
    }

    /** 取得 chunk 对应的 SQLExpr 子结构。 */
    public SQLExpr getChunk() {
        return chunk;
    }

    /** 把传入的 SQLExpr 直接保存为 chunk。 */
    public void setChunk(SQLExpr chunk) {
        this.chunk = chunk;
    }

    /** 读取缓存，结果来自当前对象的 cache 字段。 */
    public Boolean getCache() {
        return cache;
    }

    /** 更新缓存，后续读取使用当前字段 cache。 */
    public void setCache(Boolean cache) {
        this.cache = cache;
    }

    /** 读取 OracleLobParameters 上保存的 logging 标志。 */
    public Boolean getLogging() {
        return logging;
    }

    /** 将 logging 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setLogging(Boolean logging) {
        this.logging = logging;
    }

    /** 读取 OracleLobParameters 上保存的 compress 标志。 */
    public Boolean getCompress() {
        return compress;
    }

    /** 将 compress 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setCompress(Boolean compress) {
        this.compress = compress;
    }

    /** 读取 OracleLobParameters 上保存的 keepDuplicates 标志。 */
    public Boolean getKeepDuplicates() {
        return keepDuplicates;
    }

    /** 将 keepDuplicates 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setKeepDuplicates(Boolean keepDuplicates) {
        this.keepDuplicates = keepDuplicates;
    }

    /** 取得 pctVersion 对应的 SQLExpr 子结构。 */
    public SQLExpr getPctVersion() {
        return pctVersion;
    }

    /** 设置 pctVersion，并把传入子节点的父引用指向当前 OracleLobParameters，使其能回溯所属语法结构。 */
    public void setPctVersion(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.pctVersion = x;
    }
}
