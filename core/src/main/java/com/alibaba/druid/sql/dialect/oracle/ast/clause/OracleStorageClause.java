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
import com.alibaba.druid.sql.dialect.oracle.ast.OracleSQLObjectImpl;
import com.alibaba.druid.sql.dialect.oracle.visitor.OracleASTVisitor;

/** oracle 方言的 STORAGE 语法节点，保存 initial、next、minExtents 等。 */
public class OracleStorageClause extends OracleSQLObjectImpl {
    private SQLExpr initial;
    private SQLExpr next;
    private SQLExpr minExtents;
    private SQLExpr maxExtents;
    private SQLExpr maxSize;
    private SQLExpr pctIncrease;
    private SQLExpr freeLists;
    private SQLExpr freeListGroups;
    private SQLExpr bufferPool;
    private SQLExpr objno;
    private FlashCacheType flashCache;
    private FlashCacheType cellFlashCache;

    /** 构造 OracleStorageClause 的副本，initial、next、minExtents 等使用各自的 clone 复制。 */
    public OracleStorageClause clone() {
        OracleStorageClause x = new OracleStorageClause();
        if (initial != null) {
            x.setInitial(initial.clone());
        }
        if (next != null) {
            x.setNext(next.clone());
        }
        if (minExtents != null) {
            x.setMinExtents(minExtents.clone());
        }
        if (maxExtents != null) {
            x.setMinExtents(maxExtents.clone());
        }
        if (maxSize != null) {
            x.setMaxSize(maxSize.clone());
        }
        if (pctIncrease != null) {
            x.setPctIncrease(pctIncrease.clone());
        }
        if (freeLists != null) {
            x.setFreeLists(freeLists.clone());
        }
        if (freeListGroups != null) {
            x.setFreeListGroups(freeListGroups.clone());
        }
        if (bufferPool != null) {
            x.setBufferPool(bufferPool.clone());
        }
        if (objno != null) {
            x.setObjno(objno.clone());
        }
        x.flashCache = flashCache;
        x.cellFlashCache = cellFlashCache;
        return x;
    }

    /** 将当前 OracleStorageClause 交给 OracleASTVisitor。访问器要求继续时，依次访问 initial、next、minExtents、maxExtents 等，最后回调 endVisit。 */
    @Override
    public void accept0(OracleASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, initial);
            acceptChild(visitor, next);
            acceptChild(visitor, minExtents);
            acceptChild(visitor, maxExtents);
            acceptChild(visitor, maxSize);
            acceptChild(visitor, pctIncrease);
            acceptChild(visitor, freeLists);
            acceptChild(visitor, freeListGroups);
            acceptChild(visitor, bufferPool);
            acceptChild(visitor, objno);
        }
        visitor.endVisit(this);
    }

    /** 取得 maxSize 对应的 SQLExpr 子结构。 */
    public SQLExpr getMaxSize() {
        return maxSize;
    }

    /** 把传入的 SQLExpr 直接保存为 maxSize。 */
    public void setMaxSize(SQLExpr maxSize) {
        this.maxSize = maxSize;
    }

    /** 取得 flashCache 的 FlashCacheType 表示，供解析后的节点读取使用。 */
    public FlashCacheType getFlashCache() {
        return flashCache;
    }

    /** 用传入的 FlashCacheType 替换当前 FlashCache 属性引用。 */
    public void setFlashCache(FlashCacheType flashCache) {
        this.flashCache = flashCache;
    }

    /** 取得 cellFlashCache 的 FlashCacheType 表示，供解析后的节点读取使用。 */
    public FlashCacheType getCellFlashCache() {
        return cellFlashCache;
    }

    /** 用传入的 FlashCacheType 替换当前 CellFlashCache 属性引用。 */
    public void setCellFlashCache(FlashCacheType cellFlashCache) {
        this.cellFlashCache = cellFlashCache;
    }

    /** 取得 pctIncrease 对应的 SQLExpr 子结构。 */
    public SQLExpr getPctIncrease() {
        return pctIncrease;
    }

    /** 把传入的 SQLExpr 直接保存为 pctIncrease。 */
    public void setPctIncrease(SQLExpr pctIncrease) {
        this.pctIncrease = pctIncrease;
    }

    /** 取得 next 对应的 SQLExpr 子结构。 */
    public SQLExpr getNext() {
        return next;
    }

    /** 把传入的 SQLExpr 直接保存为 next。 */
    public void setNext(SQLExpr next) {
        this.next = next;
    }

    /** 取得 minExtents 对应的 SQLExpr 子结构。 */
    public SQLExpr getMinExtents() {
        return minExtents;
    }

    /** 把传入的 SQLExpr 直接保存为 minExtents。 */
    public void setMinExtents(SQLExpr minExtents) {
        this.minExtents = minExtents;
    }

    /** 取得 maxExtents 对应的 SQLExpr 子结构。 */
    public SQLExpr getMaxExtents() {
        return maxExtents;
    }

    /** 把传入的 SQLExpr 直接保存为 maxExtents。 */
    public void setMaxExtents(SQLExpr maxExtents) {
        this.maxExtents = maxExtents;
    }

    /** 取得 objno 对应的 SQLExpr 子结构。 */
    public SQLExpr getObjno() {
        return objno;
    }

    /** 把传入的 SQLExpr 直接保存为 objno。 */
    public void setObjno(SQLExpr objno) {
        this.objno = objno;
    }

    /** 取得 initial 对应的 SQLExpr 子结构。 */
    public SQLExpr getInitial() {
        return initial;
    }

    /** 把传入的 SQLExpr 直接保存为 initial。 */
    public void setInitial(SQLExpr initial) {
        this.initial = initial;
    }

    /** 取得 freeLists 对应的 SQLExpr 子结构。 */
    public SQLExpr getFreeLists() {
        return freeLists;
    }

    /** 把传入的 SQLExpr 直接保存为 freeLists。 */
    public void setFreeLists(SQLExpr freeLists) {
        this.freeLists = freeLists;
    }

    /** 取得 freeListGroups 对应的 SQLExpr 子结构。 */
    public SQLExpr getFreeListGroups() {
        return freeListGroups;
    }

    /** 把传入的 SQLExpr 直接保存为 freeListGroups。 */
    public void setFreeListGroups(SQLExpr freeListGroups) {
        this.freeListGroups = freeListGroups;
    }

    /** 取得 bufferPool 对应的 SQLExpr 子结构。 */
    public SQLExpr getBufferPool() {
        return bufferPool;
    }

    /** 把传入的 SQLExpr 直接保存为 bufferPool。 */
    public void setBufferPool(SQLExpr bufferPool) {
        this.bufferPool = bufferPool;
    }

    /** 列举 oracle 方言节点的 FlashCacheType 取值，包括 KEEP、NONE、DEFAULT。 */
    public static enum FlashCacheType {
        KEEP, NONE, DEFAULT
    }

}
