package org.apache.commons.dbcp;

/** 向原连接池 API 的调用方提供 ManagedBasicDataSource 兼容入口。沿 BasicDataSource 可以看到具体的继承关系。 */
public class ManagedBasicDataSource extends BasicDataSource implements BasicDataSourceMBean {
    private static final long serialVersionUID = 1L;

}
