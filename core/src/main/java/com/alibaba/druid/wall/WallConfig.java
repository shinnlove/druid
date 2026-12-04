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
package com.alibaba.druid.wall;

import com.alibaba.druid.sql.SQLUtils;
import com.alibaba.druid.wall.spi.WallVisitorUtils;

import java.util.*;
import java.util.concurrent.ConcurrentSkipListSet;

import static com.alibaba.druid.util.Utils.getBoolean;
import static com.alibaba.druid.util.Utils.getInteger;
import static com.alibaba.druid.wall.spi.WallVisitorUtils.loadResource;

public class WallConfig implements WallConfigMBean {
    private boolean noneBaseStatementAllow;

    private boolean callAllow = true;
    private boolean selectAllow = true;
    private boolean selectIntoAllow = true;
    private boolean selectIntoOutfileAllow;
    private boolean selectWhereAlwayTrueCheck = true;
    private boolean selectHavingAlwayTrueCheck = true;
    private boolean selectUnionCheck = true;
    private boolean selectMinusCheck = true;
    private boolean selectExceptCheck = true;
    private boolean selectIntersectCheck = true;
    private boolean createTableAllow = true;
    private boolean dropTableAllow = true;
    private boolean alterTableAllow = true;
    private boolean renameTableAllow = true;
    private boolean hintAllow = true;
    private boolean lockTableAllow = true;
    private boolean startTransactionAllow = true;
    private boolean blockAllow = true;

    private boolean conditionAndAlwayTrueAllow = true;
    private boolean conditionAndAlwayFalseAllow;
    private boolean conditionDoubleConstAllow;
    private boolean conditionLikeTrueAllow = true;

    private boolean selectAllColumnAllow = true;

    private boolean deleteAllow = true;
    private boolean deleteWhereAlwayTrueCheck = true;
    private boolean deleteWhereNoneCheck;

    private boolean updateAllow = true;
    private boolean updateWhereAlwayTrueCheck = true;
    private boolean updateWhereNoneCheck;

    private boolean insertAllow = true;
    private boolean mergeAllow = true;
    private boolean minusAllow = true;
    private boolean intersectAllow = true;
    private boolean replaceAllow = true;
    private boolean setAllow = true;
    private boolean commitAllow = true;
    private boolean rollbackAllow = true;
    private boolean useAllow = true;

    private boolean multiStatementAllow;

    private boolean truncateAllow = true;

    private boolean commentAllow;
    private boolean strictSyntaxCheck = true;
    private boolean constArithmeticAllow = true;
    private boolean limitZeroAllow;

    private boolean describeAllow = true;
    private boolean showAllow = true;

    private boolean schemaCheck = true;
    private boolean tableCheck = true;
    private boolean functionCheck = true;
    private boolean objectCheck = true;
    private boolean variantCheck = true;

    private boolean mustParameterized;

    private boolean doPrivilegedAllow;

    protected final Set<String> denyFunctions = new ConcurrentSkipListSet<String>();
    protected final Set<String> denyTables = new ConcurrentSkipListSet<String>();
    protected final Set<String> denySchemas = new ConcurrentSkipListSet<String>();
    protected final Set<String> denyVariants = new ConcurrentSkipListSet<String>();
    protected final Set<String> denyObjects = new ConcurrentSkipListSet<String>();

    protected final Set<String> permitFunctions = new ConcurrentSkipListSet<String>();
    protected final Set<String> permitTables = new ConcurrentSkipListSet<String>();
    protected final Set<String> permitSchemas = new ConcurrentSkipListSet<String>();
    protected final Set<String> permitVariants = new ConcurrentSkipListSet<String>();

    protected final Set<String> readOnlyTables = new ConcurrentSkipListSet<String>();

    private String dir;

    private boolean inited;

    private String tenantTablePattern;
    private String tenantColumn;
    private TenantCallBack tenantCallBack;

    private boolean wrapAllow = true;
    private boolean metadataAllow = true;

    private boolean conditionOpXorAllow;
    private boolean conditionOpBitwiseAllow = true;

    private boolean caseConditionConstAllow;

    private boolean completeInsertValuesCheck;
    private int insertValuesCheckSize = 3;

    private int selectLimit = -1;

    protected Map<String, Set<String>> updateCheckColumns = new HashMap<String, Set<String>>();
    protected WallUpdateCheckHandler updateCheckHandler;

    public WallConfig() {
        this.configFromProperties(System.getProperties());
    }

    /** 读取 WallConfig 上保存的 caseConditionConstAllow 标志。 */
    public boolean isCaseConditionConstAllow() {
        return caseConditionConstAllow;
    }

    /** 将 caseConditionConstAllow 标志写入当前 WallConfig 实例。 */
    public void setCaseConditionConstAllow(boolean caseConditionConstAllow) {
        this.caseConditionConstAllow = caseConditionConstAllow;
    }

    /** 读取 WallConfig 上保存的 conditionDoubleConstAllow 标志。 */
    public boolean isConditionDoubleConstAllow() {
        return conditionDoubleConstAllow;
    }

