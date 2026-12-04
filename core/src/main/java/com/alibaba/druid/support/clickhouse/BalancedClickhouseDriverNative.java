package com.alibaba.druid.support.clickhouse;

import com.github.housepower.jdbc.BalancedClickhouseDataSource;

import java.sql.Connection;
import java.sql.DriverPropertyInfo;
import java.sql.SQLException;
import java.sql.SQLFeatureNotSupportedException;
import java.util.Properties;
import java.util.logging.Logger;

public class BalancedClickhouseDriverNative implements java.sql.Driver {
    private final String url;
    private BalancedClickhouseDataSource dataSource;

    /** 初始化 BalancedClickhouseDriverNative，保存连接地址。 */
    public BalancedClickhouseDriverNative(final String url, Properties properties) {
        this.url = url;
        this.dataSource = new BalancedClickhouseDataSource(url, properties);
    }

    /** 处理 connect 时通过 getConnection 与关联对象交互。 */
    @Override
    public Connection connect(String url, Properties info) throws SQLException {
        if (!acceptsURL(url)) {
            throw new SQLException("TODO");
        }

        return dataSource.getConnection();
    }

    /** 由 this.url.equals 完成返回值计算。 */
    @Override
    public boolean acceptsURL(String url) throws SQLException {
        return this.url.equals(url);
    }

    @Override
    public DriverPropertyInfo[] getPropertyInfo(String url, Properties info) throws SQLException {
        return new DriverPropertyInfo[0];
    }

    @Override
    public int getMajorVersion() {
        return 0;
    }

    @Override
    public int getMinorVersion() {
        return 0;
    }

    @Override
    public boolean jdbcCompliant() {
        return false;
    }

    @Override
    public Logger getParentLogger() throws SQLFeatureNotSupportedException {
        return null;
    }
}
