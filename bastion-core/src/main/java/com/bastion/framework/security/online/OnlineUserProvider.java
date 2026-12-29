package com.bastion.framework.security.online;

import java.util.List;
import com.bastion.system.domain.SysUserOnline;

/**
 * 在线用户查询与强退抽象（单机 / Redis 集群双实现）
 *
 * @author itorac
 */
public interface OnlineUserProvider
{
    List<SysUserOnline> list(SysUserOnline filter);

    SysUserOnline get(String sessionId);

    void forceLogout(String sessionId);
}
