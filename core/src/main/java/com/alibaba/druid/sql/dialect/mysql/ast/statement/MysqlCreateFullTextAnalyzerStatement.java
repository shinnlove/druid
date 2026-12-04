package com.alibaba.druid.sql.dialect.mysql.ast.statement;

import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.dialect.mysql.visitor.MySqlASTVisitor;

import java.util.ArrayList;
import java.util.List;

/**
 * mysql 方言的 CREATE FULL TEXT ANALYZER 语句节点，保存名称节点、tokenizer、charfilters 等。
 *
 * @author lijun.cailj 2018/8/13
 */
public class MysqlCreateFullTextAnalyzerStatement extends MySqlStatementImpl {
    private SQLName name;

    private String tokenizer;
    private List<String> charfilters = new ArrayList<String>();
    private List<String> tokenizers = new ArrayList<String>();

    /** 将当前 MysqlCreateFullTextAnalyzerStatement 交给 MySqlASTVisitor。访问器要求继续时，依次访问名称节点，最后回调 endVisit。 */
    public void accept0(MySqlASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, name);
        }
        visitor.endVisit(this);
    }

    /** 取得名称节点对应的 SQLName 子结构。 */
    public SQLName getName() {
        return name;
    }

    /** 设置名称节点，并把传入子节点的父引用指向当前 MysqlCreateFullTextAnalyzerStatement，使其能回溯所属语法结构。 */
    public void setName(SQLName name) {
        if (name != null) {
            name.setParent(this);
        }
        this.name = name;
    }

    public String getTokenizer() {
        return tokenizer;
    }

    /** 将 tokenizer 文本保存在当前语法节点上，供访问该节点时读取。 */
    public void setTokenizer(String tokenizer) {
        this.tokenizer = tokenizer;
    }

    /** 返回对象持有的 charfilters 集合，调用方取得的是同一个容器引用。 */
    public List<String> getCharfilters() {
        return charfilters;
    }

    /** 返回对象持有的 tokenizers 集合，调用方取得的是同一个容器引用。 */
    public List<String> getTokenizers() {
        return tokenizers;
    }

}
