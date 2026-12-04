package org.apache.commons.dbcp2;

import com.alibaba.druid.pool.DruidDataSource;

/** 向原连接池 API 的调用方提供 BasicDataSource 兼容入口。沿 DruidDataSource 可以看到具体的继承关系。 */
public class BasicDataSource extends DruidDataSource implements BasicDataSourceMBean {
    private static final long serialVersionUID = 1L;

}
