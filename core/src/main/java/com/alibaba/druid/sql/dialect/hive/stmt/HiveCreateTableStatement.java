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
package com.alibaba.druid.sql.dialect.hive.stmt;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLObject;
import com.alibaba.druid.sql.ast.statement.SQLAssignItem;
import com.alibaba.druid.sql.ast.statement.SQLCreateTableStatement;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** hive 方言的 CREATE TABLE 语句节点，保存 skewedBy、skewedByOn、skewedByStoreAsDirectories 等。 */
public class HiveCreateTableStatement extends SQLCreateTableStatement {
    protected List<SQLExpr> skewedBy = new ArrayList<SQLExpr>();
    protected List<SQLExpr> skewedByOn = new ArrayList<SQLExpr>();
    protected boolean skewedByStoreAsDirectories;
    protected Map<String, SQLObject> serdeProperties = new LinkedHashMap<String, SQLObject>();

    protected boolean likeQuery; // for DLA

    protected List<SQLAssignItem> mappedBy = new ArrayList<SQLAssignItem>(1);
    protected SQLExpr intoBuckets;
    protected SQLExpr using;

    private boolean lbracketUse;
    private boolean rbracketUse;
    public HiveCreateTableStatement() {
        this.dbType = DbType.hive;
    }

    /** 初始化 HiveCreateTableStatement，保存数据库方言。 */
    public HiveCreateTableStatement(DbType dbType) {
        this.dbType = dbType;
    }

    /** 读取 HiveCreateTableStatement 上保存的 lbracketUse 标志。 */
    public boolean isLbracketUse() {
        return lbracketUse;
    }

    /** 将 lbracketUse 标志写入当前 HiveCreateTableStatement 实例。 */
    public void setLbracketUse(boolean lbracketUse) {
        this.lbracketUse = lbracketUse;
    }

    /** 读取 HiveCreateTableStatement 上保存的 rbracketUse 标志。 */
    public boolean isRbracketUse() {
        return rbracketUse;
    }

    /** 将 rbracketUse 标志写入当前 HiveCreateTableStatement 实例。 */
    public void setRbracketUse(boolean rbracketUse) {
        this.rbracketUse = rbracketUse;
    }

    /** 将当前 HiveCreateTableStatement 交给 SQLASTVisitor，子节点的遍历由 acceptChild 负责，最后回调 endVisit。 */
    protected void accept0(SQLASTVisitor v) {
        if (v.visit(this)) {
            acceptChild(v);
        }
        v.endVisit(this);
    }

    /** 依次把 skewedBy、skewedByOn、子项、intoBuckets 交给访问器，在当前节点内保持子项的遍历顺序。 */
    protected void acceptChild(SQLASTVisitor v) {
        super.acceptChild(v);

        acceptChild(v, skewedBy);
        acceptChild(v, skewedByOn);
        for (SQLObject item : serdeProperties.values()) {
            acceptChild(v, item);
        }
        acceptChild(v, intoBuckets);
    }

    /** 将当前节点内容复制到目标对象，intoBuckets、USING 子句使用各自的 clone 复制。 */
    public void cloneTo(HiveCreateTableStatement x) {
        super.cloneTo(x);
        for (SQLExpr item : skewedBy) {
            x.addSkewedBy(item.clone());
        }
        for (SQLExpr item : skewedByOn) {
            x.addSkewedByOn(item.clone());
        }
        for (Map.Entry<String, SQLObject> entry : serdeProperties.entrySet()) {
            SQLObject entryValue = entry.getValue().clone();
            entryValue.setParent(x);
            x.serdeProperties.put(entry.getKey(), entryValue);
        }

        x.setLikeQuery(this.likeQuery);

        if (mappedBy != null) {
            for (SQLAssignItem item : mappedBy) {
                SQLAssignItem item2 = item.clone();
                item2.setParent(this);
                x.mappedBy.add(item2);
            }
        }

        if (intoBuckets != null) {
            x.intoBuckets = intoBuckets.clone();
        }

        if (using != null) {
            x.setUsing(using.clone());
        }
    }

    /** 新建 HiveCreateTableStatement，交给 cloneTo 复制节点内容后返回。 */
    public HiveCreateTableStatement clone() {
        HiveCreateTableStatement x = new HiveCreateTableStatement();
        cloneTo(x);
        return x;
    }

    /** 返回对象持有的 skewedBy 集合，调用方取得的是同一个容器引用。 */
    public List<SQLExpr> getSkewedBy() {
        return skewedBy;
    }

    /** 追加 skewedBy，并把传入子节点的父引用指向当前 HiveCreateTableStatement，使其能回溯所属语法结构。 */
    public void addSkewedBy(SQLExpr item) {
        item.setParent(this);
        this.skewedBy.add(item);
    }

    /** 返回对象持有的 skewedByOn 集合，调用方取得的是同一个容器引用。 */
    public List<SQLExpr> getSkewedByOn() {
        return skewedByOn;
    }

    /** 追加 skewedByOn，并把传入子节点的父引用指向当前 HiveCreateTableStatement，使其能回溯所属语法结构。 */
    public void addSkewedByOn(SQLExpr item) {
        item.setParent(this);
        this.skewedByOn.add(item);
    }

    /** 将 skewedByStoreAsDirectories 标志写入当前 HiveCreateTableStatement 实例。 */
    public void setSkewedByStoreAsDirectories(boolean skewedByStoreAsDirectories) {
        this.skewedByStoreAsDirectories = skewedByStoreAsDirectories;
    }

    /** 读取 HiveCreateTableStatement 上保存的 skewedByStoreAsDirectories 标志。 */
    public boolean isSkewedByStoreAsDirectories() {
        return skewedByStoreAsDirectories;
    }

    /** 返回对象持有的 serdeProperties 映射，调用方取得的是同一个容器引用。 */
    public Map<String, SQLObject> getSerdeProperties() {
        return serdeProperties;
    }

    /** 读取 HiveCreateTableStatement 上保存的 likeQuery 标志。 */
    public boolean isLikeQuery() {
        return likeQuery;
    }

    /** 更新 likeQuery，同一字段也在 cloneTo 中使用。 */
    public void setLikeQuery(boolean likeQuery) {
        this.likeQuery = likeQuery;
    }

    /** 返回对象持有的 mappedBy 集合，调用方取得的是同一个容器引用。 */
    public List<SQLAssignItem> getMappedBy() {
        return mappedBy;
    }

    /** 向调用方提供当前对象持有的 SQLExpr，底层引用保存在 intoBuckets。 */
    public SQLExpr getIntoBuckets() {
        return intoBuckets;
    }

    /** 用传入的 SQLExpr 替换当前 IntoBuckets 属性引用。 */
    public void setIntoBuckets(SQLExpr intoBuckets) {
        this.intoBuckets = intoBuckets;
    }

    /** 读取 USING 子句，结果来自当前对象的 using 字段。 */
    public SQLExpr getUsing() {
        return using;
    }

    /** 设置 USING 子句，并把传入子节点的父引用指向当前 HiveCreateTableStatement，使其能回溯所属语法结构。 */
    public void setUsing(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.using = x;
    }
}