    /** 将 conditionDoubleConstAllow 标志写入当前 WallConfig 实例。 */
    public void setConditionDoubleConstAllow(boolean conditionDoubleConstAllow) {
        this.conditionDoubleConstAllow = conditionDoubleConstAllow;
    }

    /** 读取 WallConfig 上保存的 conditionLikeTrueAllow 标志。 */
    public boolean isConditionLikeTrueAllow() {
        return conditionLikeTrueAllow;
    }

    /** 将 conditionLikeTrueAllow 标志写入当前 WallConfig 实例。 */
    public void setConditionLikeTrueAllow(boolean conditionLikeTrueAllow) {
        this.conditionLikeTrueAllow = conditionLikeTrueAllow;
    }

    /** 读取 WallConfig 上保存的 limitZeroAllow 标志。 */
    public boolean isLimitZeroAllow() {
        return limitZeroAllow;
    }

    /** 将 limitZeroAllow 标志写入当前 WallConfig 实例。 */
    public void setLimitZeroAllow(boolean limitZero) {
        this.limitZeroAllow = limitZero;
    }

    /** 读取 WallConfig 上保存的 useAllow 标志。 */
    public boolean isUseAllow() {
        return useAllow;
    }

    /** 将 useAllow 标志写入当前 WallConfig 实例。 */
    public void setUseAllow(boolean useAllow) {
        this.useAllow = useAllow;
    }

    /** 读取 WallConfig 上保存的 commitAllow 标志。 */
    public boolean isCommitAllow() {
        return commitAllow;
    }

    /** 将 commitAllow 标志写入当前 WallConfig 实例。 */
    public void setCommitAllow(boolean commitAllow) {
        this.commitAllow = commitAllow;
    }

    /** 读取 WallConfig 上保存的 rollbackAllow 标志。 */
    public boolean isRollbackAllow() {
        return rollbackAllow;
    }

    /** 将 rollbackAllow 标志写入当前 WallConfig 实例。 */
    public void setRollbackAllow(boolean rollbackAllow) {
        this.rollbackAllow = rollbackAllow;
    }

    /** 读取 WallConfig 上保存的 intersectAllow 标志。 */
    public boolean isIntersectAllow() {
        return intersectAllow;
    }

    /** 将 intersectAllow 标志写入当前 WallConfig 实例。 */
    public void setIntersectAllow(boolean intersectAllow) {
        this.intersectAllow = intersectAllow;
    }

    /** 读取 WallConfig 上保存的 minusAllow 标志。 */
    public boolean isMinusAllow() {
        return minusAllow;
    }

    /** 将 minusAllow 标志写入当前 WallConfig 实例。 */
    public void setMinusAllow(boolean minusAllow) {
        this.minusAllow = minusAllow;
    }

    /** 读取 WallConfig 上保存的 conditionOpXorAllow 标志。 */
    public boolean isConditionOpXorAllow() {
        return conditionOpXorAllow;
    }

    /** 将 conditionOpXorAllow 标志写入当前 WallConfig 实例。 */
    public void setConditionOpXorAllow(boolean conditionOpXorAllow) {
        this.conditionOpXorAllow = conditionOpXorAllow;
    }

    public String getTenantTablePattern() {
        return tenantTablePattern;
    }

    /** 将 tenantTablePattern 文本写入当前 WallConfig 实例。 */
    public void setTenantTablePattern(String tenantTablePattern) {
        this.tenantTablePattern = tenantTablePattern;
    }

    public String getTenantColumn() {
        return tenantColumn;
    }

    /** 将 tenantColumn 文本写入当前 WallConfig 实例。 */
    public void setTenantColumn(String tenantColumn) {
        this.tenantColumn = tenantColumn;
    }

    /** 向调用方提供当前对象持有的 TenantCallBack，底层引用保存在 tenantCallBack。 */
    public TenantCallBack getTenantCallBack() {
        return tenantCallBack;
    }

    /** 用传入的 TenantCallBack 替换当前 TenantCallBack 属性引用。 */
    public void setTenantCallBack(TenantCallBack tenantCallBack) {
        this.tenantCallBack = tenantCallBack;
    }

    /** 读取 WallConfig 上保存的 metadataAllow 标志。 */
    public boolean isMetadataAllow() {
        return metadataAllow;
    }

    /** 将 metadataAllow 标志写入当前 WallConfig 实例。 */
    public void setMetadataAllow(boolean metadataAllow) {
        this.metadataAllow = metadataAllow;
    }

    /** 读取 WallConfig 上保存的 wrapAllow 标志。 */
    public boolean isWrapAllow() {
        return wrapAllow;
    }

    /** 将 wrapAllow 标志写入当前 WallConfig 实例。 */
    public void setWrapAllow(boolean wrapAllow) {
        this.wrapAllow = wrapAllow;
    }

    /** 读取 WallConfig 上保存的 doPrivilegedAllow 标志。 */
    public boolean isDoPrivilegedAllow() {
        return doPrivilegedAllow;
    }

    /** 将 doPrivilegedAllow 标志写入当前 WallConfig 实例。 */
    public void setDoPrivilegedAllow(boolean doPrivilegedAllow) {
        this.doPrivilegedAllow = doPrivilegedAllow;
    }

