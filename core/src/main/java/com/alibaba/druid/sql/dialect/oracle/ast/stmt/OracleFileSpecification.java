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

import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.dialect.oracle.ast.OracleSQLObjectImpl;
import com.alibaba.druid.sql.dialect.oracle.visitor.OracleASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** oracle 方言的 FILE SPECIFICATION 语法节点，保存 fileNames、size、autoExtendOff 等。 */
public class OracleFileSpecification extends OracleSQLObjectImpl {
    private List<SQLExpr> fileNames = new ArrayList<SQLExpr>();

    private SQLExpr size;

    private boolean autoExtendOff;

    private SQLExpr autoExtendOn;

    /** 将当前 OracleFileSpecification 交给 OracleASTVisitor。访问器要求继续时，依次访问 fileNames、size、autoExtendOn，最后回调 endVisit。 */
    @Override
    public void accept0(OracleASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, fileNames);
            acceptChild(visitor, size);
            acceptChild(visitor, autoExtendOn);
        }
        visitor.endVisit(this);
    }

    /** 取得 autoExtendOn 对应的 SQLExpr 子结构。 */
    public SQLExpr getAutoExtendOn() {
        return autoExtendOn;
    }

    /** 把传入的 SQLExpr 直接保存为 autoExtendOn。 */
    public void setAutoExtendOn(SQLExpr autoExtendOn) {
        this.autoExtendOn = autoExtendOn;
    }

    /** 取得 size 对应的 SQLExpr 子结构。 */
    public SQLExpr getSize() {
        return size;
    }

    /** 把传入的 SQLExpr 直接保存为 size。 */
    public void setSize(SQLExpr size) {
        this.size = size;
    }

    /** 读取 OracleFileSpecification 上保存的 autoExtendOff 标志。 */
    public boolean isAutoExtendOff() {
        return autoExtendOff;
    }

    /** 将 autoExtendOff 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setAutoExtendOff(boolean autoExtendOff) {
        this.autoExtendOff = autoExtendOff;
    }

    /** 返回对象持有的 fileNames 集合，调用方取得的是同一个容器引用。 */
    public List<SQLExpr> getFileNames() {
        return fileNames;
    }

    /** 将 fileNames 切换为传入的集合引用，元素沿用调用方传入的实例。 */
    public void setFileNames(List<SQLExpr> fileNames) {
        this.fileNames = fileNames;
    }

}
