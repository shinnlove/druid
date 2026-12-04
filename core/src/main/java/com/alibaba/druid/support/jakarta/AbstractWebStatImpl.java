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
package com.alibaba.druid.support.jakarta;

import com.alibaba.druid.filter.stat.StatFilterContextListenerAdapter;
import com.alibaba.druid.support.http.stat.WebAppStat;
import com.alibaba.druid.support.http.stat.WebRequestStat;
import com.alibaba.druid.support.http.stat.WebSessionStat;
import com.alibaba.druid.support.logging.Log;
import com.alibaba.druid.support.logging.LogFactory;
import com.alibaba.druid.util.DruidWebUtils;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

/** Web 统计过滤器的公共监听逻辑。JDBC 回调通过 WebRequestStat.current 找到当前请求，再把执行时间、行数或连接事件记到请求上。 */
public class AbstractWebStatImpl {
    private static final Log LOG = LogFactory.getLog(AbstractWebStatImpl.class);

    public static final int DEFAULT_MAX_STAT_SESSION_COUNT = 1000 * 1;

    protected WebAppStat webAppStat;

    protected boolean sessionStatEnable = true;
    protected int sessionStatMaxCount = DEFAULT_MAX_STAT_SESSION_COUNT;
    protected boolean createSession;
    protected boolean profileEnable;

    protected String contextPath;

    protected String principalSessionName;
    protected String principalCookieName;
    protected String realIpHeader;

    protected WebStatFilterContextListener statFilterContextListener = new WebStatFilterContextListener();

    /** 读取 sessionStatEnable 开关，结果来自当前对象的 sessionStatEnable 字段。 */
    public boolean isSessionStatEnable() {
        return sessionStatEnable;
    }

    /** 更新 sessionStatEnable 开关，后续读取使用当前字段 sessionStatEnable。 */
    public void setSessionStatEnable(boolean sessionStatEnable) {
        this.sessionStatEnable = sessionStatEnable;
    }

    /** 读取 profileEnable 开关，结果来自当前对象的 profileEnable 字段。 */
    public boolean isProfileEnable() {
        return profileEnable;
    }

    /** 更新 profileEnable 开关，后续读取使用当前字段 profileEnable。 */
    public void setProfileEnable(boolean profileEnable) {
        this.profileEnable = profileEnable;
    }

    /** 读取 AbstractWebStatImpl 保存的 contextPath 字符串。 */
    public String getContextPath() {
        return contextPath;
    }

    /** 读取 sessionStatMaxCount 计数，结果来自当前对象的 sessionStatMaxCount 字段。 */
    public int getSessionStatMaxCount() {
        return sessionStatMaxCount;
    }

    /** 由 request.getRequestURI 完成返回值计算。 */
    public String getRequestURI(HttpServletRequest request) {
        return request.getRequestURI();
    }

    /** 读取 AbstractWebStatImpl 保存的 principalSessionName 字符串。 */
    public String getPrincipalSessionName() {
        return principalSessionName;
    }

    /** 读取 AbstractWebStatImpl 保存的 principalCookieName 字符串。 */
    public String getPrincipalCookieName() {
        return principalCookieName;
    }

    public WebSessionStat getSessionStat(HttpServletRequest request) {
        if (!isSessionStatEnable()) {
            return null;
        }

        WebSessionStat sessionStat = null;
        String sessionId = getSessionId(request);

        if (sessionId != null) {
            sessionStat = webAppStat.getSessionStat(sessionId, true);
        }

        if (sessionStat != null) {
            long currentMillis = System.currentTimeMillis();

            String userAgent = request.getHeader("user-agent");

            if (sessionStat.getCreateTimeMillis() == -1L) {
                HttpSession session = request.getSession(false);

                if (session != null) {
                    sessionStat.setCreateTimeMillis(session.getCreationTime());
                } else {
                    sessionStat.setCreateTimeMillis(currentMillis);
                }

                webAppStat.computeUserAgent(userAgent);
                webAppStat.incrementSessionCount();
            }

            sessionStat.setUserAgent(userAgent);

            String ip = getRemoteAddress(request);

            sessionStat.addRemoteAddress(ip);
        }

        return sessionStat;
    }

    /** 本方法向 getSessionStat 等本类调用点返回 String。 */
    protected String getRemoteAddress(HttpServletRequest request) {
        String ip = null;
        if (this.realIpHeader != null && this.realIpHeader.length() != 0) {
            ip = request.getHeader(realIpHeader);
        }
        if (ip == null || ip.length() == 0) {
            ip = DruidWebUtils.getRemoteAddr(request);
        }
        return ip;
    }