    /** 读取 WallConfig 上保存的 selectAllColumnAllow 标志。 */
    public boolean isSelectAllColumnAllow() {
        return selectAllColumnAllow;
    }

    /** 将 selectAllColumnAllow 标志写入当前 WallConfig 实例。 */
    public void setSelectAllColumnAllow(boolean selectAllColumnAllow) {
        this.selectAllColumnAllow = selectAllColumnAllow;
    }

    /** 读取 WallConfig 上保存的 inited 标志。 */
    public boolean isInited() {
        return inited;
    }

    /** 初始化 WallConfig，保存 dir。 */
    public WallConfig(String dir) {
        this();
        this.dir = dir;
        this.init();
    }

    /** 返回 dir 字段，同一属性也由 WallConfig 访问。 */
    public String getDir() {
        return dir;
    }

    /** 更新 dir，同一字段也在 WallConfig 中使用。 */
    public void setDir(String dir) {
        this.dir = dir;
    }

    public final void init() {
        loadConfig(dir);
    }

    /** 本类 init 会调用此方法，处理其中的 loadConfig 步骤。 */
    public void loadConfig(String dir) {
        if (dir.endsWith("/")) {
            dir = dir.substring(0, dir.length() - 1);
        }

        loadResource(this.denyVariants, dir + "/deny-variant.txt");
        loadResource(this.denySchemas, dir + "/deny-schema.txt");
        loadResource(this.denyFunctions, dir + "/deny-function.txt");
        loadResource(this.denyTables, dir + "/deny-table.txt");
        loadResource(this.denyObjects, dir + "/deny-object.txt");
        loadResource(this.readOnlyTables, dir + "/readonly-table.txt");

        loadResource(this.permitFunctions, dir + "/permit-function.txt");
        loadResource(this.permitTables, dir + "/permit-table.txt");
        loadResource(this.permitSchemas, dir + "/permit-schema.txt");
        loadResource(this.permitVariants, dir + "/permit-variant.txt");
    }

    /** 读取 WallConfig 上保存的 noneBaseStatementAllow 标志。 */
    public boolean isNoneBaseStatementAllow() {
        return noneBaseStatementAllow;
    }

    /** 将 noneBaseStatementAllow 标志写入当前 WallConfig 实例。 */
    public void setNoneBaseStatementAllow(boolean noneBaseStatementAllow) {
        this.noneBaseStatementAllow = noneBaseStatementAllow;
    }

    /**
     * 读取 WallConfig 上保存的 describeAllow 标志。
     *
     * allow mysql describe statement
     *
     * @return true if the describe command is allowed, false otherwise
     * @since 0.2.10
     */
    public boolean isDescribeAllow() {
        return describeAllow;
    }

    /**
     * 将 describeAllow 标志写入当前 WallConfig 实例。
     *
     * set allow mysql describe statement
     *
     * @since 0.2.10
     */
    public void setDescribeAllow(boolean describeAllow) {
        this.describeAllow = describeAllow;
    }

    /** 读取 WallConfig 上保存的 showAllow 标志。 */
    public boolean isShowAllow() {
        return showAllow;
    }

    /** 将 showAllow 标志写入当前 WallConfig 实例。 */
    public void setShowAllow(boolean showAllow) {
        this.showAllow = showAllow;
    }

    /** 读取 WallConfig 上保存的 truncateAllow 标志。 */
    public boolean isTruncateAllow() {
        return truncateAllow;
    }

    /** 将 truncateAllow 标志写入当前 WallConfig 实例。 */
    public void setTruncateAllow(boolean truncateAllow) {
        this.truncateAllow = truncateAllow;
    }

    /** 读取 WallConfig 上保存的 selectIntoAllow 标志。 */
    public boolean isSelectIntoAllow() {
        return selectIntoAllow;
    }

    /** 将 selectIntoAllow 标志写入当前 WallConfig 实例。 */
    public void setSelectIntoAllow(boolean selectIntoAllow) {
        this.selectIntoAllow = selectIntoAllow;
    }

    /** 读取 WallConfig 上保存的 selectIntoOutfileAllow 标志。 */
    public boolean isSelectIntoOutfileAllow() {
        return selectIntoOutfileAllow;
    }

    /** 将 selectIntoOutfileAllow 标志写入当前 WallConfig 实例。 */
    public void setSelectIntoOutfileAllow(boolean selectIntoOutfileAllow) {
        this.selectIntoOutfileAllow = selectIntoOutfileAllow;
    }

    /** 读取 WallConfig 上保存的 createTableAllow 标志。 */
    public boolean isCreateTableAllow() {
        return createTableAllow;
    }

    /** 将 createTableAllow 标志写入当前 WallConfig 实例。 */
    public void setCreateTableAllow(boolean createTableAllow) {
        this.createTableAllow = createTableAllow;
    }

    /** 读取 WallConfig 上保存的 dropTableAllow 标志。 */
    public boolean isDropTableAllow() {
        return dropTableAllow;
    }

    /** 将 dropTableAllow 标志写入当前 WallConfig 实例。 */
    public void setDropTableAllow(boolean dropTableAllow) {
        this.dropTableAllow = dropTableAllow;
    }

