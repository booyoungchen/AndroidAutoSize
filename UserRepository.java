package com.example.roomdemo.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.example.roomdemo.dao.UserDao;
import com.example.roomdemo.database.AppDatabase;
import com.example.roomdemo.entity.User;

import java.util.List;

/**
 * User数据仓库类 - 数据访问层
 * Repository模式用于抽象数据访问逻辑，为ViewModel提供干净的API
 */
public class UserRepository {
    
    private UserDao userDao;
    private LiveData<List<User>> allUsers;
    
    /**
     * 构造函数
     * @param application 应用程序实例
     */
    public UserRepository(Application application) {
        AppDatabase database = AppDatabase.getDatabase(application);
        userDao = database.userDao();
        allUsers = userDao.getAllUsers();
    }
    
    // ==================== 查询操作 ====================
    
    /**
     * 获取所有用户
     * @return 用户列表的LiveData
     */
    public LiveData<List<User>> getAllUsers() {
        return allUsers;
    }
    
    /**
     * 根据ID获取用户
     * @param userId 用户ID
     * @return 用户对象的LiveData
     */
    public LiveData<User> getUserById(int userId) {
        return userDao.getUserById(userId);
    }
    
    /**
     * 根据姓名搜索用户
     * @param name 用户姓名
     * @return 用户列表的LiveData
     */
    public LiveData<List<User>> getUsersByName(String name) {
        return userDao.getUsersByName(name);
    }
    
    /**
     * 根据邮箱获取用户
     * @param email 邮箱地址
     * @return 用户对象的LiveData
     */
    public LiveData<User> getUserByEmail(String email) {
        return userDao.getUserByEmail(email);
    }
    
    /**
     * 根据年龄范围获取用户
     * @param minAge 最小年龄
     * @param maxAge 最大年龄
     * @return 用户列表的LiveData
     */
    public LiveData<List<User>> getUsersByAgeRange(int minAge, int maxAge) {
        return userDao.getUsersByAgeRange(minAge, maxAge);
    }
    
    /**
     * 获取用户总数
     * @return 用户总数的LiveData
     */
    public LiveData<Integer> getUserCount() {
        return userDao.getUserCount();
    }
    
    // ==================== 插入操作 ====================
    
    /**
     * 插入用户 - 异步操作
     * @param user 用户对象
     */
    public void insert(User user) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            userDao.insertUser(user);
        });
    }
    
    /**
     * 插入用户 - 带回调的异步操作
     * @param user 用户对象
     * @param callback 插入完成后的回调
     */
    public void insert(User user, InsertCallback callback) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            long id = userDao.insertUser(user);
            if (callback != null) {
                callback.onInsertComplete(id);
            }
        });
    }
    
    /**
     * 批量插入用户
     * @param users 用户列表
     */
    public void insertUsers(List<User> users) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            userDao.insertUsers(users);
        });
    }
    
    // ==================== 更新操作 ====================
    
    /**
     * 更新用户
     * @param user 用户对象
     */
    public void update(User user) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            userDao.updateUser(user);
        });
    }
    
    /**
     * 更新用户 - 带回调
     * @param user 用户对象
     * @param callback 更新完成后的回调
     */
    public void update(User user, UpdateCallback callback) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            int rowsAffected = userDao.updateUser(user);
            if (callback != null) {
                callback.onUpdateComplete(rowsAffected);
            }
        });
    }
    
    // ==================== 删除操作 ====================
    
    /**
     * 删除用户
     * @param user 用户对象
     */
    public void delete(User user) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            userDao.deleteUser(user);
        });
    }
    
    /**
     * 根据ID删除用户
     * @param userId 用户ID
     */
    public void deleteById(int userId) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            userDao.deleteUserById(userId);
        });
    }
    
    /**
     * 删除用户 - 带回调
     * @param user 用户对象
     * @param callback 删除完成后的回调
     */
    public void delete(User user, DeleteCallback callback) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            int rowsAffected = userDao.deleteUser(user);
            if (callback != null) {
                callback.onDeleteComplete(rowsAffected);
            }
        });
    }
    
    /**
     * 删除所有用户
     */
    public void deleteAllUsers() {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            userDao.deleteAllUsers();
        });
    }
    
    // ==================== 回调接口 ====================
    
    /**
     * 插入操作回调接口
     */
    public interface InsertCallback {
        void onInsertComplete(long insertedId);
    }
    
    /**
     * 更新操作回调接口
     */
    public interface UpdateCallback {
        void onUpdateComplete(int rowsAffected);
    }
    
    /**
     * 删除操作回调接口
     */
    public interface DeleteCallback {
        void onDeleteComplete(int rowsAffected);
    }
}