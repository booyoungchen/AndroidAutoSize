package com.example.roomdemo.database;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;

import com.example.roomdemo.dao.UserDao;
import com.example.roomdemo.entity.User;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Room数据库配置类
 */
@Database(
    entities = {User.class}, // 数据库包含的实体类
    version = 1, // 数据库版本号
    exportSchema = false // 是否导出数据库架构
)
public abstract class AppDatabase extends RoomDatabase {
    
    // 数据库实例
    private static volatile AppDatabase INSTANCE;
    
    // 线程池，用于执行数据库操作
    private static final int NUMBER_OF_THREADS = 4;
    public static final ExecutorService databaseWriteExecutor = 
            Executors.newFixedThreadPool(NUMBER_OF_THREADS);
    
    /**
     * 获取UserDao实例
     * @return UserDao
     */
    public abstract UserDao userDao();
    
    /**
     * 获取数据库实例 - 单例模式
     * @param context 上下文
     * @return AppDatabase实例
     */
    public static AppDatabase getDatabase(final Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                            context.getApplicationContext(),
                            AppDatabase.class,
                            "user_database" // 数据库名称
                    )
                    // 添加数据库创建回调
                    .addCallback(roomDatabaseCallback)
                    // 添加数据库迁移策略（如果需要）
                    // .addMigrations(MIGRATION_1_2)
                    // 允许在主线程查询（仅用于测试，生产环境不建议）
                    // .allowMainThreadQueries()
                    // 数据库降级时的策略（删除并重建）
                    .fallbackToDestructiveMigration()
                    .build();
                }
            }
        }
        return INSTANCE;
    }
    
    /**
     * 数据库创建回调 - 可以在这里预填充数据
     */
    private static RoomDatabase.Callback roomDatabaseCallback = new RoomDatabase.Callback() {
        @Override
        public void onCreate(SupportSQLiteDatabase db) {
            super.onCreate(db);
            // 如果需要在数据库创建时预填充数据，可以在这里执行
            databaseWriteExecutor.execute(() -> {
                // 预填充数据示例
                UserDao dao = INSTANCE.userDao();
                
                // 清空数据库
                dao.deleteAllUsers();
                
                // 插入示例数据
                User user1 = new User("张三", "zhangsan@example.com", 25);
                User user2 = new User("李四", "lisi@example.com", 30);
                User user3 = new User("王五", "wangwu@example.com", 28);
                
                dao.insertUser(user1);
                dao.insertUser(user2);
                dao.insertUser(user3);
            });
        }
        
        @Override
        public void onOpen(SupportSQLiteDatabase db) {
            super.onOpen(db);
            // 数据库每次打开时执行的操作
        }
    };
    
    /**
     * 数据库迁移示例 - 从版本1到版本2
     * 如果需要修改数据库结构，可以使用迁移
     */
    static final Migration MIGRATION_1_2 = new Migration(1, 2) {
        @Override
        public void migrate(SupportSQLiteDatabase database) {
            // 执行迁移SQL语句
            // 例如：添加新列
            database.execSQL("ALTER TABLE user ADD COLUMN phone TEXT");
        }
    };
    
    /**
     * 关闭数据库连接
     */
    public static void closeDatabase() {
        if (INSTANCE != null && INSTANCE.isOpen()) {
            INSTANCE.close();
            INSTANCE = null;
        }
    }
    
    /**
     * 清空数据库数据
     */
    public void clearAllTables() {
        super.clearAllTables();
    }
}