    /** 读取 WallConfig 上保存的 alterTableAllow 标志。 */
    public boolean isAlterTableAllow() {
        return alterTableAllow;
    }

    /** 将 alterTableAllow 标志写入当前 WallConfig 实例。 */
    public void setAlterTableAllow(boolean alterTableAllow) {
        this.alterTableAllow = alterTableAllow;
    }

    /** 读取 WallConfig 上保存的 renameTableAllow 标志。 */
    public boolean isRenameTableAllow() {
        return renameTableAllow;
    }

    /** 将 renameTableAllow 标志写入当前 WallConfig 实例。 */
    public void setRenameTableAllow(boolean renameTableAllow) {
        this.renameTableAllow = renameTableAllow;
    }

    /** 读取 WallConfig 上保存的 selectUnionCheck 标志。 */
    public boolean isSelectUnionCheck() {
        return selectUnionCheck;
    }

    /** 将 selectUnionCheck 标志写入当前 WallConfig 实例。 */
    public void setSelectUnionCheck(boolean selectUnionCheck) {
        this.selectUnionCheck = selectUnionCheck;
    }

    /** 读取 WallConfig 上保存的 selectMinusCheck 标志。 */
    public boolean isSelectMinusCheck() {
        return selectMinusCheck;
    }

    /** 将 selectMinusCheck 标志写入当前 WallConfig 实例。 */
    public void setSelectMinusCheck(boolean selectMinusCheck) {
        this.selectMinusCheck = selectMinusCheck;
    }

    /** 读取 WallConfig 上保存的 selectExceptCheck 标志。 */
    public boolean isSelectExceptCheck() {
        return selectExceptCheck;
    }

    /** 将 selectExceptCheck 标志写入当前 WallConfig 实例。 */
    public void setSelectExceptCheck(boolean selectExceptCheck) {
        this.selectExceptCheck = selectExceptCheck;
    }

    /** 读取 WallConfig 上保存的 selectIntersectCheck 标志。 */
    public boolean isSelectIntersectCheck() {
        return selectIntersectCheck;
    }

    /** 将 selectIntersectCheck 标志写入当前 WallConfig 实例。 */
    public void setSelectIntersectCheck(boolean selectIntersectCheck) {
        this.selectIntersectCheck = selectIntersectCheck;
    }

    /** 读取 WallConfig 上保存的 deleteAllow 标志。 */
    public boolean isDeleteAllow() {
        return deleteAllow;
    }

    /** 将 deleteAllow 标志写入当前 WallConfig 实例。 */
    public void setDeleteAllow(boolean deleteAllow) {
        this.deleteAllow = deleteAllow;
    }

    /** 读取 WallConfig 上保存的 deleteWhereNoneCheck 标志。 */
    public boolean isDeleteWhereNoneCheck() {
        return deleteWhereNoneCheck;
    }

    /** 将 deleteWhereNoneCheck 标志写入当前 WallConfig 实例。 */
    public void setDeleteWhereNoneCheck(boolean deleteWhereNoneCheck) {
        this.deleteWhereNoneCheck = deleteWhereNoneCheck;
    }

    /** 读取 WallConfig 上保存的 updateAllow 标志。 */
    public boolean isUpdateAllow() {
        return updateAllow;
    }

    /** 将 updateAllow 标志写入当前 WallConfig 实例。 */
    public void setUpdateAllow(boolean updateAllow) {
        this.updateAllow = updateAllow;
    }

    /** 读取 WallConfig 上保存的 updateWhereNoneCheck 标志。 */
    public boolean isUpdateWhereNoneCheck() {
        return updateWhereNoneCheck;
    }

    /** 将 updateWhereNoneCheck 标志写入当前 WallConfig 实例。 */
    public void setUpdateWhereNoneCheck(boolean updateWhereNoneCheck) {
        this.updateWhereNoneCheck = updateWhereNoneCheck;
    }

    /** 读取 WallConfig 上保存的 insertAllow 标志。 */
    public boolean isInsertAllow() {
        return insertAllow;
    }

    /** 将 insertAllow 标志写入当前 WallConfig 实例。 */
    public void setInsertAllow(boolean insertAllow) {
        this.insertAllow = insertAllow;
    }

    /** 读取 WallConfig 上保存的 replaceAllow 标志。 */
    public boolean isReplaceAllow() {
        return replaceAllow;
    }

    /** 将 replaceAllow 标志写入当前 WallConfig 实例。 */
    public void setReplaceAllow(boolean replaceAllow) {
        this.replaceAllow = replaceAllow;
    }

    /** 读取 WallConfig 上保存的 setAllow 标志。 */
    public boolean isSetAllow() {
        return setAllow;
    }

    /** 将 setAllow 标志写入当前 WallConfig 实例。 */
    public void setSetAllow(boolean value) {
        this.setAllow = value;
    }

    /** 读取 WallConfig 上保存的 mergeAllow 标志。 */
    public boolean isMergeAllow() {
        return mergeAllow;
    }

