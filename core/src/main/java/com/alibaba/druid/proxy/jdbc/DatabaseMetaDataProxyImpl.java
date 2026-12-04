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
package com.alibaba.druid.proxy.jdbc;

import java.sql.*;

/**
 * Created by wenshao on 26/05/2017.
 */
public class DatabaseMetaDataProxyImpl implements DatabaseMetaData {
    private DatabaseMetaData metaData;

    /** 初始化 DatabaseMetaDataProxyImpl，保存 metaData。 */
    public DatabaseMetaDataProxyImpl(DatabaseMetaData metaData) {
        this.metaData = metaData;
    }

    /** 由 metaData.allProceduresAreCallable 完成返回值计算。 */
    @Override
    public boolean allProceduresAreCallable() throws SQLException {
        return metaData.allProceduresAreCallable();
    }

    /** 由 metaData.allTablesAreSelectable 完成返回值计算。 */
    @Override
    public boolean allTablesAreSelectable() throws SQLException {
        return metaData.allTablesAreSelectable();
    }

    /** 由 metaData.getURL 完成返回值计算。 */
    @Override
    public String getURL() throws SQLException {
        return metaData.getURL();
    }

    /** 由 metaData.getUserName 完成返回值计算。 */
    @Override
    public String getUserName() throws SQLException {
        return metaData.getUserName();
    }

    /** 由 metaData.isReadOnly 完成返回值计算。 */
    @Override
    public boolean isReadOnly() throws SQLException {
        return metaData.isReadOnly();
    }

    /** 由 metaData.nullsAreSortedHigh 完成返回值计算。 */
    @Override
    public boolean nullsAreSortedHigh() throws SQLException {
        return metaData.nullsAreSortedHigh();
    }

    /** 由 metaData.nullsAreSortedLow 完成返回值计算。 */
    @Override
    public boolean nullsAreSortedLow() throws SQLException {
        return metaData.nullsAreSortedLow();
    }

    /** 由 metaData.nullsAreSortedAtStart 完成返回值计算。 */
    @Override
    public boolean nullsAreSortedAtStart() throws SQLException {
        return metaData.nullsAreSortedAtStart();
    }

    /** 由 metaData.nullsAreSortedAtEnd 完成返回值计算。 */
    @Override
    public boolean nullsAreSortedAtEnd() throws SQLException {
        return metaData.nullsAreSortedAtEnd();
    }

    /** 由 metaData.getDatabaseProductName 完成返回值计算。 */
    @Override
    public String getDatabaseProductName() throws SQLException {
        return metaData.getDatabaseProductName();
    }

    /** 由 metaData.getDatabaseProductVersion 完成返回值计算。 */
    @Override
    public String getDatabaseProductVersion() throws SQLException {
        return metaData.getDatabaseProductVersion();
    }

    /** 由 metaData.getDriverName 完成返回值计算。 */
    @Override
    public String getDriverName() throws SQLException {
        return metaData.getDriverName();
    }

    /** 由 metaData.getDriverVersion 完成返回值计算。 */
    @Override
    public String getDriverVersion() throws SQLException {
        return metaData.getDriverVersion();
    }

    /** 由 metaData.getDriverMajorVersion 完成返回值计算。 */
    @Override
    public int getDriverMajorVersion() {
        return metaData.getDriverMajorVersion();
    }

    /** 由 metaData.getDriverMinorVersion 完成返回值计算。 */
    @Override
    public int getDriverMinorVersion() {
        return metaData.getDriverMinorVersion();
    }

    /** 由 metaData.usesLocalFiles 完成返回值计算。 */
    @Override
    public boolean usesLocalFiles() throws SQLException {
        return metaData.usesLocalFiles();
    }

    /** 由 metaData.usesLocalFilePerTable 完成返回值计算。 */
    @Override
    public boolean usesLocalFilePerTable() throws SQLException {
        return metaData.usesLocalFilePerTable();
    }

    /** 由 metaData.supportsMixedCaseIdentifiers 完成返回值计算。 */
    @Override
    public boolean supportsMixedCaseIdentifiers() throws SQLException {
        return metaData.supportsMixedCaseIdentifiers();
    }

    /** 由 metaData.storesUpperCaseIdentifiers 完成返回值计算。 */
    @Override
    public boolean storesUpperCaseIdentifiers() throws SQLException {
        return metaData.storesUpperCaseIdentifiers();
    }

    /** 由 metaData.storesMixedCaseIdentifiers 完成返回值计算。 */
    @Override
    public boolean storesLowerCaseIdentifiers() throws SQLException {
        return metaData.storesMixedCaseIdentifiers();
    }

    /** 由 metaData.supportsMixedCaseIdentifiers 完成返回值计算。 */
    @Override
    public boolean storesMixedCaseIdentifiers() throws SQLException {
        return metaData.supportsMixedCaseIdentifiers();
    }

    /** 由 metaData.supportsMixedCaseQuotedIdentifiers 完成返回值计算。 */
    @Override
    public boolean supportsMixedCaseQuotedIdentifiers() throws SQLException {
        return metaData.supportsMixedCaseQuotedIdentifiers();
    }

