package com.example.roomdemo;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.roomdemo.adapter.UserAdapter;
import com.example.roomdemo.entity.User;
import com.example.roomdemo.viewmodel.UserViewModel;

import java.util.ArrayList;
import java.util.List;

/**
 * MainActivity - Room数据库使用示例
 */
public class MainActivity extends AppCompatActivity {
    
    // UI组件
    private EditText etName, etEmail, etAge, etSearch;
    private Button btnAdd, btnUpdate, btnDelete, btnDeleteAll, btnSearch, btnClear;
    private RecyclerView recyclerView;
    private TextView tvUserCount, tvStatus;
    private ProgressBar progressBar;
    
    // ViewModel和Adapter
    private UserViewModel userViewModel;
    private UserAdapter userAdapter;
    
    // 当前选中的用户
    private User selectedUser;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        
        // 初始化UI组件
        initViews();
        
        // 初始化ViewModel
        userViewModel = new ViewModelProvider(this).get(UserViewModel.class);
        
        // 设置RecyclerView
        setupRecyclerView();
        
        // 观察数据变化
        observeData();
        
        // 设置点击事件
        setupClickListeners();
    }
    
    /**
     * 初始化UI组件
     */
    private void initViews() {
        etName = findViewById(R.id.et_name);
        etEmail = findViewById(R.id.et_email);
        etAge = findViewById(R.id.et_age);
        etSearch = findViewById(R.id.et_search);
        
        btnAdd = findViewById(R.id.btn_add);
        btnUpdate = findViewById(R.id.btn_update);
        btnDelete = findViewById(R.id.btn_delete);
        btnDeleteAll = findViewById(R.id.btn_delete_all);
        btnSearch = findViewById(R.id.btn_search);
        btnClear = findViewById(R.id.btn_clear);
        
        recyclerView = findViewById(R.id.recycler_view);
        tvUserCount = findViewById(R.id.tv_user_count);
        tvStatus = findViewById(R.id.tv_status);
        progressBar = findViewById(R.id.progress_bar);
        
        // 初始状态下禁用更新和删除按钮
        btnUpdate.setEnabled(false);
        btnDelete.setEnabled(false);
    }
    
    /**
     * 设置RecyclerView
     */
    private void setupRecyclerView() {
        userAdapter = new UserAdapter(new ArrayList<>());
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(userAdapter);
        
        // 设置用户点击事件
        userAdapter.setOnUserClickListener(user -> {
            selectedUser = user;
            // 填充表单数据
            etName.setText(user.getName());
            etEmail.setText(user.getEmail());
            etAge.setText(String.valueOf(user.getAge()));
            
            // 启用更新和删除按钮
            btnUpdate.setEnabled(true);
            btnDelete.setEnabled(true);
            
            // 更新ViewModel中的选中用户
            userViewModel.setSelectedUser(user);
            
            Toast.makeText(this, "已选中用户: " + user.getName(), Toast.LENGTH_SHORT).show();
        });
    }
    
    /**
     * 观察数据变化
     */
    private void observeData() {
        // 观察所有用户
        userViewModel.getAllUsers().observe(this, users -> {
            if (users != null) {
                userAdapter.updateUsers(users);
            }
        });
        
        // 观察用户总数
        userViewModel.getUserCount().observe(this, count -> {
            if (count != null) {
                tvUserCount.setText("用户总数: " + count);
            }
        });
        
        // 观察搜索结果
        userViewModel.getSearchResults().observe(this, searchResults -> {
            if (searchResults != null) {
                userAdapter.updateUsers(searchResults);
            }
        });
        
        // 观察操作状态
        userViewModel.getOperationStatus().observe(this, status -> {
            if (!TextUtils.isEmpty(status)) {
                tvStatus.setText("状态: " + status);
                Toast.makeText(this, status, Toast.LENGTH_SHORT).show();
            }
        });
        
        // 观察加载状态
        userViewModel.getIsLoading().observe(this, isLoading -> {
            if (isLoading != null) {
                progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
            }
        });
        
        // 观察选中的用户
        userViewModel.getSelectedUser().observe(this, user -> {
            selectedUser = user;
        });
    }
    
    /**
     * 设置点击事件
     */
    private void setupClickListeners() {
        // 添加用户
        btnAdd.setOnClickListener(v -> addUser());
        
        // 更新用户
        btnUpdate.setOnClickListener(v -> updateUser());
        
        // 删除用户
        btnDelete.setOnClickListener(v -> deleteUser());
        
        // 删除所有用户
        btnDeleteAll.setOnClickListener(v -> deleteAllUsers());
        
        // 搜索用户
        btnSearch.setOnClickListener(v -> searchUsers());
        
        // 清除搜索
        btnClear.setOnClickListener(v -> clearSearch());
    }
    
    /**
     * 添加用户
     */
    private void addUser() {
        String name = etName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String ageStr = etAge.getText().toString().trim();
        
        if (TextUtils.isEmpty(name)) {
            etName.setError("请输入姓名");
            return;
        }
        
        if (TextUtils.isEmpty(email)) {
            etEmail.setError("请输入邮箱");
            return;
        }
        
        if (TextUtils.isEmpty(ageStr)) {
            etAge.setError("请输入年龄");
            return;
        }
        
        try {
            int age = Integer.parseInt(ageStr);
            if (age <= 0 || age > 150) {
                etAge.setError("请输入有效的年龄(1-150)");
                return;
            }
            
            User user = new User(name, email, age);
            userViewModel.insert(user);
            
            // 清空表单
            clearForm();
            
        } catch (NumberFormatException e) {
            etAge.setError("请输入有效的数字");
        }
    }
    
    /**
     * 更新用户
     */
    private void updateUser() {
        if (selectedUser == null) {
            Toast.makeText(this, "请先选择要更新的用户", Toast.LENGTH_SHORT).show();
            return;
        }
        
        String name = etName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String ageStr = etAge.getText().toString().trim();
        
        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(email) || TextUtils.isEmpty(ageStr)) {
            Toast.makeText(this, "请填写完整信息", Toast.LENGTH_SHORT).show();
            return;
        }
        
        try {
            int age = Integer.parseInt(ageStr);
            if (age <= 0 || age > 150) {
                etAge.setError("请输入有效的年龄(1-150)");
                return;
            }
            
            // 更新选中用户的信息
            selectedUser.setName(name);
            selectedUser.setEmail(email);
            selectedUser.setAge(age);
            
            userViewModel.update(selectedUser);
            
            // 清空表单和选中状态
            clearForm();
            clearSelection();
            
        } catch (NumberFormatException e) {
            etAge.setError("请输入有效的数字");
        }
    }
    
    /**
     * 删除用户
     */
    private void deleteUser() {
        if (selectedUser == null) {
            Toast.makeText(this, "请先选择要删除的用户", Toast.LENGTH_SHORT).show();
            return;
        }
        
        new AlertDialog.Builder(this)
                .setTitle("确认删除")
                .setMessage("确定要删除用户 \"" + selectedUser.getName() + "\" 吗？")
                .setPositiveButton("删除", (dialog, which) -> {
                    userViewModel.delete(selectedUser);
                    clearForm();
                    clearSelection();
                })
                .setNegativeButton("取消", null)
                .show();
    }
    
    /**
     * 删除所有用户
     */
    private void deleteAllUsers() {
        new AlertDialog.Builder(this)
                .setTitle("确认删除")
                .setMessage("确定要删除所有用户吗？此操作不可恢复！")
                .setPositiveButton("删除", (dialog, which) -> {
                    userViewModel.deleteAllUsers();
                    clearForm();
                    clearSelection();
                })
                .setNegativeButton("取消", null)
                .show();
    }
    
    /**
     * 搜索用户
     */
    private void searchUsers() {
        String searchQuery = etSearch.getText().toString().trim();
        if (TextUtils.isEmpty(searchQuery)) {
            Toast.makeText(this, "请输入搜索关键词", Toast.LENGTH_SHORT).show();
            return;
        }
        
        // 根据姓名搜索用户
        userViewModel.searchUsersByName(searchQuery);
    }
    
    /**
     * 清除搜索
     */
    private void clearSearch() {
        etSearch.setText("");
        userViewModel.clearSearchResults();
        // 重新显示所有用户
        userViewModel.getAllUsers().observe(this, users -> {
            if (users != null) {
                userAdapter.updateUsers(users);
            }
        });
    }
    
    /**
     * 清空表单
     */
    private void clearForm() {
        etName.setText("");
        etEmail.setText("");
        etAge.setText("");
        etName.clearFocus();
        etEmail.clearFocus();
        etAge.clearFocus();
    }
    
    /**
     * 清除选中状态
     */
    private void clearSelection() {
        selectedUser = null;
        btnUpdate.setEnabled(false);
        btnDelete.setEnabled(false);
        userViewModel.clearSelectedUser();
    }
    
    /**
     * 批量添加示例数据
     */
    private void addSampleData() {
        List<User> sampleUsers = new ArrayList<>();
        sampleUsers.add(new User("赵六", "zhaoliu@example.com", 32));
        sampleUsers.add(new User("孙七", "sunqi@example.com", 27));
        sampleUsers.add(new User("周八", "zhouba@example.com", 35));
        sampleUsers.add(new User("吴九", "wujiu@example.com", 29));
        sampleUsers.add(new User("郑十", "zhengshi@example.com", 31));
        
        userViewModel.insertUsers(sampleUsers);
    }
    
    @Override
    protected void onDestroy() {
        super.onDestroy();
        // 清理资源
        userViewModel.clearOperationStatus();
        userViewModel.clearSearchResults();
        userViewModel.clearSelectedUser();
    }
}