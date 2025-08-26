package com.example.roomdemo.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.roomdemo.R;
import com.example.roomdemo.entity.User;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * User RecyclerView适配器
 */
public class UserAdapter extends RecyclerView.Adapter<UserAdapter.UserViewHolder> {
    
    private List<User> users;
    private OnUserClickListener onUserClickListener;
    private SimpleDateFormat dateFormat;
    
    /**
     * 构造函数
     * @param users 用户列表
     */
    public UserAdapter(List<User> users) {
        this.users = users;
        this.dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault());
    }
    
    /**
     * 用户点击监听器接口
     */
    public interface OnUserClickListener {
        void onUserClick(User user);
    }
    
    /**
     * 设置用户点击监听器
     * @param listener 监听器
     */
    public void setOnUserClickListener(OnUserClickListener listener) {
        this.onUserClickListener = listener;
    }
    
    @NonNull
    @Override
    public UserViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_user, parent, false);
        return new UserViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull UserViewHolder holder, int position) {
        User user = users.get(position);
        holder.bind(user);
        
        // 设置点击事件
        holder.itemView.setOnClickListener(v -> {
            if (onUserClickListener != null) {
                onUserClickListener.onUserClick(user);
            }
        });
    }
    
    @Override
    public int getItemCount() {
        return users != null ? users.size() : 0;
    }
    
    /**
     * 更新用户列表
     * @param newUsers 新的用户列表
     */
    public void updateUsers(List<User> newUsers) {
        this.users = newUsers;
        notifyDataSetChanged();
    }
    
    /**
     * ViewHolder类
     */
    class UserViewHolder extends RecyclerView.ViewHolder {
        
        private TextView tvName, tvEmail, tvAge, tvId, tvCreatedAt;
        
        public UserViewHolder(@NonNull View itemView) {
            super(itemView);
            tvId = itemView.findViewById(R.id.tv_user_id);
            tvName = itemView.findViewById(R.id.tv_user_name);
            tvEmail = itemView.findViewById(R.id.tv_user_email);
            tvAge = itemView.findViewById(R.id.tv_user_age);
            tvCreatedAt = itemView.findViewById(R.id.tv_created_at);
        }
        
        /**
         * 绑定用户数据
         * @param user 用户对象
         */
        public void bind(User user) {
            tvId.setText("ID: " + user.getId());
            tvName.setText(user.getName());
            tvEmail.setText(user.getEmail());
            tvAge.setText("年龄: " + user.getAge());
            
            // 格式化创建时间
            String createdTime = dateFormat.format(new Date(user.getCreatedAt()));
            tvCreatedAt.setText("创建时间: " + createdTime);
        }
    }
}