    /** 将 mergeAllow 标志写入当前 WallConfig 实例。 */
    public void setMergeAllow(boolean mergeAllow) {
        this.mergeAllow = mergeAllow;
    }

    /** 读取 WallConfig 上保存的 multiStatementAllow 标志。 */
    public boolean isMultiStatementAllow() {
        return multiStatementAllow;
    }

    /** 将 multiStatementAllow 标志写入当前 WallConfig 实例。 */
    public void setMultiStatementAllow(boolean multiStatementAllow) {
        this.multiStatementAllow = multiStatementAllow;
    }

    /** 读取 WallConfig 上保存的 schemaCheck 标志。 */
    public boolean isSchemaCheck() {
        return schemaCheck;
    }

    /** 将 schemaCheck 标志写入当前 WallConfig 实例。 */
    public void setSchemaCheck(boolean schemaCheck) {
        this.schemaCheck = schemaCheck;
    }

    /** 读取 WallConfig 上保存的 tableCheck 标志。 */
    public boolean isTableCheck() {
        return tableCheck;
    }

    /** 将 tableCheck 标志写入当前 WallConfig 实例。 */
    public void setTableCheck(boolean tableCheck) {
        this.tableCheck = tableCheck;
    }

    /** 读取 WallConfig 上保存的 functionCheck 标志。 */
    public boolean isFunctionCheck() {
        return functionCheck;
    }

    /** 将 functionCheck 标志写入当前 WallConfig 实例。 */
    public void setFunctionCheck(boolean functionCheck) {
        this.functionCheck = functionCheck;
    }

    /** 读取 WallConfig 上保存的 variantCheck 标志。 */
    public boolean isVariantCheck() {
        return variantCheck;
    }

    /** 将 variantCheck 标志写入当前 WallConfig 实例。 */
    public void setVariantCheck(boolean variantCheck) {
        this.variantCheck = variantCheck;
    }

    /** 读取 WallConfig 上保存的 objectCheck 标志。 */
    public boolean isObjectCheck() {
        return objectCheck;
    }

    /** 将 objectCheck 标志写入当前 WallConfig 实例。 */
    public void setObjectCheck(boolean objectCheck) {
        this.objectCheck = objectCheck;
    }

    // ///////////////////

    /** 读取 WallConfig 上保存的 commentAllow 标志。 */
    public boolean isCommentAllow() {
        return commentAllow;
    }

    /** 将 commentAllow 标志写入当前 WallConfig 实例。 */
    public void setCommentAllow(boolean commentAllow) {
        this.commentAllow = commentAllow;
    }

    /** 读取 WallConfig 上保存的 strictSyntaxCheck 标志。 */
    public boolean isStrictSyntaxCheck() {
        return strictSyntaxCheck;
    }

    /** 将 strictSyntaxCheck 标志写入当前 WallConfig 实例。 */
    public void setStrictSyntaxCheck(boolean strictSyntaxCheck) {
        this.strictSyntaxCheck = strictSyntaxCheck;
    }

    /** 读取 WallConfig 上保存的 constArithmeticAllow 标志。 */
    public boolean isConstArithmeticAllow() {
        return constArithmeticAllow;
    }

    /** 将 constArithmeticAllow 标志写入当前 WallConfig 实例。 */
    public void setConstArithmeticAllow(boolean constArithmeticAllow) {
        this.constArithmeticAllow = constArithmeticAllow;
    }

    /** 返回对象持有的 denyFunctions 集合，调用方取得的是同一个容器引用。 */
    public Set<String> getDenyFunctions() {
        return denyFunctions;
    }

    /** 返回对象持有的 denyTables 集合，调用方取得的是同一个容器引用。 */
    public Set<String> getDenyTables() {
        return denyTables;
    }

    /** 返回对象持有的 denySchemas 集合，调用方取得的是同一个容器引用。 */
    public Set<String> getDenySchemas() {
        return denySchemas;
    }

    /** 返回对象持有的 denyVariants 集合，调用方取得的是同一个容器引用。 */
    public Set<String> getDenyVariants() {
        return denyVariants;
    }

    /** 返回对象持有的 denyObjects 集合，调用方取得的是同一个容器引用。 */
    public Set<String> getDenyObjects() {
        return denyObjects;
    }

    /** 返回对象持有的 readOnlyTables 集合，调用方取得的是同一个容器引用。 */
    public Set<String> getReadOnlyTables() {
        return readOnlyTables;
    }

    /** 通过 this.readOnlyTables.add 更新内部集合，本次使用 tableName。 */
    public void addReadOnlyTable(String tableName) {
        this.readOnlyTables.add(tableName);
    }

    /** 由 this.readOnlyTables.contains 完成返回值计算。 */
    public boolean isReadOnly(String tableName) {
        return this.readOnlyTables.contains(tableName);
    }

    /** 返回对象持有的 permitFunctions 集合，调用方取得的是同一个容器引用。 */
    public Set<String> getPermitFunctions() {
        return permitFunctions;
    }

    /** 返回对象持有的 permitTables 集合，调用方取得的是同一个容器引用。 */
    public Set<String> getPermitTables() {
        return permitTables;
    }