    /** 由 metaData.storesUpperCaseIdentifiers 完成返回值计算。 */
    @Override
    public boolean storesUpperCaseQuotedIdentifiers() throws SQLException {
        return metaData.storesUpperCaseIdentifiers();
    }

    /** 由 metaData.storesLowerCaseQuotedIdentifiers 完成返回值计算。 */
    @Override
    public boolean storesLowerCaseQuotedIdentifiers() throws SQLException {
        return metaData.storesLowerCaseQuotedIdentifiers();
    }

    /** 由 metaData.storesMixedCaseQuotedIdentifiers 完成返回值计算。 */
    @Override
    public boolean storesMixedCaseQuotedIdentifiers() throws SQLException {
        return metaData.storesMixedCaseQuotedIdentifiers();
    }

    /** 由 metaData.getIdentifierQuoteString 完成返回值计算。 */
    @Override
    public String getIdentifierQuoteString() throws SQLException {
        return metaData.getIdentifierQuoteString();
    }

    /** 由 metaData.getSQLKeywords 完成返回值计算。 */
    @Override
    public String getSQLKeywords() throws SQLException {
        return metaData.getSQLKeywords();
    }

    /** 由 metaData.getNumericFunctions 完成返回值计算。 */
    @Override
    public String getNumericFunctions() throws SQLException {
        return metaData.getNumericFunctions();
    }

    /** 由 metaData.getStringFunctions 完成返回值计算。 */
    @Override
    public String getStringFunctions() throws SQLException {
        return metaData.getStringFunctions();
    }

    /** 由 metaData.getSystemFunctions 完成返回值计算。 */
    @Override
    public String getSystemFunctions() throws SQLException {
        return metaData.getSystemFunctions();
    }

    /** 由 metaData.getTimeDateFunctions 完成返回值计算。 */
    @Override
    public String getTimeDateFunctions() throws SQLException {
        return metaData.getTimeDateFunctions();
    }

    /** 由 metaData.getSearchStringEscape 完成返回值计算。 */
    @Override
    public String getSearchStringEscape() throws SQLException {
        return metaData.getSearchStringEscape();
    }

    /** 由 metaData.getExtraNameCharacters 完成返回值计算。 */
    @Override
    public String getExtraNameCharacters() throws SQLException {
        return metaData.getExtraNameCharacters();
    }

    /** 由 metaData.supportsAlterTableWithAddColumn 完成返回值计算。 */
    @Override
    public boolean supportsAlterTableWithAddColumn() throws SQLException {
        return metaData.supportsAlterTableWithAddColumn();
    }

    /** 由 metaData.supportsAlterTableWithDropColumn 完成返回值计算。 */
    @Override
    public boolean supportsAlterTableWithDropColumn() throws SQLException {
        return metaData.supportsAlterTableWithDropColumn();
    }

    /** 由 metaData.supportsColumnAliasing 完成返回值计算。 */
    @Override
    public boolean supportsColumnAliasing() throws SQLException {
        return metaData.supportsColumnAliasing();
    }

    /** 由 metaData.nullPlusNonNullIsNull 完成返回值计算。 */
    @Override
    public boolean nullPlusNonNullIsNull() throws SQLException {
        return metaData.nullPlusNonNullIsNull();
    }

    /** 由 metaData.supportsConvert 完成返回值计算。 */
    @Override
    public boolean supportsConvert() throws SQLException {
        return metaData.supportsConvert();
    }

    /** 由 metaData.supportsConvert 完成返回值计算。 */
    @Override
    public boolean supportsConvert(int fromType, int toType) throws SQLException {
        return metaData.supportsConvert(fromType, toType);
    }

    /** 由 metaData.supportsTableCorrelationNames 完成返回值计算。 */
    @Override
    public boolean supportsTableCorrelationNames() throws SQLException {
        return metaData.supportsTableCorrelationNames();
    }

    /** 由 metaData.supportsDifferentTableCorrelationNames 完成返回值计算。 */
    @Override
    public boolean supportsDifferentTableCorrelationNames() throws SQLException {
        return metaData.supportsDifferentTableCorrelationNames();
    }

    /** 由 metaData.supportsExpressionsInOrderBy 完成返回值计算。 */
    @Override
    public boolean supportsExpressionsInOrderBy() throws SQLException {
        return metaData.supportsExpressionsInOrderBy();
    }

    /** 由 metaData.supportsOrderByUnrelated 完成返回值计算。 */
    @Override
    public boolean supportsOrderByUnrelated() throws SQLException {
        return metaData.supportsOrderByUnrelated();
    }

    /** 由 metaData.supportsGroupBy 完成返回值计算。 */
    @Override
    public boolean supportsGroupBy() throws SQLException {
        return metaData.supportsGroupBy();
    }

    /** 由 metaData.supportsGroupByUnrelated 完成返回值计算。 */
    @Override
    public boolean supportsGroupByUnrelated() throws SQLException {
        return metaData.supportsGroupByUnrelated();
    }

    /** 由 metaData.supportsGroupByBeyondSelect 完成返回值计算。 */
    @Override
    public boolean supportsGroupByBeyondSelect() throws SQLException {
        return metaData.supportsGroupByBeyondSelect();
    }

