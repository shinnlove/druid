package org.apache.commons.dbcp;

import javax.sql.DataSource;

import java.util.Properties;

/** 向原连接池 API 的调用方提供 ManagedBasicDataSourceFactory 兼容入口。沿 BasicDataSourceFactory 可以看到具体的继承关系。 */
public class ManagedBasicDataSourceFactory extends BasicDataSourceFactory {
    /** 构造 DataSource 时会创建 ManagedBasicDataSource。 */
    public static DataSource createDataSource(Properties properties) throws Exception {
        ManagedBasicDataSource dataSource = new ManagedBasicDataSource();
        config(dataSource, properties);
        return dataSource;
    }

    /** 构造 DataSource 时会创建 ManagedBasicDataSource。 */
    protected DataSource createDataSourceInternal(Properties properties) throws Exception {
        ManagedBasicDataSource dataSource = new ManagedBasicDataSource();
        config(dataSource, properties);
        return dataSource;
    }
}
