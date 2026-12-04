/*
 * Copyright 1999-2018 Alibaba Group Holding Ltd.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.alibaba.druid.support.monitor;

import com.alibaba.druid.pool.DruidDataSource;
import com.alibaba.druid.pool.DruidDataSourceStatValue;
import com.alibaba.druid.stat.DruidDataSourceStatManager;
import com.alibaba.druid.stat.JdbcSqlStatValue;
import com.alibaba.druid.support.http.stat.WebAppStat;
import com.alibaba.druid.support.http.stat.WebAppStatManager;
import com.alibaba.druid.support.http.stat.WebAppStatValue;
import com.alibaba.druid.support.http.stat.WebURIStatValue;
import com.alibaba.druid.support.logging.Log;
import com.alibaba.druid.support.logging.LogFactory;
import com.alibaba.druid.support.monitor.dao.MonitorDao;
import com.alibaba.druid.support.spring.stat.SpringMethodStatValue;
import com.alibaba.druid.support.spring.stat.SpringStat;
import com.alibaba.druid.support.spring.stat.SpringStatManager;
import com.alibaba.druid.util.StringUtils;
import com.alibaba.druid.util.Utils;
import com.alibaba.druid.wall.WallProviderStatValue;

import java.lang.management.ManagementFactory;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.util.*;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

import static com.alibaba.druid.util.Utils.getBoolean;
import static com.alibaba.druid.util.Utils.getInteger;

/** 可选的定时采集入口。采集 SQL 时枚举进程内数据源并读取可重置的统计快照，再交给 DAO 保存。 */
public class MonitorClient {
    private static final Log LOG = LogFactory.getLog(MonitorClient.class);

    private static final long DEFAULT_TIME_BETWEEN_COLLECT = 60 * 5;

    private ScheduledExecutorService scheduler;
    private int schedulerThreadSize = 1;

    private long timeBetweenSqlCollect = DEFAULT_TIME_BETWEEN_COLLECT;
    private long timeBetweenSpringCollect = DEFAULT_TIME_BETWEEN_COLLECT;
    private long timeBetweenWebUriCollect = DEFAULT_TIME_BETWEEN_COLLECT;
    private TimeUnit timeUnit = TimeUnit.SECONDS;

    private boolean collectSqlEnable = true;
    private boolean collectSqlWallEnable = true;
    private boolean collectSpringMethodEnable = true;
    private boolean collectWebAppEnable = true;
    private boolean collectWebURIEnable = true;

    private MonitorDao dao;

    private String domain;
    private String app;
    private String cluster;
    private String host;
    private String ip;
    private int pid;

    public MonitorClient() {
        String name = ManagementFactory.getRuntimeMXBean().getName();

        String[] items = name.split("@");

        pid = Integer.parseInt(items[0]);
        host = items[1];
        ip = getLocalIPAddress().getHostAddress();

        configFromProperty(System.getProperties());
    }

    public void configFromProperty(Properties properties) {
        {
            Integer value = getInteger(properties, "druid.monitor.client.schedulerThreadSize");
            if (value != null) {
                this.setSchedulerThreadSize(value);
            }
        }

        {
            Integer value = getInteger(properties, "druid.monitor.client.timeBetweenSqlCollect");
            if (value != null) {
                this.setTimeBetweenSqlCollect(value);
            }
        }
        {
            Integer value = getInteger(properties, "druid.monitor.client.timeBetweenSpringCollect");
            if (value != null) {
                this.setTimeBetweenSpringCollect(value);
            }
        }
        {
            Integer value = getInteger(properties, "druid.monitor.client.timeBetweenWebUriCollect");
            if (value != null) {
                this.setTimeBetweenWebUriCollect(value);
            }
        }

        {
            Boolean value = getBoolean(properties, "druid.monitor.client.collectSqlEnable");
            if (value != null) {
                this.setCollectSqlEnable(value);
            }
        }

        {
            Boolean value = getBoolean(properties, "druid.monitor.client.collectSqlWallEnable");
            if (value != null) {
                this.setCollectSqlWallEnable(value);
            }
        }

        {
            Boolean value = getBoolean(properties, "druid.monitor.client.collectSpringMethodEnable");
            if (value != null) {
                this.setCollectSpringMethodEnable(value);
            }
        }

        {
            Boolean value = getBoolean(properties, "druid.monitor.client.collectWebAppEnable");
            if (value != null) {
                this.setCollectWebAppEnable(value);
            }
        }

        {
            Boolean value = getBoolean(properties, "druid.monitor.client.collectWebURIEnable");
            if (value != null) {
                this.setCollectWebURIEnable(value);
            }
        }
        {
            domain = properties.getProperty("druid.monitor.domain");
            if (StringUtils.isEmpty(domain)) {
                domain = "default";
            }
        }

        {
            app = properties.getProperty("druid.monitor.app");
            if (StringUtils.isEmpty(app)) {
                app = "default";
            }
        }

        {
            cluster = properties.getProperty("druid.monitor.cluster");
            if (StringUtils.isEmpty(cluster)) {
                cluster = "default";
            }
        }
    }