    /** 由 metaData.supportsLikeEscapeClause 完成返回值计算。 */
    @Override
    public boolean supportsLikeEscapeClause() throws SQLException {
        return metaData.supportsLikeEscapeClause();
    }

    /** 由 metaData.supportsMultipleResultSets 完成返回值计算。 */
    @Override
    public boolean supportsMultipleResultSets() throws SQLException {
        return metaData.supportsMultipleResultSets();
    }

    /** 由 metaData.supportsMultipleTransactions 完成返回值计算。 */
    @Override
    public boolean supportsMultipleTransactions() throws SQLException {
        return metaData.supportsMultipleTransactions();
    }

    /** 由 metaData.supportsNonNullableColumns 完成返回值计算。 */
    @Override
    public boolean supportsNonNullableColumns() throws SQLException {
        return metaData.supportsNonNullableColumns();
    }

    /** 由 metaData.supportsMinimumSQLGrammar 完成返回值计算。 */
    @Override
    public boolean supportsMinimumSQLGrammar() throws SQLException {
        return metaData.supportsMinimumSQLGrammar();
    }

    /** 由 metaData.supportsCoreSQLGrammar 完成返回值计算。 */
    @Override
    public boolean supportsCoreSQLGrammar() throws SQLException {
        return metaData.supportsCoreSQLGrammar();
    }

    /** 由 metaData.supportsExtendedSQLGrammar 完成返回值计算。 */
    @Override
    public boolean supportsExtendedSQLGrammar() throws SQLException {
        return metaData.supportsExtendedSQLGrammar();
    }

    /** 由 metaData.supportsANSI92EntryLevelSQL 完成返回值计算。 */
    @Override
    public boolean supportsANSI92EntryLevelSQL() throws SQLException {
        return metaData.supportsANSI92EntryLevelSQL();
    }

    /** 由 metaData.supportsANSI92IntermediateSQL 完成返回值计算。 */
    @Override
    public boolean supportsANSI92IntermediateSQL() throws SQLException {
        return metaData.supportsANSI92IntermediateSQL();
    }

    /** 由 metaData.supportsANSI92FullSQL 完成返回值计算。 */
    @Override
    public boolean supportsANSI92FullSQL() throws SQLException {
        return metaData.supportsANSI92FullSQL();
    }

    /** 由 metaData.supportsIntegrityEnhancementFacility 完成返回值计算。 */
    @Override
    public boolean supportsIntegrityEnhancementFacility() throws SQLException {
        return metaData.supportsIntegrityEnhancementFacility();
    }

    /** 由 metaData.supportsOuterJoins 完成返回值计算。 */
    @Override
    public boolean supportsOuterJoins() throws SQLException {
        return metaData.supportsOuterJoins();
    }

    /** 由 metaData.supportsFullOuterJoins 完成返回值计算。 */
    @Override
    public boolean supportsFullOuterJoins() throws SQLException {
        return metaData.supportsFullOuterJoins();
    }

    /** 由 metaData.supportsLimitedOuterJoins 完成返回值计算。 */
    @Override
    public boolean supportsLimitedOuterJoins() throws SQLException {
        return metaData.supportsLimitedOuterJoins();
    }

    /** 由 metaData.getSchemaTerm 完成返回值计算。 */
    @Override
    public String getSchemaTerm() throws SQLException {
        return metaData.getSchemaTerm();
    }

    /** 由 metaData.getProcedureTerm 完成返回值计算。 */
    @Override
    public String getProcedureTerm() throws SQLException {
        return metaData.getProcedureTerm();
    }

    /** 由 metaData.getCatalogTerm 完成返回值计算。 */
    @Override
    public String getCatalogTerm() throws SQLException {
        return metaData.getCatalogTerm();
    }

    /** 由 metaData.isCatalogAtStart 完成返回值计算。 */
    @Override
    public boolean isCatalogAtStart() throws SQLException {
        return metaData.isCatalogAtStart();
    }

    /** 由 metaData.getCatalogSeparator 完成返回值计算。 */
    @Override
    public String getCatalogSeparator() throws SQLException {
        return metaData.getCatalogSeparator();
    }

    /** 由 metaData.supportsSchemasInDataManipulation 完成返回值计算。 */
    @Override
    public boolean supportsSchemasInDataManipulation() throws SQLException {
        return metaData.supportsSchemasInDataManipulation();
    }

    /** 由 metaData.supportsSchemasInProcedureCalls 完成返回值计算。 */
    @Override
    public boolean supportsSchemasInProcedureCalls() throws SQLException {
        return metaData.supportsSchemasInProcedureCalls();
    }

    /** 由 metaData.supportsSchemasInTableDefinitions 完成返回值计算。 */
    @Override
    public boolean supportsSchemasInTableDefinitions() throws SQLException {
        return metaData.supportsSchemasInTableDefinitions();
    }

    /** 由 metaData.supportsSchemasInIndexDefinitions 完成返回值计算。 */
    @Override
    public boolean supportsSchemasInIndexDefinitions() throws SQLException {
        return metaData.supportsSchemasInIndexDefinitions();
    }

