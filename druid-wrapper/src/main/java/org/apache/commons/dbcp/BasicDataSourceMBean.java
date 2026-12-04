package org.apache.commons.dbcp;

import com.alibaba.druid.pool.DruidDataSourceMBean;

/** 暴露 BasicDataSource 的 JMX 管理契约。 */
public interface BasicDataSourceMBean extends DruidDataSourceMBean {
}