    /** 本方法向 getSessionStat 等本类调用点返回 String。 */
    public String getSessionId(HttpServletRequest httpRequest) {
        String sessionId = null;

        HttpSession session = httpRequest.getSession(createSession);
        if (session != null) {
            sessionId = session.getId();
        } else {
            Cookie[] cookies = httpRequest.getCookies();
            if (cookies != null) {
                for (Cookie cookie : cookies) {
                    if (cookie.getName().equals("JSESSIONID")) {
                        sessionId = cookie.getValue();
                        break;
                    }
                }

                if (sessionId == null) {
                    for (Cookie cookie : cookies) {
                        if (cookie.getName().equals("JWT-SESSION")) {
                            sessionId = cookie.getValue();
                            break;
                        }
                    }
                }
            }
        }

        return sessionId;
    }

    public String getPrincipal(HttpServletRequest httpRequest) {
        if (principalSessionName != null) {
            HttpSession session = httpRequest.getSession(createSession);
            if (session == null) {
                return null;
            }

            Object sessionValue = null;

            try {
                sessionValue = session.getAttribute(principalSessionName);
            } catch (Exception ex) {
                if (LOG.isErrorEnabled()) {
                    LOG.error("session.getAttribute error", ex);
                }
            }

            if (sessionValue == null) {
                return null;
            }

            return sessionValue.toString();
        }

        if (principalCookieName != null && httpRequest.getCookies() != null) {
            for (Cookie cookie : httpRequest.getCookies()) {
                if (principalCookieName.equals(cookie.getName())) {
                    return cookie.getValue();
                }
            }
        }

        return null;
    }

    public static class WebStatFilterContextListener extends StatFilterContextListenerAdapter {
        @Override
        public void addUpdateCount(int updateCount) {
            WebRequestStat reqStat = WebRequestStat.current();
            if (reqStat != null) {
                reqStat.addJdbcUpdateCount(updateCount);
            }
        }

        /** 将结果集关闭时得到的行数累加到当前请求，URI 汇总可以由此统计读取数据量。 */
        @Override
        public void addFetchRowCount(int fetchRowCount) {
            WebRequestStat reqStat = WebRequestStat.current();
            if (reqStat != null) {
                reqStat.addJdbcFetchRowCount(fetchRowCount);
            }
        }

        /** 存在当前 Web 请求时登记一次 JDBC 执行，后续结束事件再补入耗时与异常信息。 */
        @Override
        public void executeBefore(String sql, boolean inTransaction) {
            WebRequestStat reqStat = WebRequestStat.current();
            if (reqStat != null) {
                reqStat.incrementJdbcExecuteCount();
            }
        }

        /** JDBC 执行结束时找到当前线程绑定的请求，累计本次执行耗时，并记录传入的异常状态。 */
        @Override
        public void executeAfter(String sql, long nanos, Throwable error) {
            WebRequestStat reqStat = WebRequestStat.current();
            if (reqStat != null) {
                reqStat.addJdbcExecuteTimeNano(nanos);
                if (error != null) {
                    reqStat.incrementJdbcExecuteErrorCount();
                }
            }
        }

        @Override
        public void commit() {
            WebRequestStat reqStat = WebRequestStat.current();
            if (reqStat != null) {
                reqStat.incrementJdbcCommitCount();
            }
        }

        @Override
        public void rollback() {
            WebRequestStat reqStat = WebRequestStat.current();
            if (reqStat != null) {
                reqStat.incrementJdbcRollbackCount();
            }
        }

        @Override
        public void pool_connect() {
            WebRequestStat reqStat = WebRequestStat.current();
            if (reqStat != null) {
                reqStat.incrementJdbcPoolConnectCount();
            }
        }

        @Override
        public void pool_close(long nanos) {
            WebRequestStat reqStat = WebRequestStat.current();
            if (reqStat != null) {
                reqStat.incrementJdbcPoolCloseCount();
            }
        }

        @Override
        public void resultSet_open() {
            WebRequestStat reqStat = WebRequestStat.current();
            if (reqStat != null) {
                reqStat.incrementJdbcResultSetOpenCount();
            }
        }

        @Override
        public void resultSet_close(long nanos) {
            WebRequestStat reqStat = WebRequestStat.current();
            if (reqStat != null) {
                reqStat.incrementJdbcResultSetCloseCount();
            }
        }
    }
}
