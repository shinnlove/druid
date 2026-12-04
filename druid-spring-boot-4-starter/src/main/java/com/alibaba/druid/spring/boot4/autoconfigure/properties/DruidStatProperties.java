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
package com.alibaba.druid.spring.boot4.autoconfigure.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * DruidStatProperties 将 aopPatterns、statViewServlet、webStatFilter 保存在同一对象中，供相应的统计、配置或结果读取入口使用。
 *
 * @author lihengming [89921218@qq.com]
 */
@ConfigurationProperties("spring.datasource.druid")
public class DruidStatProperties {
    private String[] aopPatterns;
    private StatViewServlet statViewServlet = new StatViewServlet();
    private WebStatFilter webStatFilter = new WebStatFilter();

    /** 返回内部 aopPatterns 数组的引用，读取时沿用当前数组的元素顺序。 */
    public String[] getAopPatterns() {
        return aopPatterns;
    }

    /** 绑定监控配置属性 aopPatterns，由相应的自动配置在装配时使用。 */
    public void setAopPatterns(String[] aopPatterns) {
        this.aopPatterns = aopPatterns;
    }

    /** 向调用方提供当前对象持有的 StatViewServlet，底层引用保存在 statViewServlet。 */
    public StatViewServlet getStatViewServlet() {
        return statViewServlet;
    }

    /** 用传入的 StatViewServlet 替换当前 StatViewServlet 属性引用。 */
    public void setStatViewServlet(StatViewServlet statViewServlet) {
        this.statViewServlet = statViewServlet;
    }

    /** 向调用方提供当前对象持有的 WebStatFilter，底层引用保存在 webStatFilter。 */
    public WebStatFilter getWebStatFilter() {
        return webStatFilter;
    }

    /** 用传入的 WebStatFilter 替换当前 WebStatFilter 属性引用。 */
    public void setWebStatFilter(WebStatFilter webStatFilter) {
        this.webStatFilter = webStatFilter;
    }

    /** 监控控制台的入口。页面及静态资源走父类的处理器，JSON 请求由 process 分派到本地统计服务或配置的远端 JMX 服务。 */
    public static class StatViewServlet {
        /**
         * Enable StatViewServlet, default false.
         */
        private boolean enabled;
        private String urlPattern;
        private String allow;
        private String deny;
        private String loginUsername;
        private String loginPassword;
        private String resetEnable;

        /** 读取启用标志，结果来自当前对象的 enabled 字段。 */
        public boolean isEnabled() {
            return enabled;
        }

        /** 更新启用标志，后续读取使用当前字段 enabled。 */
        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }

        /** 读取监控配置属性 UrlPattern，由相应的自动配置在装配时使用。 */
        public String getUrlPattern() {
            return urlPattern;
        }

        /** 绑定监控配置属性 urlPattern，由相应的自动配置在装配时使用。 */
        public void setUrlPattern(String urlPattern) {
            this.urlPattern = urlPattern;
        }

        /** 读取监控配置属性 Allow，由相应的自动配置在装配时使用。 */
        public String getAllow() {
            return allow;
        }

        /** 绑定监控配置属性 allow，由相应的自动配置在装配时使用。 */
        public void setAllow(String allow) {
            this.allow = allow;
        }

        /** 读取监控配置属性 Deny，由相应的自动配置在装配时使用。 */
        public String getDeny() {
            return deny;
        }

        /** 绑定监控配置属性 deny，由相应的自动配置在装配时使用。 */
        public void setDeny(String deny) {
            this.deny = deny;
        }

        /** 读取监控配置属性 LoginUsername，由相应的自动配置在装配时使用。 */
        public String getLoginUsername() {
            return loginUsername;
        }

        /** 绑定监控配置属性 loginUsername，由相应的自动配置在装配时使用。 */
        public void setLoginUsername(String loginUsername) {
            this.loginUsername = loginUsername;
        }

        /** 读取监控配置属性 LoginPassword，由相应的自动配置在装配时使用。 */
        public String getLoginPassword() {
            return loginPassword;
        }

