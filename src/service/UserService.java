package service;

import entity.User;
import mapper.UserMapper;

public class UserService {

    private final UserMapper mapper = new UserMapper();

    public boolean register(String username, String password, String role) {
        if (username == null || username.trim().isEmpty()) {
            System.out.println("注册失败：用户名不能为空！");
            return false;
        }

        if (password == null || password.length() < 6) {
            System.out.println("注册失败：密码长度不能少于6位！");
            return false;
        }

        if (role == null || role.trim().isEmpty()) {
            role = "student";
        }

        return mapper.register(username.trim(), password, role.trim());
    }

    public User login(String username, String password) {
        if (username == null || password == null) {
            System.out.println("登录失败：用户名和密码不能为空！");
            return null;
        }

        return mapper.login(username.trim(), password);
    }
}

