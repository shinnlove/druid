package com.alibaba.druid.support.calcite;

import org.apache.calcite.sql.SqlNode;
import org.apache.calcite.sql.SqlNodeList;
import org.apache.calcite.sql.SqlSelect;
import org.apache.calcite.sql.parser.SqlParserPos;

/**
 * 扩展calcite，支持select 中的hints
 *
 * @author lijun.cailj 2017/11/29
 */
public class TDDLSqlSelect extends SqlSelect {
    private SqlNodeList hints;
    private SqlNodeList headHints;

    /** 初始化 TDDLSqlSelect，保存提示列表、headHints。 */
    public TDDLSqlSelect(SqlParserPos pos, SqlNodeList keywordList, SqlNodeList selectList, SqlNode from, SqlNode where,
                         SqlNodeList groupBy, SqlNode having, SqlNodeList windowDecls, SqlNodeList orderBy,
                         SqlNode offset, SqlNode fetch, SqlNodeList hints, SqlNodeList headHints) {
        super(pos, keywordList, selectList, from, where, groupBy, having, windowDecls, orderBy, offset, fetch, null);
        this.hints = hints;
        this.headHints = headHints;
    }

    /** 读取提示列表，结果来自当前对象的 hints 字段。 */
    public SqlNodeList getHints() {
        return hints;
    }

    /** 更新提示列表，后续读取使用当前字段 hints。 */
    public void setHints(SqlNodeList hints) {
        this.hints = hints;
    }

    /** 向调用方提供当前对象持有的 SqlNodeList，底层引用保存在 headHints。 */
    public SqlNodeList getHeadHints() {
        return headHints;
    }

    /** 用传入的 SqlNodeList 替换当前 HeadHints 属性引用。 */
    public void setHeadHints(SqlNodeList headHints) {
        this.headHints = headHints;
    }
}