    /** 由 metaData.supportsSchemasInPrivilegeDefinitions 完成返回值计算。 */
    @Override
    public boolean supportsSchemasInPrivilegeDefinitions() throws SQLException {
        return metaData.supportsSchemasInPrivilegeDefinitions();
    }

    /** 由 metaData.supportsCatalogsInDataManipulation 完成返回值计算。 */
    @Override
    public boolean supportsCatalogsInDataManipulation() throws SQLException {
        return metaData.supportsCatalogsInDataManipulation();
    }

    /** 由 metaData.supportsCatalogsInProcedureCalls 完成返回值计算。 */
    @Override
    public boolean supportsCatalogsInProcedureCalls() throws SQLException {
        return metaData.supportsCatalogsInProcedureCalls();
    }

    /** 由 metaData.supportsCatalogsInTableDefinitions 完成返回值计算。 */
    @Override
    public boolean supportsCatalogsInTableDefinitions() throws SQLException {
        return metaData.supportsCatalogsInTableDefinitions();
    }

    /** 由 metaData.supportsCatalogsInIndexDefinitions 完成返回值计算。 */
    @Override
    public boolean supportsCatalogsInIndexDefinitions() throws SQLException {
        return metaData.supportsCatalogsInIndexDefinitions();
    }

    /** 由 metaData.supportsCatalogsInPrivilegeDefinitions 完成返回值计算。 */
    @Override
    public boolean supportsCatalogsInPrivilegeDefinitions() throws SQLException {
        return metaData.supportsCatalogsInPrivilegeDefinitions();
    }

    /** 由 metaData.supportsPositionedDelete 完成返回值计算。 */
    @Override
    public boolean supportsPositionedDelete() throws SQLException {
        return metaData.supportsPositionedDelete();
    }

    /** 由 metaData.supportsPositionedUpdate 完成返回值计算。 */
    @Override
    public boolean supportsPositionedUpdate() throws SQLException {
        return metaData.supportsPositionedUpdate();
    }

    /** 由 metaData.supportsSelectForUpdate 完成返回值计算。 */
    @Override
    public boolean supportsSelectForUpdate() throws SQLException {
        return metaData.supportsSelectForUpdate();
    }

    /** 由 metaData.supportsStoredProcedures 完成返回值计算。 */
    @Override
    public boolean supportsStoredProcedures() throws SQLException {
        return metaData.supportsStoredProcedures();
    }

    /** 由 metaData.supportsSubqueriesInComparisons 完成返回值计算。 */
    @Override
    public boolean supportsSubqueriesInComparisons() throws SQLException {
        return metaData.supportsSubqueriesInComparisons();
    }

    /** 由 metaData.supportsSubqueriesInExists 完成返回值计算。 */
    @Override
    public boolean supportsSubqueriesInExists() throws SQLException {
        return metaData.supportsSubqueriesInExists();
    }

    /** 由 metaData.supportsSubqueriesInIns 完成返回值计算。 */
    @Override
    public boolean supportsSubqueriesInIns() throws SQLException {
        return metaData.supportsSubqueriesInIns();
    }

    /** 由 metaData.supportsSubqueriesInQuantifieds 完成返回值计算。 */
    @Override
    public boolean supportsSubqueriesInQuantifieds() throws SQLException {
        return metaData.supportsSubqueriesInQuantifieds();
    }

    /** 由 metaData.supportsCorrelatedSubqueries 完成返回值计算。 */
    @Override
    public boolean supportsCorrelatedSubqueries() throws SQLException {
        return metaData.supportsCorrelatedSubqueries();
    }

    /** 由 metaData.supportsUnion 完成返回值计算。 */
    @Override
    public boolean supportsUnion() throws SQLException {
        return metaData.supportsUnion();
    }

    /** 由 metaData.supportsUnionAll 完成返回值计算。 */
    @Override
    public boolean supportsUnionAll() throws SQLException {
        return metaData.supportsUnionAll();
    }

    /** 由 metaData.supportsOpenCursorsAcrossCommit 完成返回值计算。 */
    @Override
    public boolean supportsOpenCursorsAcrossCommit() throws SQLException {
        return metaData.supportsOpenCursorsAcrossCommit();
    }

    /** 由 metaData.supportsOpenCursorsAcrossRollback 完成返回值计算。 */
    @Override
    public boolean supportsOpenCursorsAcrossRollback() throws SQLException {
        return metaData.supportsOpenCursorsAcrossRollback();
    }

    /** 由 metaData.supportsOpenStatementsAcrossCommit 完成返回值计算。 */
    @Override
    public boolean supportsOpenStatementsAcrossCommit() throws SQLException {
        return metaData.supportsOpenStatementsAcrossCommit();
    }

    /** 由 metaData.supportsOpenStatementsAcrossRollback 完成返回值计算。 */
    @Override
    public boolean supportsOpenStatementsAcrossRollback() throws SQLException {
        return metaData.supportsOpenStatementsAcrossRollback();
    }

