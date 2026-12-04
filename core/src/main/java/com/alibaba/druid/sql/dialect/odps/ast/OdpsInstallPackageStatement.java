package com.alibaba.druid.sql.dialect.odps.ast;

import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.dialect.odps.visitor.OdpsASTVisitor;

/** odps 方言的 INSTALL PACKAGE 语句节点，保存 packageName。 */
public class OdpsInstallPackageStatement extends OdpsStatementImpl {
    private SQLName packageName;

    /** 将当前 OdpsInstallPackageStatement 交给 OdpsASTVisitor。访问器要求继续时，依次访问 packageName，最后回调 endVisit。 */
    @Override
    protected void accept0(OdpsASTVisitor v) {
        if (v.visit(this)) {
            acceptChild(v, packageName);
        }
        v.endVisit(this);
    }

    /** 取得 packageName 对应的 SQLName 子结构。 */
    public SQLName getPackageName() {
        return packageName;
    }

    /** 设置 packageName，并把传入子节点的父引用指向当前 OdpsInstallPackageStatement，使其能回溯所属语法结构。 */
    public void setPackageName(SQLName x) {
        if (x != null) {
            x.setParent(this);
        }
        this.packageName = x;
    }
}
