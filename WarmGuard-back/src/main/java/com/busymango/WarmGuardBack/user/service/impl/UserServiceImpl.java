package com.busymango.WarmGuardBack.user.service.impl;

import cn.hutool.jwt.JWT;
import cn.hutool.jwt.JWTHeader;
import cn.hutool.jwt.JWTUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.busymango.WarmGuardBack.core.common.ErrorCode;
import com.busymango.WarmGuardBack.core.exception.BusinessException;
import com.busymango.WarmGuardBack.core.exception.ThrowUtils;
import com.busymango.WarmGuardBack.user.mapper.UserMapper;
import com.busymango.WarmGuardBack.user.model.dto.UserAddRequest;
import com.busymango.WarmGuardBack.user.model.entity.User;
import com.busymango.WarmGuardBack.user.model.enums.UserRoleEnum;
import com.busymango.WarmGuardBack.user.model.vo.LoginUserVO;
import com.busymango.WarmGuardBack.user.model.vo.UserVO;
import com.busymango.WarmGuardBack.user.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.DigestUtils;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;

import static com.busymango.WarmGuardBack.user.constant.UserConstant.USER_LOGIN_STATE;

/**
 * 用户服务实现
 *
 * @author caoyanghalo@qq.com
 */
@Service
@Slf4j
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    @Resource
    private UserMapper userMapper;

    /**
     * 盐值，混淆密码
     */
    public static final String SALT = "bcMango";

    @Override
    public long userRegister(String userAccount, String userPassword, String confirmPassword) {
        // 1. 校验
        if (StringUtils.isAnyBlank(userAccount, userPassword, confirmPassword)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "参数为空");
        }
        if (userAccount.length() < 6) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "用户账号过短");
        }
        if (userPassword.length() < 8 || confirmPassword.length() < 8) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "用户密码过短");
        }
        // 密码和校验密码相同
        if (!userPassword.equals(confirmPassword)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "两次输入的密码不一致");
        }
        synchronized (userAccount.intern()) {
            // 账户不能重复
            QueryWrapper<User> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("user_account", userAccount);
            long count = this.baseMapper.selectCount(queryWrapper);
            if (count > 0) {
                throw new BusinessException(ErrorCode.PARAMS_ERROR, "账号重复");
            }
            // 2. 加密
            String encryptPassword = DigestUtils.md5DigestAsHex((SALT + userPassword).getBytes());
            // 3. 插入数据
            User user = new User();
            user.setUserName("用户" + userAccount);
            user.setUserAccount(userAccount);
            user.setUserPassword(encryptPassword);
            user.setRole("user");

            boolean saveResult = this.save(user);
            if (!saveResult) {
                throw new BusinessException(ErrorCode.SYSTEM_ERROR, "注册失败，数据库错误");
            }
            return user.getId();
        }
    }

    @Override
    public User userLogin(String userAccount, String userPassword, HttpServletRequest request) {
        // 1. 校验
        if (StringUtils.isAnyBlank(userAccount, userPassword)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "参数为空");
        }
        if (userPassword.length() < 8) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "密码错误");
        }
        // 2. 加密
        String encryptPassword = DigestUtils.md5DigestAsHex((SALT + userPassword).getBytes());
        // 查询用户是否存在
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getUserAccount, userAccount);
        queryWrapper.eq(User::getUserPassword, encryptPassword);

        User user = this.baseMapper.selectOne(queryWrapper);
        // 用户不存在
        if (user == null) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "用户不存在或密码错误");
        }

        // 3. 记录用户的登录态(生成jwt)
        Map<String, Object> map = new HashMap<String, Object>() {
            private static final long serialVersionUID = 1L;

            {
                put("userAccount", userAccount);
                put("expireTime", System.currentTimeMillis() + 1000 * 60 * 60 * 24 * 15);
            }
        };

        user.setJwt(JWTUtil.createToken(map, "xlxlxlxlxlxlxlxlxlxlxlxlxlxlxlxlxlxl".getBytes()));
        return user;
    }

    /**
     * 获取当前登录用户
     *
     * @param request
     * @return
     */
    @Override
    public User getLoginUser(HttpServletRequest request) {
        // 先判断是否已登录
        String token = request.getHeader("Authorization").split(" ")[1];
        try {
            // 验证token的有效性
            JWTUtil.verify(token, SALT.getBytes());
        } catch (Exception e) {
            // 如果验证失败，可以在这里处理，例如返回null或者抛出一个自定义异常
            System.out.println("Token验证失败: " + e.getMessage());
            return null;
        }

        JWT jwt = JWTUtil.parseToken(token);
        jwt.getHeader(JWTHeader.TYPE);
        String userAccount = (String) jwt.getPayload("userAccount");

        if (userAccount == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN_ERROR);
        }
        User currentUser;
        currentUser = userMapper.selectUserByAccount(userAccount);
        if (currentUser == null) {
            throw new BusinessException(ErrorCode.NOT_LOGIN_ERROR);
        }
        return currentUser;
    }

    /**
     * 获取当前登录用户（允许未登录）
     *
     * @param request
     * @return
     */
    @Override
    public User getLoginUserPermitNull(HttpServletRequest request) {
        // 先判断是否已登录
        Object userObj = request.getSession().getAttribute(USER_LOGIN_STATE);
        User currentUser = (User) userObj;
        if (currentUser == null || currentUser.getId() == null) {
            return null;
        }
        // 从数据库查询（追求性能的话可以注释，直接走缓存）
        long userId = currentUser.getId();
        return this.getById(userId);
    }

    /**
     * 是否为管理员
     *
     * @param request
     * @return
     */
    @Override
    public boolean isAdmin(HttpServletRequest request) {
        // 仅管理员可查询
        Object userObj = request.getSession().getAttribute(USER_LOGIN_STATE);
        User user = (User) userObj;
        return isAdmin(user);
    }

    @Override
    public boolean isAdmin(User user) {
        return user != null && UserRoleEnum.ADMIN.getValue().equals(user.getRole());
    }

    /**
     * 用户注销
     *
     * @param request
     */
    @Override
    public boolean userLogout(HttpServletRequest request) {
        if (request.getSession().getAttribute(USER_LOGIN_STATE) == null) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "未登录");
        }
        // 移除登录态
        request.getSession().removeAttribute(USER_LOGIN_STATE);
        return true;
    }

    @Override
    public LoginUserVO getLoginUserVO(User user) {
        if (user == null) {
            return null;
        }
        LoginUserVO loginUserVO = new LoginUserVO();
        BeanUtils.copyProperties(user, loginUserVO);

        return loginUserVO;
    }

    @Override
    public UserVO getUserVO(User user) {
        if (user == null) {
            return null;
        }
        UserVO userVO = new UserVO();
        BeanUtils.copyProperties(user, userVO);
        return userVO;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long addUser(UserAddRequest req) {
        // 1. 账号不能重复
        LambdaQueryWrapper<User> wrapper = Wrappers.lambdaQuery(User.class)
                .eq(User::getUserAccount, req.getUserAccount());
        if (baseMapper.selectCount(wrapper) > 0) {
            throw new BusinessException(ErrorCode.OPERATION_ERROR, "账号已存在");
        }

        // 2. 拷贝字段
        User user = new User();
        BeanUtils.copyProperties(req, user);

        // 3. 密码加密
        String encryptPwd = DigestUtils.md5DigestAsHex((SALT + req.getUserPassword()).getBytes());
        user.setUserPassword(encryptPwd);

        user.setUserName(req.getUserAccount());
        // 4. 入库
        boolean ok = this.save(user);
        ThrowUtils.throwIf(!ok, ErrorCode.OPERATION_ERROR, "创建失败");

        // 5. 返回主键
        return user.getId();
    }
}
