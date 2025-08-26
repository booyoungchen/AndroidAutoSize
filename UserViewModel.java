package com.example.roomdemo.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.roomdemo.entity.User;
import com.example.roomdemo.repository.UserRepository;

import java.util.List;

/**
 * User ViewModel - 处理UI相关的数据逻辑
 * ViewModel的作用是在Activity/Fragment和Repository之间提供数据
 */
public class UserViewModel extends AndroidViewModel {
    
    private UserRepository repository;
    
    // LiveData用于观察数据变化
    private LiveData<List<User>> allUsers;
    private LiveData<Integer> userCount;
    
    // MutableLiveData用于搜索结果
    private MutableLiveData<List<User>> searchResults;
    private MutableLiveData<User> selectedUser;
    
    // 操作状态
    private MutableLiveData<String> operationStatus;
    private MutableLiveData<Boolean> isLoading;
    
    /**
     * 构造函数
     * @param application 应用程序实例
     */
    public UserViewModel(@NonNull Application application) {
        super(application);
        repository = new UserRepository(application);
        allUsers = repository.getAllUsers();
        userCount = repository.getUserCount();
        
        // 初始化MutableLiveData
        searchResults = new MutableLiveData<>();
        selectedUser = new MutableLiveData<>();
        operationStatus = new MutableLiveData<>();
        isLoading = new MutableLiveData<>(false);
    }
    
    // ==================== 获取LiveData方法 ====================
    
    /**
     * 获取所有用户
     * @return 用户列表的LiveData
     */
    public LiveData<List<User>> getAllUsers() {
        return allUsers;
    }
    
    /**
     * 获取用户总数
     * @return 用户总数的LiveData
     */
    public LiveData<Integer> getUserCount() {
        return userCount;
    }
    
    /**
     * 获取搜索结果
     * @return 搜索结果的LiveData
     */
    public LiveData<List<User>> getSearchResults() {
        return searchResults;
    }
    
    /**
     * 获取选中的用户
     * @return 选中用户的LiveData
     */
    public LiveData<User> getSelectedUser() {
        return selectedUser;
    }
    
    /**
     * 获取操作状态
     * @return 操作状态的LiveData
     */
    public LiveData<String> getOperationStatus() {
        return operationStatus;
    }
    
    /**
     * 获取加载状态
     * @return 加载状态的LiveData
     */
    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }
    
    // ==================== 查询操作 ====================
    
    /**
     * 根据ID获取用户
     * @param userId 用户ID
     * @return 用户对象的LiveData
     */
    public LiveData<User> getUserById(int userId) {
        return repository.getUserById(userId);
    }
    
    /**
     * 根据姓名搜索用户
     * @param name 用户姓名
     */
    public void searchUsersByName(String name) {
        isLoading.setValue(true);
        LiveData<List<User>> results = repository.getUsersByName(name);
        // 观察结果并更新searchResults
        results.observeForever(users -> {
            searchResults.setValue(users);
            isLoading.setValue(false);
        });
    }
    
    /**
     * 根据邮箱获取用户
     * @param email 邮箱地址
     */
    public void getUserByEmail(String email) {
        isLoading.setValue(true);
        LiveData<User> result = repository.getUserByEmail(email);
        result.observeForever(user -> {
            selectedUser.setValue(user);
            isLoading.setValue(false);
        });
    }
    
    /**
     * 根据年龄范围搜索用户
     * @param minAge 最小年龄
     * @param maxAge 最大年龄
     */
    public void searchUsersByAgeRange(int minAge, int maxAge) {
        isLoading.setValue(true);
        LiveData<List<User>> results = repository.getUsersByAgeRange(minAge, maxAge);
        results.observeForever(users -> {
            searchResults.setValue(users);
            isLoading.setValue(false);
        });
    }
    
    // ==================== 插入操作 ====================
    
    /**
     * 插入用户
     * @param user 用户对象
     */
    public void insert(User user) {
        if (user == null) {
            operationStatus.setValue("用户信息不能为空");
            return;
        }
        
        if (user.getName() == null || user.getName().trim().isEmpty()) {
            operationStatus.setValue("用户姓名不能为空");
            return;
        }
        
        if (user.getEmail() == null || user.getEmail().trim().isEmpty()) {
            operationStatus.setValue("用户邮箱不能为空");
            return;
        }
        
        isLoading.setValue(true);
        repository.insert(user, insertedId -> {
            isLoading.setValue(false);
            if (insertedId > 0) {
                operationStatus.setValue("用户添加成功");
            } else {
                operationStatus.setValue("用户添加失败");
            }
        });
    }
    
    /**
     * 批量插入用户
     * @param users 用户列表
     */
    public void insertUsers(List<User> users) {
        if (users == null || users.isEmpty()) {
            operationStatus.setValue("用户列表不能为空");
            return;
        }
        
        isLoading.setValue(true);
        repository.insertUsers(users);
        isLoading.setValue(false);
        operationStatus.setValue("批量添加用户成功");
    }
    
    // ==================== 更新操作 ====================
    
    /**
     * 更新用户
     * @param user 用户对象
     */
    public void update(User user) {
        if (user == null) {
            operationStatus.setValue("用户信息不能为空");
            return;
        }
        
        if (user.getId() <= 0) {
            operationStatus.setValue("无效的用户ID");
            return;
        }
        
        isLoading.setValue(true);
        repository.update(user, rowsAffected -> {
            isLoading.setValue(false);
            if (rowsAffected > 0) {
                operationStatus.setValue("用户更新成功");
            } else {
                operationStatus.setValue("用户更新失败");
            }
        });
    }
    
    // ==================== 删除操作 ====================
    
    /**
     * 删除用户
     * @param user 用户对象
     */
    public void delete(User user) {
        if (user == null) {
            operationStatus.setValue("用户信息不能为空");
            return;
        }
        
        isLoading.setValue(true);
        repository.delete(user, rowsAffected -> {
            isLoading.setValue(false);
            if (rowsAffected > 0) {
                operationStatus.setValue("用户删除成功");
            } else {
                operationStatus.setValue("用户删除失败");
            }
        });
    }
    
    /**
     * 根据ID删除用户
     * @param userId 用户ID
     */
    public void deleteById(int userId) {
        if (userId <= 0) {
            operationStatus.setValue("无效的用户ID");
            return;
        }
        
        isLoading.setValue(true);
        repository.deleteById(userId);
        isLoading.setValue(false);
        operationStatus.setValue("用户删除成功");
    }
    
    /**
     * 删除所有用户
     */
    public void deleteAllUsers() {
        isLoading.setValue(true);
        repository.deleteAllUsers();
        isLoading.setValue(false);
        operationStatus.setValue("所有用户已删除");
    }
    
    // ==================== 辅助方法 ====================
    
    /**
     * 清除操作状态
     */
    public void clearOperationStatus() {
        operationStatus.setValue("");
    }
    
    /**
     * 清除搜索结果
     */
    public void clearSearchResults() {
        searchResults.setValue(null);
    }
    
    /**
     * 清除选中的用户
     */
    public void clearSelectedUser() {
        selectedUser.setValue(null);
    }
    
    /**
     * 设置选中的用户
     * @param user 用户对象
     */
    public void setSelectedUser(User user) {
        selectedUser.setValue(user);
    }
}