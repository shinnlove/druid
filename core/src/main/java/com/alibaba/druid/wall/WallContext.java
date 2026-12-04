/*
 * Copyright 1999-2018 Alibaba Group Holding Ltd.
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
package com.alibaba.druid.wall;

import com.alibaba.druid.DbType;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class WallContext {
    private static final ThreadLocal<WallContext> contextLocal = new ThreadLocal<WallContext>();

    private WallSqlStat sqlStat;
    private Map<String, WallSqlTableStat> tableStats;
    private Map<String, WallSqlFunctionStat> functionStats;
    private final DbType dbType;
    private int commentCount;
    private int warnings;
    private int unionWarnings;
    private int updateNoneConditionWarnings;
    private int deleteNoneConditionWarnings;
    private int likeNumberWarnings;

    private List<WallUpdateCheckItem> wallUpdateCheckItems;

    /** 以 DbType.of(dbType) 委托给同类构造入口，复用其初始化逻辑。 */
    public WallContext(String dbType) {
        this(DbType.of(dbType));
    }

    /** 初始化 WallContext，保存数据库方言。 */
    public WallContext(DbType dbType) {
        this.dbType = dbType;
    }

    public void incrementFunctionInvoke(String tableName) {
        if (functionStats == null) {
            functionStats = new HashMap<String, WallSqlFunctionStat>();
        }

        String lowerCaseName = tableName.toLowerCase();

        WallSqlFunctionStat stat = functionStats.get(lowerCaseName);
        if (stat == null) {
            if (functionStats.size() > 100) {
                return;
            }

            stat = new WallSqlFunctionStat();
            functionStats.put(tableName, stat);
        }

        stat.incrementInvokeCount();
    }

    public WallSqlTableStat getTableStat(String tableName) {
        if (tableStats == null) {
            tableStats = new HashMap<String, WallSqlTableStat>(2);
        }

        String lowerCaseName = tableName.toLowerCase();

        WallSqlTableStat stat = tableStats.get(lowerCaseName);
        if (stat == null) {
            if (tableStats.size() > 100) {
                return null;
            }

            stat = new WallSqlTableStat();
            tableStats.put(tableName, stat);
        }
        return stat;
    }

    /** 构造 WallContext 时会创建 WallContext。 */
    public static WallContext createIfNotExists(DbType dbType) {
        WallContext context = contextLocal.get();
        if (context == null) {
            context = new WallContext(dbType);
            contextLocal.set(context);
        }
        return context;
    }

    /** 复用同名重载，实际传入 DbType.of(dbType)。 */
    public static WallContext create(String dbType) {
        return create(DbType.of(dbType));
    }

    /** 构造 WallContext 时会创建 WallContext。 */
    public static WallContext create(DbType dbType) {
        WallContext context = new WallContext(dbType);
        contextLocal.set(context);
        return context;
    }

    /** 由 contextLocal.get 完成返回值计算。 */
    public static WallContext current() {
        return contextLocal.get();
    }

    /** 通过 contextLocal.remove 更新内部集合。 */
    public static void clearContext() {
        contextLocal.remove();
    }

    /** 由 contextLocal.set 完成当前操作。 */
    public static void setContext(WallContext context) {
        contextLocal.set(context);
    }

    /** 读取 SQL 统计对象，结果来自当前对象的 sqlStat 字段。 */
    public WallSqlStat getSqlStat() {
        return sqlStat;
    }

    /** 更新 SQL 统计对象，后续读取使用当前字段 sqlStat。 */
    public void setSqlStat(WallSqlStat sqlStat) {
        this.sqlStat = sqlStat;
    }

    /** 返回对象持有的 tableStats 映射，调用方取得的是同一个容器引用。 */
    public Map<String, WallSqlTableStat> getTableStats() {
        return tableStats;
    }

    /** 返回对象持有的 functionStats 映射，调用方取得的是同一个容器引用。 */
    public Map<String, WallSqlFunctionStat> getFunctionStats() {
        return functionStats;
    }

    /** 读取数据库方言，结果来自当前对象的 dbType 字段。 */
    public DbType getDbType() {
        return dbType;
    }

    /** 读取 commentCount 计数，结果来自当前对象的 commentCount 字段。 */
    public int getCommentCount() {
        return commentCount;
    }

    /** 累计 warnings，更新 WallContext 上的本次统计。 */
    public void incrementCommentCount() {
        if (this.commentCount == 0) {
            this.warnings++;
        }
        this.commentCount++;
    }

    /** 返回 warnings 字段，同一属性也由 incrementCommentCount、incrementWarnings 等访问。 */
    public int getWarnings() {
        return warnings;
    }

    /** 累计 warnings，更新 WallContext 上的本次统计。 */
    public void incrementWarnings() {
        this.warnings++;
    }

    /** 读取 WallContext 保存的 likeNumberWarnings 数值。 */
    public int getLikeNumberWarnings() {
        return likeNumberWarnings;
    }

    /** 累计 warnings，更新 WallContext 上的本次统计。 */
    public void incrementLikeNumberWarnings() {
        if (likeNumberWarnings == 0) {
            this.warnings++;
        }
        likeNumberWarnings++;
    }

    /** 返回 unionWarnings 字段，同一属性也由 incrementUnionWarnings 访问。 */
    public int getUnionWarnings() {
        return unionWarnings;
    }

    /** 累计 unionWarnings，更新 WallContext 上的本次统计。 */
    public void incrementUnionWarnings() {
        if (this.unionWarnings == 0) {
            this.incrementWarnings();
        }
        this.unionWarnings++;
    }

    /** 返回 updateNoneConditionWarnings 字段，同一属性也由 incrementUpdateNoneConditionWarnings 访问。 */
    public int getUpdateNoneConditionWarnings() {
        return updateNoneConditionWarnings;
    }

    public void incrementUpdateNoneConditionWarnings() {
        // if (this.updateNoneConditionWarnings == 0) {
        // this.incrementWarnings();
        // }
        this.updateNoneConditionWarnings++;
    }

    /** 返回 deleteNoneConditionWarnings 字段，同一属性也由 incrementDeleteNoneConditionWarnings 访问。 */
    public int getDeleteNoneConditionWarnings() {
        return deleteNoneConditionWarnings;
    }

    public void incrementDeleteNoneConditionWarnings() {
        // if (this.deleteNoneConditionWarnings == 0) {
        // this.incrementWarnings();
        // }
        this.deleteNoneConditionWarnings++;
    }

    /** 返回对象持有的 wallUpdateCheckItems 集合，调用方取得的是同一个容器引用。 */
    public List<WallUpdateCheckItem> getWallUpdateCheckItems() {
        return wallUpdateCheckItems;
    }

    /** 将 wallUpdateCheckItems 切换为传入的集合引用，元素沿用调用方传入的实例。 */
    public void setWallUpdateCheckItems(List<WallUpdateCheckItem> wallUpdateCheckItems) {
        this.wallUpdateCheckItems = wallUpdateCheckItems;
    }
}