    public void stop() {
    }

    public void start() {
        checkInst();

        if (scheduler == null) {
            scheduler = new ScheduledThreadPoolExecutor(schedulerThreadSize);
        }

        scheduler.scheduleAtFixedRate(new Runnable() {
            @Override
            public void run() {
                collectSql();
            }
        }, timeBetweenSqlCollect, timeBetweenSqlCollect, timeUnit);

        scheduler.scheduleAtFixedRate(new Runnable() {
            @Override
            public void run() {
                collectSpringMethod();
            }
        }, timeBetweenSpringCollect, timeBetweenSpringCollect, timeUnit);

        scheduler.scheduleAtFixedRate(new Runnable() {
            @Override
            public void run() {
                collectWebURI();
            }
        }, timeBetweenWebUriCollect, timeBetweenWebUriCollect, timeUnit);
    }

    /** 向调用方提供当前对象持有的 ScheduledExecutorService，底层引用保存在 scheduler。 */
    public ScheduledExecutorService getScheduler() {
        return scheduler;
    }

    /** 用传入的 ScheduledExecutorService 替换当前 Scheduler 属性引用。 */
    public void setScheduler(ScheduledExecutorService scheduler) {
        this.scheduler = scheduler;
    }

    public void checkInst() {
        try {
            dao.insertAppIfNotExits(domain, app);

            dao.insertClusterIfNotExits(domain, app, cluster);

            dao.insertOrUpdateInstance(domain, app, cluster, host, ip, Utils.getStartTime(), pid);
        } catch (Exception ex) {
            LOG.error("checkInst error", ex);
        }
    }

    /** 按采集开关枚举当前进程的 Druid 数据源。SQL 统计使用 getStatValueAndReset 取得采样值。收集结果附上环境维度交给 DAO。 */
    @SuppressWarnings("resource")
    public void collectSql() {
        if ((!collectSqlEnable) && !collectSqlWallEnable) {
            return;
        }

        Set<Object> dataSources = DruidDataSourceStatManager.getInstances().keySet();

        List<DruidDataSourceStatValue> statValueList = new ArrayList<DruidDataSourceStatValue>(dataSources.size());
        List<WallProviderStatValue> wallStatValueList = new ArrayList<WallProviderStatValue>();

        for (Object item : dataSources) {
            if (!(item instanceof DruidDataSource)) {
                continue;
            }

            DruidDataSource dataSource = (DruidDataSource) item;

            if (collectSqlEnable) {
                DruidDataSourceStatValue statValue = dataSource.getStatValueAndReset();
                statValueList.add(statValue);
            }

            if (collectSqlWallEnable) {
                WallProviderStatValue wallStatValue = dataSource.getWallStatValue(true);
                if (wallStatValue != null && wallStatValue.getCheckCount() > 0) {
                    wallStatValueList.add(wallStatValue);
                }
            }
        }

        MonitorContext ctx = createContext();

        if (statValueList.size() > 0) {
            dao.saveSql(ctx, statValueList);
        }

        if (wallStatValueList.size() > 0) {
            dao.saveSqlWall(ctx, wallStatValueList);
        }
    }

    /** 构造 MonitorContext 时会创建 MonitorContext、Date。 */
    private MonitorContext createContext() {
        MonitorContext ctx = new MonitorContext();

        ctx.setDomain(domain);
        ctx.setApp(app);
        ctx.setCluster(cluster);

        ctx.setCollectTime(new Date());
        ctx.setPID(pid);
        ctx.setHost(host);
        ctx.setCollectTime(Utils.getStartTime());
        return ctx;
    }

