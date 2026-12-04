package com.mchange.v2.c3p0;

import com.alibaba.druid.pool.DruidDataSourceC3P0Adapter;

/** 向原连接池 API 的调用方提供 ComboPooledDataSource 兼容入口。沿 DruidDataSourceC3P0Adapter 可以看到具体的继承关系。 */
public class ComboPooledDataSource extends DruidDataSourceC3P0Adapter implements PooledDataSource {
}