        /** 绑定监控配置属性 loginPassword，由相应的自动配置在装配时使用。 */
        public void setLoginPassword(String loginPassword) {
            this.loginPassword = loginPassword;
        }

        /** 读取 resetEnable 开关，结果来自当前对象的 resetEnable 字段。 */
        public String getResetEnable() {
            return resetEnable;
        }

        /** 更新 resetEnable 开关，后续读取使用当前字段 resetEnable。 */
        public void setResetEnable(String resetEnable) {
            this.resetEnable = resetEnable;
        }
    }

    /** 围绕一次 Servlet 调用建立 WebRequestStat，记录 URI、耗时和同线程 JDBC 活动，再在 finally 汇总到 URI 与可用的会话统计。统计页的 Servlet 有独立的注册入口。 */
    public static class WebStatFilter {
        /**
         * Enable WebStatFilter, default false.
         */
        private boolean enabled;
        private String urlPattern;
        private String exclusions;
        private String sessionStatMaxCount;
        private String sessionStatEnable;
        private String principalSessionName;
        private String principalCookieName;
        private String profileEnable;

        /** 读取启用标志，结果来自当前对象的 enabled 字段。 */
        public boolean isEnabled() {
            return enabled;
        }

        /** 更新启用标志，后续读取使用当前字段 enabled。 */
        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }

        /** 读取监控配置属性 UrlPattern，由相应的自动配置在装配时使用。 */
        public String getUrlPattern() {
            return urlPattern;
        }

        /** 绑定监控配置属性 urlPattern，由相应的自动配置在装配时使用。 */
        public void setUrlPattern(String urlPattern) {
            this.urlPattern = urlPattern;
        }

        /** 读取监控配置属性 Exclusions，由相应的自动配置在装配时使用。 */
        public String getExclusions() {
            return exclusions;
        }

        /** 绑定监控配置属性 exclusions，由相应的自动配置在装配时使用。 */
        public void setExclusions(String exclusions) {
            this.exclusions = exclusions;
        }

        /** 读取 sessionStatMaxCount 计数，结果来自当前对象的 sessionStatMaxCount 字段。 */
        public String getSessionStatMaxCount() {
            return sessionStatMaxCount;
        }

        /** 更新 sessionStatMaxCount 计数，后续读取使用当前字段 sessionStatMaxCount。 */
        public void setSessionStatMaxCount(String sessionStatMaxCount) {
            this.sessionStatMaxCount = sessionStatMaxCount;
        }

        /** 读取 sessionStatEnable 开关，结果来自当前对象的 sessionStatEnable 字段。 */
        public String getSessionStatEnable() {
            return sessionStatEnable;
        }

        /** 更新 sessionStatEnable 开关，后续读取使用当前字段 sessionStatEnable。 */
        public void setSessionStatEnable(String sessionStatEnable) {
            this.sessionStatEnable = sessionStatEnable;
        }

        /** 读取监控配置属性 PrincipalSessionName，由相应的自动配置在装配时使用。 */
        public String getPrincipalSessionName() {
            return principalSessionName;
        }

        /** 绑定监控配置属性 principalSessionName，由相应的自动配置在装配时使用。 */
        public void setPrincipalSessionName(String principalSessionName) {
            this.principalSessionName = principalSessionName;
        }

        /** 读取监控配置属性 PrincipalCookieName，由相应的自动配置在装配时使用。 */
        public String getPrincipalCookieName() {
            return principalCookieName;
        }

        /** 绑定监控配置属性 principalCookieName，由相应的自动配置在装配时使用。 */
        public void setPrincipalCookieName(String principalCookieName) {
            this.principalCookieName = principalCookieName;
        }

        /** 读取 profileEnable 开关，结果来自当前对象的 profileEnable 字段。 */
        public String getProfileEnable() {
            return profileEnable;
        }

        /** 更新 profileEnable 开关，后续读取使用当前字段 profileEnable。 */
        public void setProfileEnable(String profileEnable) {
            this.profileEnable = profileEnable;
        }
    }
}