    /** 返回对象持有的 permitSchemas 集合，调用方取得的是同一个容器引用。 */
    public Set<String> getPermitSchemas() {
        return permitSchemas;
    }

    /** 返回对象持有的 permitVariants 集合，调用方取得的是同一个容器引用。 */
    public Set<String> getPermitVariants() {
        return permitVariants;
    }

    /** 读取 WallConfig 上保存的 mustParameterized 标志。 */
    public boolean isMustParameterized() {
        return mustParameterized;
    }

    /** 将 mustParameterized 标志写入当前 WallConfig 实例。 */
    public void setMustParameterized(boolean mustParameterized) {
        this.mustParameterized = mustParameterized;
    }

    public boolean isDenyObjects(String name) {
        if (!objectCheck) {
            return false;
        }

        name = WallVisitorUtils.form(name);
        return denyObjects.contains(name);
    }

    public boolean isDenySchema(String name) {
        if (!schemaCheck) {
            return false;
        }

        name = WallVisitorUtils.form(name);
        return this.denySchemas.contains(name);
    }

    public boolean isDenyFunction(String name) {
        if (!functionCheck) {
            return false;
        }

        name = WallVisitorUtils.form(name);
        return this.denyFunctions.contains(name);
    }

    /** 读取 WallConfig 上保存的 callAllow 标志。 */
    public boolean isCallAllow() {
        return callAllow;
    }

    /** 将 callAllow 标志写入当前 WallConfig 实例。 */
    public void setCallAllow(boolean callAllow) {
        this.callAllow = callAllow;
    }

    /** 读取 WallConfig 上保存的 hintAllow 标志。 */
    public boolean isHintAllow() {
        return hintAllow;
    }

    /** 将 hintAllow 标志写入当前 WallConfig 实例。 */
    public void setHintAllow(boolean hintAllow) {
        this.hintAllow = hintAllow;
    }

    /** 定义 TenantCallBack 的调用契约。从 getTenantValue、getTenantColumn、getHiddenColumn 等可定位实现端需要提供的操作。 */
    public interface TenantCallBack {
        /** 列出 StatementType 的取值，包括 SELECT、UPDATE、INSERT、DELETE。 */
        public static enum StatementType {
            SELECT, UPDATE, INSERT, DELETE
        }

        Object getTenantValue(StatementType statementType, String tableName);

        String getTenantColumn(StatementType statementType, String tableName);

        /**
         * 返回resultset隐藏列名

         * @param tableName tableName
         */
        String getHiddenColumn(String tableName);

        /**
         * resultset返回值中如果包含tenantColumn的回调函数
         *
         * @param value tenantColumn对应的值
         */
        void filterResultsetTenantColumn(Object value);
    }

    /** 读取 WallConfig 上保存的 selectAllow 标志。 */
    public boolean isSelectAllow() {
        return selectAllow;
    }

    /** 将 selectAllow 标志写入当前 WallConfig 实例。 */
    public void setSelectAllow(boolean selectAllow) {
        this.selectAllow = selectAllow;
    }

    /**
     * @deprecated use {@link WallConfig#isSelectAllow()}
     */
    @Deprecated
    public boolean isSelelctAllow() {
        return isSelectAllow();
    }

    /**
     * 由 this.setSelectAllow 完成当前操作。
     *
     * @deprecated use {@link WallConfig#setSelectAllow(boolean)}
     */
    @Deprecated
    public void setSelelctAllow(boolean selelctAllow) {
        this.setSelectAllow(selelctAllow);
    }

    /** 读取 WallConfig 上保存的 selectWhereAlwayTrueCheck 标志。 */
    public boolean isSelectWhereAlwayTrueCheck() {
        return selectWhereAlwayTrueCheck;
    }

    /** 将 selectWhereAlwayTrueCheck 标志写入当前 WallConfig 实例。 */
    public void setSelectWhereAlwayTrueCheck(boolean selectWhereAlwayTrueCheck) {
        this.selectWhereAlwayTrueCheck = selectWhereAlwayTrueCheck;
    }

    /** 读取 WallConfig 上保存的 selectHavingAlwayTrueCheck 标志。 */
    public boolean isSelectHavingAlwayTrueCheck() {
        return selectHavingAlwayTrueCheck;
    }

    /** 将 selectHavingAlwayTrueCheck 标志写入当前 WallConfig 实例。 */
    public void setSelectHavingAlwayTrueCheck(boolean selectHavingAlwayTrueCheck) {
        this.selectHavingAlwayTrueCheck = selectHavingAlwayTrueCheck;
    }

    /** 读取 WallConfig 上保存的 conditionAndAlwayTrueAllow 标志。 */
    public boolean isConditionAndAlwayTrueAllow() {
        return conditionAndAlwayTrueAllow;
    }

    /** 将 conditionAndAlwayTrueAllow 标志写入当前 WallConfig 实例。 */
    public void setConditionAndAlwayTrueAllow(boolean conditionAndAlwayTrueAllow) {
        this.conditionAndAlwayTrueAllow = conditionAndAlwayTrueAllow;
    }

    /** 读取 WallConfig 上保存的 conditionAndAlwayFalseAllow 标志。 */
    public boolean isConditionAndAlwayFalseAllow() {
        return conditionAndAlwayFalseAllow;
    }

