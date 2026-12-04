package org.apache.commons.dbcp;

import com.alibaba.druid.pool.DruidDataSourceFactory;

import javax.sql.DataSource;

import java.util.Properties;

/** 向原连接池 API 的调用方提供 BasicDataSourceFactory 兼容入口。沿 DruidDataSourceFactory 可以看到具体的继承关系。 */
public class BasicDataSourceFactory extends DruidDataSourceFactory {
    /** 构造 DataSource 时会创建 BasicDataSource。 */
    public static DataSource createDataSource(Properties properties) throws Exception {
        BasicDataSource dataSource = new BasicDataSource();
        config(dataSource, properties);
        return dataSource;
    }

    /** 构造 DataSource 时会创建 BasicDataSource。 */
    protected DataSource createDataSourceInternal(Properties properties) throws Exception {
        BasicDataSource dataSource = new BasicDataSource();
        config(dataSource, properties);
        return dataSource;
    }
}