    /** 由 metaData.getMaxBinaryLiteralLength 完成返回值计算。 */
    @Override
    public int getMaxBinaryLiteralLength() throws SQLException {
        return metaData.getMaxBinaryLiteralLength();
    }

    /** 由 metaData.getMaxCharLiteralLength 完成返回值计算。 */
    @Override
    public int getMaxCharLiteralLength() throws SQLException {
        return metaData.getMaxCharLiteralLength();
    }

    /** 由 metaData.getMaxColumnNameLength 完成返回值计算。 */
    @Override
    public int getMaxColumnNameLength() throws SQLException {
        return metaData.getMaxColumnNameLength();
    }

    /** 由 metaData.getMaxColumnsInGroupBy 完成返回值计算。 */
    @Override
    public int getMaxColumnsInGroupBy() throws SQLException {
        return metaData.getMaxColumnsInGroupBy();
    }

    /** 由 metaData.getMaxColumnsInIndex 完成返回值计算。 */
    @Override
    public int getMaxColumnsInIndex() throws SQLException {
        return metaData.getMaxColumnsInIndex();
    }

    /** 由 metaData.getMaxColumnsInOrderBy 完成返回值计算。 */
    @Override
    public int getMaxColumnsInOrderBy() throws SQLException {
        return metaData.getMaxColumnsInOrderBy();
    }

    /** 由 metaData.getMaxColumnsInSelect 完成返回值计算。 */
    @Override
    public int getMaxColumnsInSelect() throws SQLException {
        return metaData.getMaxColumnsInSelect();
    }

    /** 由 metaData.getMaxColumnsInTable 完成返回值计算。 */
    @Override
    public int getMaxColumnsInTable() throws SQLException {
        return metaData.getMaxColumnsInTable();
    }

    /** 由 metaData.getMaxConnections 完成返回值计算。 */
    @Override
    public int getMaxConnections() throws SQLException {
        return metaData.getMaxConnections();
    }

    /** 由 metaData.getMaxCursorNameLength 完成返回值计算。 */
    @Override
    public int getMaxCursorNameLength() throws SQLException {
        return metaData.getMaxCursorNameLength();
    }

    /** 由 metaData.getMaxIndexLength 完成返回值计算。 */
    @Override
    public int getMaxIndexLength() throws SQLException {
        return metaData.getMaxIndexLength();
    }

    /** 由 metaData.getMaxSchemaNameLength 完成返回值计算。 */
    @Override
    public int getMaxSchemaNameLength() throws SQLException {
        return metaData.getMaxSchemaNameLength();
    }

    /** 由 metaData.getMaxProcedureNameLength 完成返回值计算。 */
    @Override
    public int getMaxProcedureNameLength() throws SQLException {
        return metaData.getMaxProcedureNameLength();
    }

    /** 由 metaData.getMaxCatalogNameLength 完成返回值计算。 */
    @Override
    public int getMaxCatalogNameLength() throws SQLException {
        return metaData.getMaxCatalogNameLength();
    }

    /** 由 metaData.getMaxRowSize 完成返回值计算。 */
    @Override
    public int getMaxRowSize() throws SQLException {
        return metaData.getMaxRowSize();
    }

    /** 由 metaData.doesMaxRowSizeIncludeBlobs 完成返回值计算。 */
    @Override
    public boolean doesMaxRowSizeIncludeBlobs() throws SQLException {
        return metaData.doesMaxRowSizeIncludeBlobs();
    }

    /** 由 metaData.getMaxStatementLength 完成返回值计算。 */
    @Override
    public int getMaxStatementLength() throws SQLException {
        return metaData.getMaxStatementLength();
    }

    /** 由 metaData.getMaxStatements 完成返回值计算。 */
    @Override
    public int getMaxStatements() throws SQLException {
        return metaData.getMaxStatements();
    }

    /** 由 metaData.getMaxTableNameLength 完成返回值计算。 */
    @Override
    public int getMaxTableNameLength() throws SQLException {
        return metaData.getMaxTableNameLength();
    }

    /** 由 metaData.getMaxTablesInSelect 完成返回值计算。 */
    @Override
    public int getMaxTablesInSelect() throws SQLException {
        return metaData.getMaxTablesInSelect();
    }

    /** 由 metaData.getMaxUserNameLength 完成返回值计算。 */
    @Override
    public int getMaxUserNameLength() throws SQLException {
        return metaData.getMaxUserNameLength();
    }

    /** 由 metaData.getDefaultTransactionIsolation 完成返回值计算。 */
    @Override
    public int getDefaultTransactionIsolation() throws SQLException {
        return metaData.getDefaultTransactionIsolation();
    }

    /** 由 metaData.supportsTransactions 完成返回值计算。 */
    @Override
    public boolean supportsTransactions() throws SQLException {
        return metaData.supportsTransactions();
    }

    /** 由 metaData.supportsTransactionIsolationLevel 完成返回值计算。 */
    @Override
    public boolean supportsTransactionIsolationLevel(int level) throws SQLException {
        return metaData.supportsTransactionIsolationLevel(level);
    }