    /** 将 conditionAndAlwayFalseAllow 标志写入当前 WallConfig 实例。 */
    public void setConditionAndAlwayFalseAllow(boolean conditionAndAlwayFalseAllow) {
        this.conditionAndAlwayFalseAllow = conditionAndAlwayFalseAllow;
    }

    /** 读取 WallConfig 上保存的 deleteWhereAlwayTrueCheck 标志。 */
    public boolean isDeleteWhereAlwayTrueCheck() {
        return deleteWhereAlwayTrueCheck;
    }

    /** 将 deleteWhereAlwayTrueCheck 标志写入当前 WallConfig 实例。 */
    public void setDeleteWhereAlwayTrueCheck(boolean deleteWhereAlwayTrueCheck) {
        this.deleteWhereAlwayTrueCheck = deleteWhereAlwayTrueCheck;
    }

    /**
     * 读取 WallConfig 上保存的 updateWhereAlwayTrueCheck 标志。
     *
     * @deprecated use {@link WallConfig#isUpdateWhereAlwayTrueCheck()}
     */
    @Deprecated
    public boolean isUpdateWhereAlayTrueCheck() {
        return updateWhereAlwayTrueCheck;
    }

    /**
     * 更新 updateWhereAlwayTrueCheck，同一字段也在 setUpdateWhereAlwayTrueCheck 中使用。
     *
     * @deprecated use {@link WallConfig#setUpdateWhereAlwayTrueCheck(boolean)}
     */
    @Deprecated
    public void setUpdateWhereAlayTrueCheck(boolean updateWhereAlwayTrueCheck) {
        this.updateWhereAlwayTrueCheck = updateWhereAlwayTrueCheck;
    }

    /** 读取 WallConfig 上保存的 updateWhereAlwayTrueCheck 标志。 */
    public boolean isUpdateWhereAlwayTrueCheck() {
        return updateWhereAlwayTrueCheck;
    }
    /** 更新 updateWhereAlwayTrueCheck，同一字段也在 setUpdateWhereAlayTrueCheck 中使用。 */
    public void setUpdateWhereAlwayTrueCheck(boolean updateWhereAlwayTrueCheck) {
        this.updateWhereAlwayTrueCheck = updateWhereAlwayTrueCheck;
    }

    /**
     * @deprecated Sine 1.2.24, use {@link WallConfig#isConditionOpBitwiseAllow()} instead.
     */
    @Deprecated
    public boolean isConditionOpBitwseAllow() {
        return isConditionOpBitwiseAllow();
    }

    /**
     *
     * @deprecated Sine 1.2.24, use {@link WallConfig#setConditionOpBitwiseAllow(boolean)} instead.
     */
    @Deprecated
    public void setConditionOpBitwseAllow(boolean conditionOpBitwseAllow) {
        setConditionOpBitwiseAllow(conditionOpBitwseAllow);
    }

    /**
     * 读取 WallConfig 上保存的 conditionOpBitwiseAllow 标志。
     *
     * @since 1.2.24
     */
    public boolean isConditionOpBitwiseAllow() {
        return conditionOpBitwiseAllow;
    }

    /**
     * 将 conditionOpBitwiseAllow 标志写入当前 WallConfig 实例。
     *
     * @since 1.2.24
     */
    public void setConditionOpBitwiseAllow(boolean conditionOpBitwiseAllow) {
        this.conditionOpBitwiseAllow = conditionOpBitwiseAllow;
    }

    /** 将 inited 标志写入当前 WallConfig 实例。 */
    public void setInited(boolean inited) {
        this.inited = inited;
    }

    /** 读取 WallConfig 上保存的 lockTableAllow 标志。 */
    public boolean isLockTableAllow() {
        return lockTableAllow;
    }

    /** 将 lockTableAllow 标志写入当前 WallConfig 实例。 */
    public void setLockTableAllow(boolean lockTableAllow) {
        this.lockTableAllow = lockTableAllow;
    }

    /** 读取 WallConfig 上保存的 startTransactionAllow 标志。 */
    public boolean isStartTransactionAllow() {
        return startTransactionAllow;
    }

    /** 将 startTransactionAllow 标志写入当前 WallConfig 实例。 */
    public void setStartTransactionAllow(boolean startTransactionAllow) {
        this.startTransactionAllow = startTransactionAllow;
    }

    /** 读取 WallConfig 上保存的 completeInsertValuesCheck 标志。 */
    public boolean isCompleteInsertValuesCheck() {
        return completeInsertValuesCheck;
    }

    /** 将 completeInsertValuesCheck 标志写入当前 WallConfig 实例。 */
    public void setCompleteInsertValuesCheck(boolean completeInsertValuesCheck) {
        this.completeInsertValuesCheck = completeInsertValuesCheck;
    }

    /** 读取 WallConfig 保存的 insertValuesCheckSize 数值。 */
    public int getInsertValuesCheckSize() {
        return insertValuesCheckSize;
    }

