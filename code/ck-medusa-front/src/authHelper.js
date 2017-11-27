/*
 * 认证配置集成
 */
import initAuth from '@xyz/auth';

/**
 * 认证参数
 * @type {{}}
 */
const authOptions = { // Server config
  userInfoWebSocket: 'ws://auth.xyz.cn/api/auth/user',
  ssoServer: true,
  loginUrl: '/api/auth/login',
  logoutUrl: '/api/auth/logout',
  getUserInfoUrl: '/api/auth/getUserInfo', // server
  frontLoginPath: '/auth/login'
};

/**
 * 通过插件提供的 initAuth 方法生成各种认证相关配置
 */
export default initAuth(authOptions);
