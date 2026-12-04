package com.alibaba.druid.sql.dialect.oracle.ast.stmt;

import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.dialect.oracle.ast.OracleSQLObjectImpl;
import com.alibaba.druid.sql.dialect.oracle.visitor.OracleASTVisitor;

/** oracle 方言的 XML COLUMN PROPERTIES 语法节点，保存列节点、存储设置、allowNonSchema 等。 */
public class OracleXmlColumnProperties extends OracleSQLObjectImpl {
    private SQLName column;
    private OracleXMLTypeStorage storage;

    private Boolean allowNonSchema;
    private Boolean allowAnySchema;

    /** 将当前 OracleXmlColumnProperties 交给 OracleASTVisitor。访问器要求继续时，依次访问存储设置，最后回调 endVisit。 */
    @Override
    public void accept0(OracleASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, storage);
        }
        visitor.endVisit(this);
    }

    /** 取得列节点对应的 SQLName 子结构。 */
    public SQLName getColumn() {
        return column;
    }

    /** 设置列节点，并把传入子节点的父引用指向当前 OracleXmlColumnProperties，使其能回溯所属语法结构。 */
    public void setColumn(SQLName x) {
        if (x != null) {
            x.setParent(this);
        }
        this.column = x;
    }

    /** 取得存储设置对应的 OracleXMLTypeStorage 子结构。 */
    public OracleXMLTypeStorage getStorage() {
        return storage;
    }

    /** 设置存储设置，并把传入子节点的父引用指向当前 OracleXmlColumnProperties，使其能回溯所属语法结构。 */
    public void setStorage(OracleXMLTypeStorage x) {
        if (x != null) {
            x.setParent(this);
        }
        this.storage = x;
    }

    /** 读取 OracleXmlColumnProperties 上保存的 allowNonSchema 标志。 */
    public Boolean getAllowNonSchema() {
        return allowNonSchema;
    }

    /** 将 allowNonSchema 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setAllowNonSchema(Boolean allowNonSchema) {
        this.allowNonSchema = allowNonSchema;
    }

    /** 读取 OracleXmlColumnProperties 上保存的 allowAnySchema 标志。 */
    public Boolean getAllowAnySchema() {
        return allowAnySchema;
    }

    /** 将 allowAnySchema 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setAllowAnySchema(Boolean allowAnySchema) {
        this.allowAnySchema = allowAnySchema;
    }

    /** oracle 方言的 XML TYPE STORAGE 语法节点，保存 secureFile、basicFile、clob 等。 */
    public static class OracleXMLTypeStorage extends OracleSQLObjectImpl {
        private boolean secureFile;
        private boolean basicFile;

        private boolean clob;
        private boolean binaryXml;

        private OracleLobParameters lobParameters;

        @Override
        public void accept0(OracleASTVisitor visitor) {
        }

        /** 读取 OracleXMLTypeStorage 上保存的 secureFile 标志。 */
        public boolean isSecureFile() {
            return secureFile;
        }

        /** 将 secureFile 标志保存在当前语法节点上，供访问该节点时读取。 */
        public void setSecureFile(boolean secureFile) {
            this.secureFile = secureFile;
        }

        /** 读取 OracleXMLTypeStorage 上保存的 basicFile 标志。 */
        public boolean isBasicFile() {
            return basicFile;
        }

        /** 将 basicFile 标志保存在当前语法节点上，供访问该节点时读取。 */
        public void setBasicFile(boolean basicFile) {
            this.basicFile = basicFile;
        }

        /** 读取 OracleXMLTypeStorage 上保存的 clob 标志。 */
        public boolean isClob() {
            return clob;
        }

        /** 将 clob 标志保存在当前语法节点上，供访问该节点时读取。 */
        public void setClob(boolean clob) {
            this.clob = clob;
        }

        /** 读取 OracleXMLTypeStorage 上保存的 binaryXml 标志。 */
        public boolean isBinaryXml() {
            return binaryXml;
        }

        /** 将 binaryXml 标志保存在当前语法节点上，供访问该节点时读取。 */
        public void setBinaryXml(boolean binaryXml) {
            this.binaryXml = binaryXml;
        }

        /** 取得 lobParameters 对应的 OracleLobParameters 子结构。 */
        public OracleLobParameters getLobParameters() {
            return lobParameters;
        }

        /** 设置 lobParameters，并把传入子节点的父引用指向当前 OracleXMLTypeStorage，使其能回溯所属语法结构。 */
        public void setLobParameters(OracleLobParameters x) {
            if (x != null) {
                x.setParent(this);
            }
            this.lobParameters = x;
        }
    }
}
