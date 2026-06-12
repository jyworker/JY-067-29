package com.github.houbb.nlp.hanzi.similar.support.data;

import com.github.houbb.heaven.util.common.ArgUtil;
import com.github.houbb.heaven.util.lang.StringUtil;
import com.github.houbb.heaven.util.util.CollectionUtil;
import com.github.houbb.nlp.hanzi.similar.api.IHanziSimilarListData;
import com.github.houbb.nlp.hanzi.similar.core.HanziSimilarListData;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

/**
 * 数据库汉字相似列表数据
 *
 * @since 1.4.0
 */
public class DbHanziSimilarListData implements IHanziSimilarListData {

    private static final String DEFAULT_TABLE_NAME = "hanzi_similar_list";
    private static final String DEFAULT_HANZI_COLUMN = "hanzi";
    private static final String DEFAULT_SIMILAR_LIST_COLUMN = "similar_list";

    private final HikariDataSource dataSource;
    private final String tableName;
    private final String hanziColumn;
    private final String similarListColumn;
    private final IHanziSimilarListData fallbackData;
    private final String querySql;

    private DbHanziSimilarListData(Builder builder) {
        ArgUtil.notNull(builder.dataSource, "dataSource");
        ArgUtil.notNull(builder.tableName, "tableName");
        ArgUtil.notNull(builder.hanziColumn, "hanziColumn");
        ArgUtil.notNull(builder.similarListColumn, "similarListColumn");
        if (StringUtil.isEmpty(builder.tableName)) {
            throw new IllegalArgumentException("tableName must not be empty");
        }
        if (StringUtil.isEmpty(builder.hanziColumn)) {
            throw new IllegalArgumentException("hanziColumn must not be empty");
        }
        if (StringUtil.isEmpty(builder.similarListColumn)) {
            throw new IllegalArgumentException("similarListColumn must not be empty");
        }

        this.dataSource = builder.dataSource;
        this.tableName = builder.tableName;
        this.hanziColumn = builder.hanziColumn;
        this.similarListColumn = builder.similarListColumn;
        this.fallbackData = builder.fallbackData != null ? builder.fallbackData : new HanziSimilarListData();
        this.querySql = String.format("SELECT %s FROM %s WHERE %s = ?",
                similarListColumn, tableName, hanziColumn);
    }

    public static Builder newBuilder() {
        return new Builder();
    }

    @Override
    public List<String> similarList(String word) {
        List<String> result = queryFromDb(word);
        if (CollectionUtil.isEmpty(result)) {
            return fallbackData.similarList(word);
        }
        return result;
    }

    private List<String> queryFromDb(String word) {
        Connection connection = null;
        PreparedStatement statement = null;
        ResultSet resultSet = null;

        try {
            connection = dataSource.getConnection();
            statement = connection.prepareStatement(querySql);
            statement.setString(1, word);
            resultSet = statement.executeQuery();

            if (resultSet.next()) {
                String similarListStr = resultSet.getString(similarListColumn);
                if (StringUtil.isNotEmpty(similarListStr)) {
                    return parseSimilarList(similarListStr);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to query similar list from database for word: " + word, e);
        } finally {
            closeResources(resultSet, statement, connection);
        }

        return null;
    }

    private List<String> parseSimilarList(String similarListStr) {
        String[] chars = similarListStr.split("");
        List<String> result = new ArrayList<>(chars.length);
        for (String c : chars) {
            if (StringUtil.isNotEmpty(c)) {
                result.add(c);
            }
        }
        return result;
    }

    private void closeResources(ResultSet resultSet, PreparedStatement statement, Connection connection) {
        if (resultSet != null) {
            try {
                resultSet.close();
            } catch (SQLException ignored) {
            }
        }
        if (statement != null) {
            try {
                statement.close();
            } catch (SQLException ignored) {
            }
        }
        if (connection != null) {
            try {
                connection.close();
            } catch (SQLException ignored) {
            }
        }
    }

    public void close() {
        if (dataSource != null && !dataSource.isClosed()) {
            dataSource.close();
        }
    }

    public static class Builder {
        private HikariDataSource dataSource;
        private String tableName = DEFAULT_TABLE_NAME;
        private String hanziColumn = DEFAULT_HANZI_COLUMN;
        private String similarListColumn = DEFAULT_SIMILAR_LIST_COLUMN;
        private IHanziSimilarListData fallbackData;

        private Builder() {
        }

        public Builder dataSource(HikariDataSource dataSource) {
            this.dataSource = dataSource;
            return this;
        }

        public Builder jdbcUrl(String jdbcUrl) {
            return jdbcUrl(jdbcUrl, null, null);
        }

        public Builder jdbcUrl(String jdbcUrl, String username, String password) {
            ArgUtil.notNull(jdbcUrl, "jdbcUrl");
            if (StringUtil.isEmpty(jdbcUrl)) {
                throw new IllegalArgumentException("jdbcUrl must not be empty");
            }

            HikariConfig config = new HikariConfig();
            config.setJdbcUrl(jdbcUrl);
            if (username != null) {
                config.setUsername(username);
            }
            if (password != null) {
                config.setPassword(password);
            }
            config.setPoolName("HanziSimilarPool");
            config.setMaximumPoolSize(10);
            config.setMinimumIdle(2);
            config.setConnectionTimeout(30000);
            config.setIdleTimeout(600000);
            config.setMaxLifetime(1800000);

            this.dataSource = new HikariDataSource(config);
            return this;
        }

        public Builder jdbcProperties(Properties properties) {
            ArgUtil.notNull(properties, "properties");
            this.dataSource = new HikariDataSource(new HikariConfig(properties));
            return this;
        }

        public Builder tableName(String tableName) {
            this.tableName = tableName;
            return this;
        }

        public Builder hanziColumn(String hanziColumn) {
            this.hanziColumn = hanziColumn;
            return this;
        }

        public Builder similarListColumn(String similarListColumn) {
            this.similarListColumn = similarListColumn;
            return this;
        }

        public Builder fallbackData(IHanziSimilarListData fallbackData) {
            this.fallbackData = fallbackData;
            return this;
        }

        public DbHanziSimilarListData build() {
            return new DbHanziSimilarListData(this);
        }
    }

}
