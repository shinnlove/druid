package com.alibaba.druid.admin.servlet;

import com.alibaba.druid.admin.service.MonitorStatService;
import com.alibaba.druid.support.http.ResourceServlet;
import lombok.extern.slf4j.Slf4j;

import javax.servlet.ServletException;

/**
 * 独立管理应用的展示入口，接收页面发出的监控查询并交给管理服务处理。
 *
 * @author linchtech
 * @date 2020-09-16 11:10
 **/
@Slf4j
public class MonitorViewServlet extends ResourceServlet {
    private final MonitorStatService monitorStatService;

    /** 初始化 MonitorViewServlet，保存 monitorStatService。 */
    public MonitorViewServlet(MonitorStatService monitorStatService) {
        super("support/http/resources");
        this.monitorStatService = monitorStatService;
    }

    @Override
    public void init() throws ServletException {
        log.info("init MonitorViewServlet");
        super.init();
    }

    /** 由 monitorStatService.service 完成返回值计算。 */
    @Override
    protected String process(String url) {
        return monitorStatService.service(url);
    }

}