    /** 将 insertValuesCheckSize 数值写入当前 WallConfig 实例。 */
    public void setInsertValuesCheckSize(int insertValuesCheckSize) {
        this.insertValuesCheckSize = insertValuesCheckSize;
    }

    /** 读取 WallConfig 上保存的 blockAllow 标志。 */
    public boolean isBlockAllow() {
        return blockAllow;
    }

    /** 将 blockAllow 标志写入当前 WallConfig 实例。 */
    public void setBlockAllow(boolean blockAllow) {
        this.blockAllow = blockAllow;
    }

    public int getSelectLimit() {
        return selectLimit;
    }

    /** 将 selectLimit 数值写入当前 WallConfig 实例。 */
    public void setSelectLimit(int selectLimit) {
        this.selectLimit = selectLimit;
    }

    /** 读取 druid.wall.tenantColumn、druid.wall.selectAllow、druid.wall.selelctAllow 等配置项，更改当前实例相应的选项。 */
    public void configFromProperties(Properties properties) {
        {
            String propertyValue = properties.getProperty("druid.wall.tenantColumn");
            if (propertyValue != null) {
                this.setTenantColumn(propertyValue);
            }
        }
        {
            Boolean propertyValue = getBoolean(properties, "druid.wall.selectAllow");
            //Compatible with previous property
            if (propertyValue == null) {
                propertyValue = getBoolean(properties, "druid.wall.selelctAllow");
            }
            if (propertyValue != null) {
                this.setSelectAllow(propertyValue);
            }
        }
        {
            Boolean propertyValue = getBoolean(properties, "druid.wall.updateAllow");
            if (propertyValue != null) {
                this.setUpdateAllow(propertyValue);
            }
        }
        {
            Boolean propertyValue = getBoolean(properties, "druid.wall.deleteAllow");
            if (propertyValue != null) {
                this.setDeleteAllow(propertyValue);
            }
        }
        {
            Boolean propertyValue = getBoolean(properties, "druid.wall.insertAllow");
            if (propertyValue != null) {
                this.setInsertAllow(propertyValue);
            }
        }
        {
            Boolean propertyValue = getBoolean(properties, "druid.wall.multiStatementAllow");
            if (propertyValue != null) {
                this.setMultiStatementAllow(propertyValue);
            }
        }
        {
            Integer propertyValue = getInteger(properties, "druid.wall.selectLimit");
            if (propertyValue != null) {
                this.setSelectLimit(propertyValue);
            }
        }
        {
            String propertyValue = properties.getProperty("druid.wall.updateCheckColumns");
            if (propertyValue != null) {
                String[] items = propertyValue.split(",");
                for (String item : items) {
                    addUpdateCheckColumns(item);
                }
            }
        }
        {
            Boolean propertyValue = getBoolean(properties, "druid.wall.updateWhereNoneCheck");
            if (propertyValue != null) {
                this.setUpdateWhereNoneCheck(propertyValue);
            }
        }
        {
            Boolean propertyValue = getBoolean(properties, "druid.wall.deleteWhereNoneCheck");
            if (propertyValue != null) {
                this.setDeleteWhereNoneCheck(propertyValue);
            }
        }
    }

    /**
     *
     * @deprecated Since 1.2.24, use {@link WallConfig#addUpdateCheckColumns(String)} instead.
     */
    @Deprecated
    public void addUpdateCheckCoumns(String columnInfo) {
        addUpdateCheckColumns(columnInfo);
    }

    /**
     * 本类 configFromProperties、addUpdateCheckCoumns 会调用此方法，处理其中的 addUpdateCheckColumns 步骤。
     *
     * @since 1.2.24
     */
    public void addUpdateCheckColumns(String columnInfo) {
        String[] items = columnInfo.split("\\.");
        if (items.length != 2) {
            return;
        }
        String table = SQLUtils.normalize(items[0]).toLowerCase();
        String column = SQLUtils.normalize(items[1]).toLowerCase();
        Set<String> columns = this.updateCheckColumns.get(table);
        if (columns == null) {
            columns = new LinkedHashSet<String>();
            updateCheckColumns.put(table, columns);
        }
        columns.add(column);
    }

    public boolean isUpdateCheckTable(String tableName) {
        if (updateCheckColumns.isEmpty()) {
            return false;
        }
        String tableNameLower = SQLUtils.normalize(tableName).toLowerCase();
        return updateCheckColumns.containsKey(tableNameLower);
    }

    public Set<String> getUpdateCheckTable(String tableName) {
        if (updateCheckColumns.isEmpty()) {
            return null;
        }
        String tableNameLower = SQLUtils.normalize(tableName).toLowerCase();
        return updateCheckColumns.get(tableNameLower);
    }

    /** 向调用方提供当前对象持有的 WallUpdateCheckHandler，底层引用保存在 updateCheckHandler。 */
    public WallUpdateCheckHandler getUpdateCheckHandler() {
        return updateCheckHandler;
    }

    /** 用传入的 WallUpdateCheckHandler 替换当前 UpdateCheckHandler 属性引用。 */
    public void setUpdateCheckHandler(WallUpdateCheckHandler updateCheckHandler) {
        this.updateCheckHandler = updateCheckHandler;
    }
}