    /** 由 metaData.supportsDataDefinitionAndDataManipulationTransactions 完成返回值计算。 */
    @Override
    public boolean supportsDataDefinitionAndDataManipulationTransactions() throws SQLException {
        return metaData.supportsDataDefinitionAndDataManipulationTransactions();
    }

    /** 由 metaData.supportsDataManipulationTransactionsOnly 完成返回值计算。 */
    @Override
    public boolean supportsDataManipulationTransactionsOnly() throws SQLException {
        return metaData.supportsDataManipulationTransactionsOnly();
    }

    /** 由 metaData.dataDefinitionCausesTransactionCommit 完成返回值计算。 */
    @Override
    public boolean dataDefinitionCausesTransactionCommit() throws SQLException {
        return metaData.dataDefinitionCausesTransactionCommit();
    }

    /** 由 metaData.dataDefinitionIgnoredInTransactions 完成返回值计算。 */
    @Override
    public boolean dataDefinitionIgnoredInTransactions() throws SQLException {
        return metaData.dataDefinitionIgnoredInTransactions();
    }

    /** 由 metaData.getProcedures 完成返回值计算。 */
    @Override
    public ResultSet getProcedures(String catalog,
                                   String schemaPattern,
                                   String procedureNamePattern) throws SQLException {
        return metaData.getProcedures(catalog, schemaPattern, procedureNamePattern);
    }

    /** 由 metaData.getProcedureColumns 完成返回值计算。 */
    @Override
    public ResultSet getProcedureColumns(String catalog,
                                         String schemaPattern,
                                         String procedureNamePattern,
                                         String columnNamePattern) throws SQLException {
        return metaData.getProcedureColumns(catalog, schemaPattern, procedureNamePattern, columnNamePattern);
    }

    /** 由 metaData.getTables 完成返回值计算。 */
    @Override
    public ResultSet getTables(String catalog,
                               String schemaPattern,
                               String tableNamePattern,
                               String[] types) throws SQLException {
        return metaData.getTables(catalog, schemaPattern, tableNamePattern, types);
    }

    /** 由 metaData.getSchemas 完成返回值计算。 */
    @Override
    public ResultSet getSchemas() throws SQLException {
        return metaData.getSchemas();
    }

    /** 由 metaData.getCatalogs 完成返回值计算。 */
    @Override
    public ResultSet getCatalogs() throws SQLException {
        return metaData.getCatalogs();
    }

    /** 由 metaData.getTableTypes 完成返回值计算。 */
    @Override
    public ResultSet getTableTypes() throws SQLException {
        return metaData.getTableTypes();
    }

    /** 由 metaData.getColumns 完成返回值计算。 */
    @Override
    public ResultSet getColumns(String catalog,
                                String schemaPattern,
                                String tableNamePattern,
                                String columnNamePattern) throws SQLException {
        return metaData.getColumns(catalog, schemaPattern, tableNamePattern, columnNamePattern);
    }

    /** 由 metaData.getColumnPrivileges 完成返回值计算。 */
    @Override
    public ResultSet getColumnPrivileges(String catalog,
                                         String schema,
                                         String table,
                                         String columnNamePattern) throws SQLException {
        return metaData.getColumnPrivileges(catalog, schema, table, columnNamePattern);
    }

    /** 由 metaData.getTablePrivileges 完成返回值计算。 */
    @Override
    public ResultSet getTablePrivileges(String catalog,
                                        String schemaPattern,
                                        String tableNamePattern) throws SQLException {
        return metaData.getTablePrivileges(catalog, schemaPattern, tableNamePattern);
    }

    /** 由 metaData.getBestRowIdentifier 完成返回值计算。 */
    @Override
    public ResultSet getBestRowIdentifier(String catalog,
                                          String schema,
                                          String table,
                                          int scope,
                                          boolean nullable) throws SQLException {
        return metaData.getBestRowIdentifier(catalog, schema, table, scope, nullable);
    }

    /** 由 metaData.getVersionColumns 完成返回值计算。 */
    @Override
    public ResultSet getVersionColumns(String catalog, String schema, String table) throws SQLException {
        return metaData.getVersionColumns(catalog, schema, table);
    }

    /** 由 metaData.getPrimaryKeys 完成返回值计算。 */
    @Override
    public ResultSet getPrimaryKeys(String catalog, String schema, String table) throws SQLException {
        return metaData.getPrimaryKeys(catalog, schema, table);
    }

    /** 由 metaData.getImportedKeys 完成返回值计算。 */
    @Override
    public ResultSet getImportedKeys(String catalog, String schema, String table) throws SQLException {
        return metaData.getImportedKeys(catalog, schema, table);
    }

    /** 由 metaData.getExportedKeys 完成返回值计算。 */
    @Override
    public ResultSet getExportedKeys(String catalog, String schema, String table) throws SQLException {
        return metaData.getExportedKeys(catalog, schema, table);
    }

    /** 由 metaData.getCrossReference 完成返回值计算。 */
    @Override
    public ResultSet getCrossReference(String parentCatalog,
                                       String parentSchema,
                                       String parentTable,
                                       String foreignCatalog,
                                       String foreignSchema,
                                       String foreignTable) throws SQLException {
        return metaData.getCrossReference(parentCatalog, parentSchema, parentTable, foreignCatalog, foreignSchema, foreignTable);
    }

