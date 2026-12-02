package cn.campusjob.service.impl;

import cn.campusjob.common.Dto.*;
import cn.campusjob.exception.ApiException;
import cn.campusjob.mapper.CampusUserMapper;
import cn.campusjob.model.CampusUser;
import cn.campusjob.service.AccountService;
import cn.campusjob.util.JwtTokens;
import cn.campusjob.util.PasswordHasher;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class AccountServiceImpl implements AccountService {
    private final CampusUserMapper users;
    private final JwtTokens tokens;
    private final String fallbackHash = PasswordHasher.hash(java.util.UUID.randomUUID().toString());

    public AccountServiceImpl(CampusUserMapper users, JwtTokens tokens) {
        this.users = users;
        this.tokens = tokens;
    }

    @Override
    public Account register(Registration input) {
        var user = new CampusUser();
        user.setUsername(input.username());
        user.setRole(input.role());
        user.setPasswordHash(PasswordHasher.hash(input.password()));
        try {
            users.insert(user);
        } catch (DuplicateKeyException ex) {
            throw new ApiException(HttpStatus.CONFLICT, "用户名已被使用");
        }
        return new Account(user.getUsername(), user.getRole());
    }

    @Override
    public Session login(Login input) {
        var user = users.selectOne(Wrappers.<CampusUser>lambdaQuery().eq(CampusUser::getUsername, input.username()));
        boolean matches = PasswordHasher.matches(input.password(), user == null ? fallbackHash : user.getPasswordHash());
        if (user == null || !matches) throw new ApiException(HttpStatus.UNAUTHORIZED, "用户名或密码错误");
        return new Session(tokens.sign(new Principal(user.getId(), user.getRole())),
            new Account(user.getUsername(), user.getRole()));
    }
}
