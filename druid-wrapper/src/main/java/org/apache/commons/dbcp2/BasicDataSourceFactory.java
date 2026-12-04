package org.apache.commons.dbcp2;

import com.alibaba.druid.pool.DruidDataSourceFactory;

import java.util.Properties;

/** 向原连接池 API 的调用方提供 BasicDataSourceFactory 兼容入口。沿 DruidDataSourceFactory 可以看到具体的继承关系。 */
public class BasicDataSourceFactory extends DruidDataSourceFactory {
    /** 构造 BasicDataSource 时会创建 BasicDataSource。 */
    public static BasicDataSource createDataSource(Properties properties) throws Exception {
        BasicDataSource dataSource = new BasicDataSource();
        config(dataSource, properties);
        return dataSource;
    }

    /** 构造 BasicDataSource 时会创建 BasicDataSource。 */
    protected BasicDataSource createDataSourceInternal(Properties properties) throws Exception {
        BasicDataSource dataSource = new BasicDataSource();
        config(dataSource, properties);
        return dataSource;
    }
}