    /** 由 metaData.getTypeInfo 完成返回值计算。 */
    @Override
    public ResultSet getTypeInfo() throws SQLException {
        return metaData.getTypeInfo();
    }

    /** 由 metaData.getIndexInfo 完成返回值计算。 */
    @Override
    public ResultSet getIndexInfo(String catalog,
                                  String schema,
                                  String table,
                                  boolean unique,
                                  boolean approximate) throws SQLException {
        return metaData.getIndexInfo(catalog, schema, table, unique, approximate);
    }

    /** 由 metaData.supportsResultSetType 完成返回值计算。 */
    @Override
    public boolean supportsResultSetType(int type) throws SQLException {
        return metaData.supportsResultSetType(type);
    }

    /** 由 metaData.supportsResultSetConcurrency 完成返回值计算。 */
    @Override
    public boolean supportsResultSetConcurrency(int type, int concurrency) throws SQLException {
        return metaData.supportsResultSetConcurrency(type, concurrency);
    }

    /** 由 metaData.ownUpdatesAreVisible 完成返回值计算。 */
    @Override
    public boolean ownUpdatesAreVisible(int type) throws SQLException {
        return metaData.ownUpdatesAreVisible(type);
    }

    /** 由 metaData.ownDeletesAreVisible 完成返回值计算。 */
    @Override
    public boolean ownDeletesAreVisible(int type) throws SQLException {
        return metaData.ownDeletesAreVisible(type);
    }

    /** 由 metaData.ownInsertsAreVisible 完成返回值计算。 */
    @Override
    public boolean ownInsertsAreVisible(int type) throws SQLException {
        return metaData.ownInsertsAreVisible(type);
    }

    /** 由 metaData.othersUpdatesAreVisible 完成返回值计算。 */
    @Override
    public boolean othersUpdatesAreVisible(int type) throws SQLException {
        return metaData.othersUpdatesAreVisible(type);
    }

    /** 由 metaData.othersDeletesAreVisible 完成返回值计算。 */
    @Override
    public boolean othersDeletesAreVisible(int type) throws SQLException {
        return metaData.othersDeletesAreVisible(type);
    }

    /** 由 metaData.othersInsertsAreVisible 完成返回值计算。 */
    @Override
    public boolean othersInsertsAreVisible(int type) throws SQLException {
        return metaData.othersInsertsAreVisible(type);
    }

    /** 由 metaData.updatesAreDetected 完成返回值计算。 */
    @Override
    public boolean updatesAreDetected(int type) throws SQLException {
        return metaData.updatesAreDetected(type);
    }

    /** 由 metaData.deletesAreDetected 完成返回值计算。 */
    @Override
    public boolean deletesAreDetected(int type) throws SQLException {
        return metaData.deletesAreDetected(type);
    }

    /** 由 metaData.insertsAreDetected 完成返回值计算。 */
    @Override
    public boolean insertsAreDetected(int type) throws SQLException {
        return metaData.insertsAreDetected(type);
    }

    /** 由 metaData.supportsBatchUpdates 完成返回值计算。 */
    @Override
    public boolean supportsBatchUpdates() throws SQLException {
        return metaData.supportsBatchUpdates();
    }

    /** 由 metaData.getUDTs 完成返回值计算。 */
    @Override
    public ResultSet getUDTs(String catalog,
                             String schemaPattern,
                             String typeNamePattern,
                             int[] types) throws SQLException {
        return metaData.getUDTs(catalog, schemaPattern, typeNamePattern, types);
    }

    /** 由 metaData.getConnection 完成返回值计算。 */
    @Override
    public Connection getConnection() throws SQLException {
        return metaData.getConnection();
    }

    /** 由 metaData.supportsSavepoints 完成返回值计算。 */
    @Override
    public boolean supportsSavepoints() throws SQLException {
        return metaData.supportsSavepoints();
    }

    /** 由 metaData.supportsNamedParameters 完成返回值计算。 */
    @Override
    public boolean supportsNamedParameters() throws SQLException {
        return metaData.supportsNamedParameters();
    }

    /** 由 metaData.supportsMultipleOpenResults 完成返回值计算。 */
    @Override
    public boolean supportsMultipleOpenResults() throws SQLException {
        return metaData.supportsMultipleOpenResults();
    }

    /** 由 metaData.supportsGetGeneratedKeys 完成返回值计算。 */
    @Override
    public boolean supportsGetGeneratedKeys() throws SQLException {
        return metaData.supportsGetGeneratedKeys();
    }

    /** 由 metaData.getSuperTypes 完成返回值计算。 */
    @Override
    public ResultSet getSuperTypes(String catalog, String schemaPattern, String typeNamePattern) throws SQLException {
        return metaData.getSuperTypes(catalog, schemaPattern, typeNamePattern);
    }

    /** 由 metaData.getSuperTypes 完成返回值计算。 */
    @Override
    public ResultSet getSuperTables(String catalog, String schemaPattern, String tableNamePattern) throws SQLException {
        return metaData.getSuperTypes(catalog, schemaPattern, tableNamePattern);
    }

