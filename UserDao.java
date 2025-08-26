package com.example.roomdemo.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.example.roomdemo.entity.User;

import java.util.List;

/**
 * User数据访问对象 - 定义数据库操作方法
 */
@Dao
public interface UserDao {
    
    /**
     * 插入用户
     * @param user 用户对象
     * @return 插入的行ID
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insertUser(User user);
    
    /**
     * 批量插入用户
     * @param users 用户列表
     * @return 插入的行ID数组
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long[] insertUsers(List<User> users);
    
    /**
     * 更新用户信息
     * @param user 用户对象
     * @return 更新的行数
     */
    @Update
    int updateUser(User user);
    
    /**
     * 删除用户
     * @param user 用户对象
     * @return 删除的行数
     */
    @Delete
    int deleteUser(User user);
    
    /**
     * 根据ID删除用户
     * @param userId 用户ID
     * @return 删除的行数
     */
    @Query("DELETE FROM user WHERE id = :userId")
    int deleteUserById(int userId);
    
    /**
     * 删除所有用户
     * @return 删除的行数
     */
    @Query("DELETE FROM user")
    int deleteAllUsers();
    
    /**
     * 获取所有用户 - 返回LiveData用于观察数据变化
     * @return 用户列表的LiveData
     */
    @Query("SELECT * FROM user ORDER BY created_at DESC")
    LiveData<List<User>> getAllUsers();
    
    /**
     * 获取所有用户 - 返回普通List
     * @return 用户列表
     */
    @Query("SELECT * FROM user ORDER BY created_at DESC")
    List<User> getAllUsersSync();
    
    /**
     * 根据ID获取用户
     * @param userId 用户ID
     * @return 用户对象的LiveData
     */
    @Query("SELECT * FROM user WHERE id = :userId")
    LiveData<User> getUserById(int userId);
    
    /**
     * 根据ID获取用户 - 同步方法
     * @param userId 用户ID
     * @return 用户对象
     */
    @Query("SELECT * FROM user WHERE id = :userId")
    User getUserByIdSync(int userId);
    
    /**
     * 根据姓名搜索用户
     * @param name 用户姓名
     * @return 用户列表的LiveData
     */
    @Query("SELECT * FROM user WHERE name LIKE '%' || :name || '%'")
    LiveData<List<User>> getUsersByName(String name);
    
    /**
     * 根据邮箱获取用户
     * @param email 邮箱地址
     * @return 用户对象的LiveData
     */
    @Query("SELECT * FROM user WHERE email = :email")
    LiveData<User> getUserByEmail(String email);
    
    /**
     * 根据年龄范围获取用户
     * @param minAge 最小年龄
     * @param maxAge 最大年龄
     * @return 用户列表的LiveData
     */
    @Query("SELECT * FROM user WHERE age BETWEEN :minAge AND :maxAge ORDER BY age ASC")
    LiveData<List<User>> getUsersByAgeRange(int minAge, int maxAge);
    
    /**
     * 获取用户总数
     * @return 用户总数的LiveData
     */
    @Query("SELECT COUNT(*) FROM user")
    LiveData<Integer> getUserCount();
    
    /**
     * 获取用户总数 - 同步方法
     * @return 用户总数
     */
    @Query("SELECT COUNT(*) FROM user")
    int getUserCountSync();
}