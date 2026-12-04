package com.alibaba.druid.wall.spi;

import com.alibaba.druid.wall.*;

import java.util.ArrayList;
import java.util.List;

/** 组合通用 SQL 的访问器能力。由调用方根据访问目的选择相应实现。 */
public abstract class WallVisitorBase implements WallVisitor {
    protected final WallConfig config;
    protected final WallProvider provider;
    protected final List<Violation> violations = new ArrayList<Violation>();
    protected boolean sqlModified;
    protected boolean sqlEndOfComment;
    protected List<WallUpdateCheckItem> updateCheckItems;

    /** 初始化 WallVisitorBase，保存提供方。 */
    public WallVisitorBase(WallProvider provider) {
        this.config = provider.getConfig();
        this.provider = provider;
    }

    /** 读取 WallVisitorBase 上保存的 sqlModified 标志。 */
    @Override
    public boolean isSqlModified() {
        return sqlModified;
    }

    /** 将 sqlModified 标志写入当前 WallVisitorBase 实例。 */
    @Override
    public void setSqlModified(boolean sqlModified) {
        this.sqlModified = sqlModified;
    }

    /** 读取提供方，结果来自当前对象的 provider 字段。 */
    @Override
    public WallProvider getProvider() {
        return provider;
    }

    /** 读取配置对象，结果来自当前对象的 config 字段。 */
    @Override
    public WallConfig getConfig() {
        return config;
    }

    /** 通过 this.violations.add 更新内部集合，本次使用 violation。 */
    public void addViolation(Violation violation) {
        this.violations.add(violation);
    }

    /** 返回对象持有的 violations 集合，调用方取得的是同一个容器引用。 */
    @Override
    public List<Violation> getViolations() {
        return violations;
    }

    /** 读取 WallVisitorBase 上保存的 sqlEndOfComment 标志。 */
    @Override
    public boolean isSqlEndOfComment() {
        return this.sqlEndOfComment;
    }

    /** 将 sqlEndOfComment 标志写入当前 WallVisitorBase 实例。 */
    @Override
    public void setSqlEndOfComment(boolean sqlEndOfComment) {
        this.sqlEndOfComment = sqlEndOfComment;
    }

    public void addWallUpdateCheckItem(WallUpdateCheckItem item) {
        if (updateCheckItems == null) {
            updateCheckItems = new ArrayList<WallUpdateCheckItem>();
        }
        updateCheckItems.add(item);
    }

    /** 返回对象持有的 updateCheckItems 集合，调用方取得的是同一个容器引用。 */
    public List<WallUpdateCheckItem> getUpdateCheckItems() {
        return updateCheckItems;
    }

    public boolean isDenyTable(String name) {
        if (!config
                .isTableCheck()) {
            return false;
        }

        return !provider.checkDenyTable(name);
    }
}
