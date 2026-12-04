package com.alibaba.druid.sql.ast;

/** 列举通用 SQL 节点的 ClusteringType 取值，包括 Range、Hash。 */
public enum ClusteringType {
    Range,
    Hash
}
