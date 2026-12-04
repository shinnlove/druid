package com.alibaba.druid.sql.ast.statement;

import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLObjectImpl;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** 通用 SQL 的 EXTERNAL RECORD FORMAT 语法节点，保存 delimitedBy、terminatedBy、escapedBy 等。 */
public class SQLExternalRecordFormat extends SQLObjectImpl {
    private SQLExpr delimitedBy;
    private SQLExpr terminatedBy;
    private SQLExpr escapedBy;
    private SQLExpr collectionItemsTerminatedBy;
    private SQLExpr mapKeysTerminatedBy;
    private SQLExpr linesTerminatedBy;
    private SQLExpr nullDefinedAs;
    private SQLExpr serde;

    private Boolean logfile;
    private Boolean badfile;
    private boolean ltrim;
    private boolean missingFieldValuesAreNull;
    private boolean rejectRowsWithAllNullFields;

    /**
     * 将当前 SQLExternalRecordFormat 交给 SQLASTVisitor。访问器要求继续时，依次访问 delimitedBy、terminatedBy、escapedBy、collectionItemsTerminatedBy 等，最后回调 endVisit。
     */
    @Override
    public void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, delimitedBy);
            acceptChild(visitor, terminatedBy);
            acceptChild(visitor, escapedBy);
            acceptChild(visitor, collectionItemsTerminatedBy);
            acceptChild(visitor, mapKeysTerminatedBy);
            acceptChild(visitor, linesTerminatedBy);
            acceptChild(visitor, nullDefinedAs);
            acceptChild(visitor, serde);
        }
        visitor.endVisit(this);
    }

    /** 取得 delimitedBy 对应的 SQLExpr 子结构。 */
    public SQLExpr getDelimitedBy() {
        return delimitedBy;
    }

    /** 设置 delimitedBy，并把传入子节点的父引用指向当前 SQLExternalRecordFormat，使其能回溯所属语法结构。 */
    public void setDelimitedBy(SQLExpr delimitedBy) {
        if (delimitedBy != null) {
            delimitedBy.setParent(this);
        }
        this.delimitedBy = delimitedBy;
    }

    /** 取得 terminatedBy 对应的 SQLExpr 子结构。 */
    public SQLExpr getTerminatedBy() {
        return terminatedBy;
    }

    /** 设置 terminatedBy，并把传入子节点的父引用指向当前 SQLExternalRecordFormat，使其能回溯所属语法结构。 */
    public void setTerminatedBy(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.terminatedBy = x;
    }

    /** 取得 serde 对应的 SQLExpr 子结构。 */
    public SQLExpr getSerde() {
        return serde;
    }

    /** 设置 serde，并把传入子节点的父引用指向当前 SQLExternalRecordFormat，使其能回溯所属语法结构。 */
    public void setSerde(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.serde = x;
    }

    /** 取得 mapKeysTerminatedBy 对应的 SQLExpr 子结构。 */
    public SQLExpr getMapKeysTerminatedBy() {
        return mapKeysTerminatedBy;
    }

    /** 设置 mapKeysTerminatedBy，并把传入子节点的父引用指向当前 SQLExternalRecordFormat，使其能回溯所属语法结构。 */
    public void setMapKeysTerminatedBy(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        mapKeysTerminatedBy = x;
    }

    /** 取得 collectionItemsTerminatedBy 对应的 SQLExpr 子结构。 */
    public SQLExpr getCollectionItemsTerminatedBy() {
        return collectionItemsTerminatedBy;
    }

    /** 设置 collectionItemsTerminatedBy，并把传入子节点的父引用指向当前 SQLExternalRecordFormat，使其能回溯所属语法结构。 */
    public void setCollectionItemsTerminatedBy(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.collectionItemsTerminatedBy = x;
    }

    /** 取得 escapedBy 对应的 SQLExpr 子结构。 */
    public SQLExpr getEscapedBy() {
        return escapedBy;
    }

    /** 设置 escapedBy，并把传入子节点的父引用指向当前 SQLExternalRecordFormat，使其能回溯所属语法结构。 */
    public void setEscapedBy(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.escapedBy = x;
    }

    /** 取得 linesTerminatedBy 对应的 SQLExpr 子结构。 */
    public SQLExpr getLinesTerminatedBy() {
        return linesTerminatedBy;
    }

    /** 设置 linesTerminatedBy，并把传入子节点的父引用指向当前 SQLExternalRecordFormat，使其能回溯所属语法结构。 */
    public void setLinesTerminatedBy(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.linesTerminatedBy = x;
    }

    /** 取得 nullDefinedAs 对应的 SQLExpr 子结构。 */
    public SQLExpr getNullDefinedAs() {
        return nullDefinedAs;
    }

    /** 设置 nullDefinedAs，并把传入子节点的父引用指向当前 SQLExternalRecordFormat，使其能回溯所属语法结构。 */
    public void setNullDefinedAs(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.nullDefinedAs = x;
    }

    /** 读取 SQLExternalRecordFormat 上保存的 logfile 标志。 */
    public Boolean getLogfile() {
        return logfile;
    }

    /** 将 logfile 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setLogfile(Boolean logfile) {
        this.logfile = logfile;
    }

    /** 读取 SQLExternalRecordFormat 上保存的 badfile 标志。 */
    public Boolean getBadfile() {
        return badfile;
    }

    /** 将 badfile 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setBadfile(Boolean badfile) {
        this.badfile = badfile;
    }

    /** 读取 SQLExternalRecordFormat 上保存的 ltrim 标志。 */
    public boolean isLtrim() {
        return ltrim;
    }

    /** 将 ltrim 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setLtrim(boolean ltrim) {
        this.ltrim = ltrim;
    }

    /** 读取 SQLExternalRecordFormat 上保存的 rejectRowsWithAllNullFields 标志。 */
    public boolean isRejectRowsWithAllNullFields() {
        return rejectRowsWithAllNullFields;
    }

    /** 将 rejectRowsWithAllNullFields 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setRejectRowsWithAllNullFields(boolean rejectRowsWithAllNullFields) {
        this.rejectRowsWithAllNullFields = rejectRowsWithAllNullFields;
    }

    /** 读取 SQLExternalRecordFormat 上保存的 missingFieldValuesAreNull 标志。 */
    public boolean isMissingFieldValuesAreNull() {
        return missingFieldValuesAreNull;
    }

    /** 将 missingFieldValuesAreNull 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setMissingFieldValuesAreNull(boolean missingFieldValuesAreNull) {
        this.missingFieldValuesAreNull = missingFieldValuesAreNull;
    }

    /** 构造 SQLExternalRecordFormat 的副本，delimitedBy、escapedBy、collectionItemsTerminatedBy 等使用各自的 clone 复制。 */
    public SQLExternalRecordFormat clone() {
        SQLExternalRecordFormat x = new SQLExternalRecordFormat();

        if (delimitedBy != null) {
            x.setDelimitedBy(delimitedBy.clone());
        }

        if (escapedBy != null) {
            x.setEscapedBy(escapedBy.clone());
        }

        if (collectionItemsTerminatedBy != null) {
            x.setCollectionItemsTerminatedBy(collectionItemsTerminatedBy.clone());
        }

        if (mapKeysTerminatedBy != null) {
            x.setMapKeysTerminatedBy(mapKeysTerminatedBy.clone());
        }

        if (linesTerminatedBy != null) {
            x.setLinesTerminatedBy(linesTerminatedBy.clone());
        }

        if (nullDefinedAs != null) {
            x.setNullDefinedAs(nullDefinedAs.clone());
        }

        if (serde != null) {
            x.setSerde(serde.clone());
        }

        x.logfile = logfile;
        x.badfile = badfile;
        x.ltrim = ltrim;
        x.missingFieldValuesAreNull = missingFieldValuesAreNull;
        x.rejectRowsWithAllNullFields = rejectRowsWithAllNullFields;

        return x;
    }
}