    /** 由 metaData.getAttributes 完成返回值计算。 */
    @Override
    public ResultSet getAttributes(String catalog,
                                   String schemaPattern,
                                   String typeNamePattern,
                                   String attributeNamePattern) throws SQLException {
        return metaData.getAttributes(catalog, schemaPattern, typeNamePattern, attributeNamePattern);
    }

    /** 由 metaData.supportsResultSetHoldability 完成返回值计算。 */
    @Override
    public boolean supportsResultSetHoldability(int holdability) throws SQLException {
        return metaData.supportsResultSetHoldability(holdability);
    }

    /** 由 metaData.getResultSetHoldability 完成返回值计算。 */
    @Override
    public int getResultSetHoldability() throws SQLException {
        return metaData.getResultSetHoldability();
    }

    /** 由 metaData.getDatabaseMajorVersion 完成返回值计算。 */
    @Override
    public int getDatabaseMajorVersion() throws SQLException {
        return metaData.getDatabaseMajorVersion();
    }

    /** 由 metaData.getDatabaseMinorVersion 完成返回值计算。 */
    @Override
    public int getDatabaseMinorVersion() throws SQLException {
        return metaData.getDatabaseMinorVersion();
    }

    /** 由 metaData.getJDBCMajorVersion 完成返回值计算。 */
    @Override
    public int getJDBCMajorVersion() throws SQLException {
        return metaData.getJDBCMajorVersion();
    }

    /** 由 metaData.getJDBCMinorVersion 完成返回值计算。 */
    @Override
    public int getJDBCMinorVersion() throws SQLException {
        return metaData.getJDBCMinorVersion();
    }

    /** 由 metaData.getSQLStateType 完成返回值计算。 */
    @Override
    public int getSQLStateType() throws SQLException {
        return metaData.getSQLStateType();
    }

    /** 由 metaData.locatorsUpdateCopy 完成返回值计算。 */
    @Override
    public boolean locatorsUpdateCopy() throws SQLException {
        return metaData.locatorsUpdateCopy();
    }

    /** 由 metaData.supportsStatementPooling 完成返回值计算。 */
    @Override
    public boolean supportsStatementPooling() throws SQLException {
        return metaData.supportsStatementPooling();
    }

    /** 由 metaData.getRowIdLifetime 完成返回值计算。 */
    @Override
    public RowIdLifetime getRowIdLifetime() throws SQLException {
        return metaData.getRowIdLifetime();
    }

    /** 由 metaData.getSchemas 完成返回值计算。 */
    @Override
    public ResultSet getSchemas(String catalog, String schemaPattern) throws SQLException {
        return metaData.getSchemas(catalog, schemaPattern);
    }

    /** 由 metaData.supportsStoredFunctionsUsingCallSyntax 完成返回值计算。 */
    @Override
    public boolean supportsStoredFunctionsUsingCallSyntax() throws SQLException {
        return metaData.supportsStoredFunctionsUsingCallSyntax();
    }

    /** 由 metaData.autoCommitFailureClosesAllResultSets 完成返回值计算。 */
    @Override
    public boolean autoCommitFailureClosesAllResultSets() throws SQLException {
        return metaData.autoCommitFailureClosesAllResultSets();
    }

    /** 由 metaData.getClientInfoProperties 完成返回值计算。 */
    @Override
    public ResultSet getClientInfoProperties() throws SQLException {
        return metaData.getClientInfoProperties();
    }

    /** 由 metaData.getFunctions 完成返回值计算。 */
    @Override
    public ResultSet getFunctions(String catalog,
                                  String schemaPattern,
                                  String functionNamePattern) throws SQLException {
        return metaData.getFunctions(catalog, schemaPattern, functionNamePattern);
    }

    /** 由 metaData.getFunctionColumns 完成返回值计算。 */
    @Override
    public ResultSet getFunctionColumns(String catalog,
                                        String schemaPattern,
                                        String functionNamePattern,
                                        String columnNamePattern) throws SQLException {
        return metaData.getFunctionColumns(catalog, schemaPattern, functionNamePattern, columnNamePattern);
    }

    /** 由 metaData.getPseudoColumns 完成返回值计算。 */
    public ResultSet getPseudoColumns(String catalog,
                                      String schemaPattern,
                                      String tableNamePattern,
                                      String columnNamePattern) throws SQLException {
        return metaData.getPseudoColumns(catalog, schemaPattern, tableNamePattern, columnNamePattern);
    }

    /** 由 metaData.generatedKeyAlwaysReturned 完成返回值计算。 */
    public boolean generatedKeyAlwaysReturned() throws SQLException {
        return metaData.generatedKeyAlwaysReturned();
    }

    /** 由 metaData.unwrap 完成返回值计算。 */
    @Override
    public <T> T unwrap(Class<T> iface) throws SQLException {
        return metaData.unwrap(iface);
    }

    /** 由 metaData.isWrapperFor 完成返回值计算。 */
    @Override
    public boolean isWrapperFor(Class<?> iface) throws SQLException {
        return metaData.isWrapperFor(iface);
    }
}