    /** 按 SpringStat 等对象类型分派，相关处理可继续读 createContext。 */
    private void collectSpringMethod() {
        if (!collectSpringMethodEnable) {
            return;
        }

        List<SpringMethodStatValue> statValueList = new ArrayList<SpringMethodStatValue>();

        Set<Object> stats = SpringStatManager.getInstance().getSpringStatSet();

        for (Object item : stats) {
            if (!(item instanceof SpringStat)) {
                continue;
            }

            SpringStat sprintStat = (SpringStat) item;
            statValueList.addAll(sprintStat.getStatList(true));
        }

        if (statValueList.size() > 0) {
            MonitorContext ctx = createContext();
            dao.saveSpringMethod(ctx, statValueList);
        }
    }

    /** 按 WebAppStat 等对象类型分派，相关处理可继续读 createContext。 */
    private void collectWebURI() {
        if ((!collectWebAppEnable) && !collectWebURIEnable) {
            return;
        }

        List<WebURIStatValue> webURIValueList = new ArrayList<WebURIStatValue>();
        List<WebAppStatValue> webAppStatValueList = new ArrayList<WebAppStatValue>();

        Set<Object> stats = WebAppStatManager.getInstance().getWebAppStatSet();

        for (Object item : stats) {
            if (!(item instanceof WebAppStat)) {
                continue;
            }

            WebAppStat webAppStat = (WebAppStat) item;

            if (collectWebAppEnable) {
                WebAppStatValue webAppStatValue = webAppStat.getStatValue(true);
                webAppStatValueList.add(webAppStatValue);
            }

            if (collectWebURIEnable) {
                webURIValueList.addAll(webAppStat.getURIStatValueList(true));
            }
        }

        MonitorContext ctx = createContext();

        if (webURIValueList.size() > 0) {
            dao.saveWebURI(ctx, webURIValueList);
        }

        if (webAppStatValueList.size() > 0) {
            dao.saveWebApp(ctx, webAppStatValueList);
        }
    }

    /** 由 dao.loadSqlList 完成返回值计算。 */
    public List<JdbcSqlStatValue> loadSqlList(Map<String, Object> filters) {
        return dao.loadSqlList(filters);
    }

    /** 向调用方提供当前对象持有的 MonitorDao，底层引用保存在 dao。 */
    public MonitorDao getDao() {
        return dao;
    }

    /** 用传入的 MonitorDao 替换当前 Dao 属性引用。 */
    public void setDao(MonitorDao dao) {
        this.dao = dao;
    }

    /** 读取 MonitorClient 保存的 timeBetweenSqlCollect 数值。 */
    public long getTimeBetweenSqlCollect() {
        return timeBetweenSqlCollect;
    }

    /** 将 timeBetweenSqlCollect 数值写入当前 MonitorClient 实例。 */
    public void setTimeBetweenSqlCollect(long timeBetweenSqlCollect) {
        this.timeBetweenSqlCollect = timeBetweenSqlCollect;
    }

    /** 读取 MonitorClient 保存的 timeBetweenSpringCollect 数值。 */
    public long getTimeBetweenSpringCollect() {
        return timeBetweenSpringCollect;
    }

    /** 将 timeBetweenSpringCollect 数值写入当前 MonitorClient 实例。 */
    public void setTimeBetweenSpringCollect(long timeBetweenSpringCollect) {
        this.timeBetweenSpringCollect = timeBetweenSpringCollect;
    }

    /** 读取 MonitorClient 保存的 timeBetweenWebUriCollect 数值。 */
    public long getTimeBetweenWebUriCollect() {
        return timeBetweenWebUriCollect;
    }

    /** 将 timeBetweenWebUriCollect 数值写入当前 MonitorClient 实例。 */
    public void setTimeBetweenWebUriCollect(long timeBetweenWebUriCollect) {
        this.timeBetweenWebUriCollect = timeBetweenWebUriCollect;
    }

    /** 向调用方提供当前对象持有的 TimeUnit，底层引用保存在 timeUnit。 */
    public TimeUnit getTimeUnit() {
        return timeUnit;
    }

    /** 用传入的 TimeUnit 替换当前 TimeUnit 属性引用。 */
    public void setTimeUnit(TimeUnit timeUnit) {
        this.timeUnit = timeUnit;
    }

    /** 读取 collectSqlEnable 开关，结果来自当前对象的 collectSqlEnable 字段。 */
    public boolean isCollectSqlEnable() {
        return collectSqlEnable;
    }

