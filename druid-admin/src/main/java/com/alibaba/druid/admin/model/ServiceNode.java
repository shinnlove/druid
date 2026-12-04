package com.alibaba.druid.admin.model;

import lombok.Data;

/**
 * 管理端使用 ServiceNode 承载实例或监控结果，字段包括 id、port、address 等。
 *
 * @author linchtech
 * @date 2020-09-16 14:08
 **/
@Data
public class ServiceNode {
    private String id;

    private Integer port;

    private String address;

    private String serviceName;

}
