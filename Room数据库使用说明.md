# Android Room数据库使用完整指南

## 概述
Room是Android Jetpack架构组件的一部分，它在SQLite上提供了一个抽象层，让您可以流畅地访问数据库，同时充分利用SQLite的强大功能。

## 项目结构

```
com.example.roomdemo/
├── entity/
│   └── User.java                 # 数据实体类
├── dao/
│   └── UserDao.java             # 数据访问对象
├── database/
│   └── AppDatabase.java         # 数据库配置类
├── repository/
│   └── UserRepository.java     # 数据仓库类
├── viewmodel/
│   └── UserViewModel.java      # 视图模型类
├── adapter/
│   └── UserAdapter.java        # RecyclerView适配器
└── MainActivity.java           # 主Activity
```

## 核心组件说明

### 1. Entity（实体类）
- 使用`@Entity`注解标记数据库表
- 使用`@PrimaryKey`标记主键
- 使用`@ColumnInfo`自定义列名

```java
@Entity(tableName = "user")
public class User {
    @PrimaryKey(autoGenerate = true)
    private int id;
    
    @ColumnInfo(name = "name")
    private String name;
    
    // getter和setter方法...
}
```

### 2. DAO（数据访问对象）
- 使用`@Dao`注解标记接口
- 使用`@Insert`、`@Update`、`@Delete`进行数据操作
- 使用`@Query`执行自定义SQL查询

```java
@Dao
public interface UserDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insertUser(User user);
    
    @Query("SELECT * FROM user ORDER BY created_at DESC")
    LiveData<List<User>> getAllUsers();
}
```

### 3. Database（数据库配置）
- 使用`@Database`注解配置数据库
- 继承`RoomDatabase`类
- 使用单例模式确保数据库实例唯一

```java
@Database(entities = {User.class}, version = 1, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {
    public abstract UserDao userDao();
    
    // 单例模式实现...
}
```

### 4. Repository（数据仓库）
- 封装数据访问逻辑
- 为ViewModel提供干净的API
- 处理数据源切换和缓存

### 5. ViewModel（视图模型）
- 管理UI相关数据
- 处理业务逻辑
- 在配置更改时保持数据

## 主要功能

### 1. 基本CRUD操作
- **Create**: 插入新用户
- **Read**: 查询用户列表
- **Update**: 更新用户信息
- **Delete**: 删除用户

### 2. 高级查询功能
- 根据姓名搜索用户
- 根据邮箱查找用户
- 按年龄范围筛选用户
- 获取用户总数统计

### 3. LiveData观察者模式
- 自动更新UI界面
- 生命周期感知
- 避免内存泄漏

### 4. 异步操作
- 使用ExecutorService执行数据库操作
- 避免阻塞主线程
- 提供操作回调机制

## 依赖配置

在`app/build.gradle`中添加以下依赖：

```gradle
dependencies {
    def room_version = "2.6.1"
    
    // Room核心库
    implementation "androidx.room:room-runtime:$room_version"
    annotationProcessor "androidx.room:room-compiler:$room_version"
    
    // ViewModel和LiveData
    def lifecycle_version = "2.7.0"
    implementation "androidx.lifecycle:lifecycle-viewmodel:$lifecycle_version"
    implementation "androidx.lifecycle:lifecycle-livedata:$lifecycle_version"
    
    // RecyclerView
    implementation 'androidx.recyclerview:recyclerview:1.3.2'
}
```

## 使用步骤

### 1. 创建实体类
定义数据库表结构，添加必要的注解。

### 2. 创建DAO接口
定义数据库操作方法，包括增删改查。

### 3. 创建数据库类
配置Room数据库，包含所有实体和DAO。

### 4. 创建Repository
封装数据访问逻辑，提供统一的数据接口。

### 5. 创建ViewModel
管理UI数据，处理业务逻辑。

### 6. 在Activity中使用
观察LiveData，响应数据变化。

## 最佳实践

### 1. 数据库设计
- 合理设计表结构
- 添加适当的索引
- 考虑数据关系和约束

### 2. 性能优化
- 使用LiveData避免不必要的查询
- 批量操作提高效率
- 合理使用事务

### 3. 错误处理
- 添加数据验证
- 处理数据库异常
- 提供用户友好的错误信息

### 4. 测试
- 编写单元测试
- 使用Room测试工具
- 模拟数据进行测试

## 数据库迁移

当需要修改数据库结构时，使用Migration：

```java
static final Migration MIGRATION_1_2 = new Migration(1, 2) {
    @Override
    public void migrate(SupportSQLiteDatabase database) {
        database.execSQL("ALTER TABLE user ADD COLUMN phone TEXT");
    }
};
```

## 常见问题

### 1. 主线程操作数据库
**问题**: Cannot access database on the main thread
**解决**: 使用异步操作或添加`.allowMainThreadQueries()`

### 2. 数据库版本冲突
**问题**: Room cannot verify the data integrity
**解决**: 添加数据库迁移或使用`.fallbackToDestructiveMigration()`

### 3. LiveData不更新
**问题**: UI界面不响应数据变化
**解决**: 确保使用LiveData返回类型，正确观察数据

## 扩展功能

### 1. 关系查询
使用`@Relation`注解处理表关系：

```java
public class UserWithPosts {
    @Embedded
    public User user;
    
    @Relation(parentColumn = "id", entityColumn = "userId")
    public List<Post> posts;
}
```

### 2. 类型转换器
使用`@TypeConverter`处理复杂数据类型：

```java
public class Converters {
    @TypeConverter
    public static Date fromTimestamp(Long value) {
        return value == null ? null : new Date(value);
    }
    
    @TypeConverter
    public static Long dateToTimestamp(Date date) {
        return date == null ? null : date.getTime();
    }
}
```

### 3. 全文搜索
使用FTS（Full-Text Search）进行文本搜索：

```java
@Entity
@Fts4
public class Document {
    @PrimaryKey
    @ColumnInfo(name = "rowid")
    public int id;
    
    public String content;
}
```

## 总结

Room数据库提供了强大而灵活的数据持久化解决方案，通过合理的架构设计和最佳实践，可以构建高效、可维护的Android应用程序。本示例展示了Room的完整使用流程，包括基本的CRUD操作、LiveData观察者模式、异步处理等核心功能。