    /** 更新 collectSqlEnable 开关，后续读取使用当前字段 collectSqlEnable。 */
    public void setCollectSqlEnable(boolean collectSqlEnable) {
        this.collectSqlEnable = collectSqlEnable;
    }

    /** 读取 collectSqlWallEnable 开关，结果来自当前对象的 collectSqlWallEnable 字段。 */
    public boolean isCollectSqlWallEnable() {
        return collectSqlWallEnable;
    }

    /** 更新 collectSqlWallEnable 开关，后续读取使用当前字段 collectSqlWallEnable。 */
    public void setCollectSqlWallEnable(boolean collectSqlWallEnable) {
        this.collectSqlWallEnable = collectSqlWallEnable;
    }

    /** 读取 collectSpringMethodEnable 开关，结果来自当前对象的 collectSpringMethodEnable 字段。 */
    public boolean isCollectSpringMethodEnable() {
        return collectSpringMethodEnable;
    }

    /** 更新 collectSpringMethodEnable 开关，后续读取使用当前字段 collectSpringMethodEnable。 */
    public void setCollectSpringMethodEnable(boolean collectSpringMethodEnable) {
        this.collectSpringMethodEnable = collectSpringMethodEnable;
    }

    /** 读取 collectWebAppEnable 开关，结果来自当前对象的 collectWebAppEnable 字段。 */
    public boolean isCollectWebAppEnable() {
        return collectWebAppEnable;
    }

    /** 更新 collectWebAppEnable 开关，后续读取使用当前字段 collectWebAppEnable。 */
    public void setCollectWebAppEnable(boolean collectWebAppEnable) {
        this.collectWebAppEnable = collectWebAppEnable;
    }

    /** 读取 collectWebURIEnable 开关，结果来自当前对象的 collectWebURIEnable 字段。 */
    public boolean isCollectWebURIEnable() {
        return collectWebURIEnable;
    }

    /** 更新 collectWebURIEnable 开关，后续读取使用当前字段 collectWebURIEnable。 */
    public void setCollectWebURIEnable(boolean collectWebURIEnable) {
        this.collectWebURIEnable = collectWebURIEnable;
    }

    /** 读取 MonitorClient 保存的 schedulerThreadSize 数值。 */
    public int getSchedulerThreadSize() {
        return schedulerThreadSize;
    }

    /** 将 schedulerThreadSize 数值写入当前 MonitorClient 实例。 */
    public void setSchedulerThreadSize(int schedulerThreadSize) {
        this.schedulerThreadSize = schedulerThreadSize;
    }

    public String getDomain() {
        return domain;
    }

    /** 将 domain 文本写入当前 MonitorClient 实例。 */
    public void setDomain(String domain) {
        this.domain = domain;
    }

    public String getApp() {
        return app;
    }

    /** 将 app 文本写入当前 MonitorClient 实例。 */
    public void setApp(String app) {
        this.app = app;
    }

    public String getCluster() {
        return cluster;
    }

    /** 将 cluster 文本写入当前 MonitorClient 实例。 */
    public void setCluster(String cluster) {
        this.cluster = cluster;
    }

    public String getHost() {
        return host;
    }

    /** 将 host 文本写入当前 MonitorClient 实例。 */
    public void setHost(String host) {
        this.host = host;
    }

    public int getPid() {
        return pid;
    }

    /** 将 pid 数值写入当前 MonitorClient 实例。 */
    public void setPid(int pid) {
        this.pid = pid;
    }

    /** 本方法向 MonitorClient 等本类调用点返回 InetAddress。 */
    public static InetAddress getLocalIPAddress() {
        try {
            Enumeration<?> netInterfaces = NetworkInterface.getNetworkInterfaces();
            InetAddress inetAddress = null;
            while (netInterfaces.hasMoreElements()) {
                NetworkInterface ni = (NetworkInterface) netInterfaces.nextElement();
                Enumeration<?> e2 = ni.getInetAddresses();
                while (e2.hasMoreElements()) {
                    inetAddress = (InetAddress) e2.nextElement();
                    if (!inetAddress.isLoopbackAddress() && !inetAddress.getHostAddress().contains(":")) {
                        return inetAddress;
                    }
                }
            }
        } catch (Exception e) {
            LOG.error("getLocalIP error", e);
        }

        return null;
    }
}
