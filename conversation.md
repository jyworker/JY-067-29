# 新增基于数据库的汉字相似列表数据源

> **Workspace:** /home/jiangyong/ws/bytedance/solo0601/JY-067/JY-067-29

---

**User**

在  HanziSimilarListDatas  中新增基于数据库的相似列表数据源实现  DbHanziSimilarListData ，从 MySQL/PostgreSQL 读取预计算相似列表。要求通过 JDBC 连接、支持连接池（HikariCP），并在数据为空时回退到文件数据源。

**Assistant**

让我先探索项目结构，了解现有的 HanziSimilarListDatas 实现方式。

### Relevant Code Snippets
1. /home/jiangyong/ws/bytedance/solo0601/JY-067/JY-067-29/src/main/java/com/github/houbb/nlp/hanzi/similar/core/HanziSimilarListDatas.java:L1-L100
  — HanziSimilarListDatas 类定义，包含相似列表数据源的实现逻辑。
2. /home/jiangyong/ws/bytedance/solo0601/JY-067/JY-067-29/src/main/java/com/github/houbb/nlp/hanzi/similar/api/IHanziSimilarListData.java:L1-L50
  — 相似列表数据源接口定义，用于描述数据源的访问方式。
3. /home/jiangyong/ws/bytedance/solo0601/JY-067/JY-067-29/src/main/java/com/github/houbb/nlp/hanzi/similar/core/HanziSimilarListDatas.java:L100-L200
  — HanziSimilarListDatas 类中与数据源实现相关的部分，包括初始化和数据加载逻辑。
4. /home/jiangyong/ws/bytedance/solo0601/JY-067/JY-067-29/src/main/java/com/github/houbb/nlp/hanzi/similar/bs/HanziSimilarBs.java:L1-L100
  — HanziSimilarBs 类中关于相似列表数据源的使用方式。

让我读取关键文件来了解现有的实现结构。


现在让我查看现有的文件数据源实现和项目依赖配置。



现在我已经了解了项目结构。让我创建一个任务计划来实现这个需求。



现在开始执行第一个任务：添加数据库相关依赖。



依赖添加完成。现在开始创建 `DbHanziSimilarListData` 类。让我先查看一下项目的目录结构。




让我查看一下 support/data 目录下的实现风格，保持代码一致性。




现在让我创建 `DbHanziSimilarListData` 类，放在 support/data 目录下，与其他数据实现保持一致的风格。






类创建完成。现在更新工厂类 `HanziSimilarListDatas`，添加获取数据库数据源的静态方法。






工厂类更新完成。现在验证编译是否通过。








编译出错，`ArgUtil` 没有 `notBlank` 方法。让我查看一下项目中 `ArgUtil` 的实际可用方法。








让我看看项目中其他地方如何处理字符串非空校验。










`ArgUtil` 没有 `notBlank` 方法，我需要修改代码，使用 `notNull` 配合手动检查。












现在重新编译验证。














编译成功！让我再运行一下诊断检查确保没有问题。












## 实现完成

已成功在 `HanziSimilarListDatas` 中新增基于数据库的相似列表数据源实现 `DbHanziSimilarListData`。以下是实现的核心内容：

### 1. 依赖配置（[pom.xml](file:///home/jiangyong/ws/bytedance/solo0601/JY-067/JY-067-29/pom.xml)）
添加了以下可选依赖：
- **HikariCP 5.0.1** - 高性能 JDBC 连接池
- **MySQL Connector 8.0.33** - MySQL JDBC 驱动
- **PostgreSQL 42.6.0** - PostgreSQL JDBC 驱动

所有依赖均标记为 `optional`，保持库的轻量化。

### 2. 核心实现类（[DbHanziSimilarListData.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-067/JY-067-29/src/main/java/com/github/houbb/nlp/hanzi/similar/support/data/DbHanziSimilarListData.java)）

**主要特性：**
- ✅ 实现 `IHanziSimilarListData` 接口
- ✅ 使用 HikariCP 连接池管理数据库连接
- ✅ 支持 MySQL 和 PostgreSQL
- ✅ 内置回退机制：数据库数据为空时自动回退到文件数据源
- ✅ 采用 Builder 模式提供灵活配置
- ✅ 支持自定义表名和列名
- ✅ 自动资源管理（连接、语句、结果集）

**关键设计点：**
- [similarList()](file:///home/jiangyong/ws/bytedance/solo0601/JY-067/JY-067-29/src/main/java/com/github/houbb/nlp/hanzi/similar/support/data/DbHanziSimilarListData.java#L56-L63) 方法实现回退逻辑：先查数据库，为空则调用 `fallbackData`
- 预编译 SQL 防止注入攻击
- 默认表结构：`hanzi_similar_list(hanzi VARCHAR, similar_list VARCHAR)`
- 连接池默认配置：最大连接数 10，最小空闲 2，连接超时 30 秒

### 3. 工厂类扩展（[HanziSimilarListDatas.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-067/JY-067-29/src/main/java/com/github/houbb/nlp/hanzi/similar/core/HanziSimilarListDatas.java)）

新增 `db()` 静态方法，返回 Builder 实例：

```java
// 快速使用 - MySQL 示例
IHanziSimilarListData dbData = HanziSimilarListDatas.db()
    .jdbcUrl("jdbc:mysql://localhost:3306/hanzi_db", "user", "pass")
    .build();

// 快速使用 - PostgreSQL 示例
IHanziSimilarListData dbData = HanziSimilarListDatas.db()
    .jdbcUrl("jdbc:postgresql://localhost:5432/hanzi_db", "user", "pass")
    .build();

// 自定义配置
IHanziSimilarListData dbData = HanziSimilarListDatas.db()
    .jdbcUrl(jdbcUrl, username, password)
    .tableName("custom_similar_table")
    .hanziColumn("word")
    .similarListColumn("similars")
    .fallbackData(customFallback)
    .build();

// 配合引导类使用
HanziSimilarBs.newInstance()
    .hanziSimilarListData(dbData)
    .init()
    .similarList('我', 10);
```

### 4. 数据库表结构建议

```sql
-- MySQL
CREATE TABLE hanzi_similar_list (
    hanzi VARCHAR(4) NOT NULL PRIMARY KEY,
    similar_list VARCHAR(500) NOT NULL COMMENT '相似汉字字符串，如"我找饿俄鹅"'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- PostgreSQL
CREATE TABLE hanzi_similar_list (
    hanzi VARCHAR(4) NOT NULL PRIMARY KEY,
    similar_list VARCHAR(500) NOT NULL
);
```

**Code Reference:**
- [DbHanziSimilarListData.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-067/JY-067-29/src/main/java/com/github/houbb/nlp/hanzi/similar/support/data/DbHanziSimilarListData.java)
- [HanziSimilarListDatas.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-067/JY-067-29/src/main/java/com/github/houbb/nlp/hanzi/similar/core/HanziSimilarListDatas.java)
- [pom.xml](file:///home/jiangyong/ws/bytedance/solo0601/JY-067/JY-067-29/pom.xml#L38-L41)

---

