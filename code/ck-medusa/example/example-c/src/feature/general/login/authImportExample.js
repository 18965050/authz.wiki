import initAuth from '@xyz/auth';

/**
 * 认证参数
 * @type {{}}
 */
/*
const authOptions = { // Server config
  ssoServer: true,
  loginUrl: '/api/auth/login',
  logoutUrl: '/api/auth/logout',
  getUserInfoUrl: '/api/auth/getUserInfo', // server
};
*/
const authOptions = { // client config
  ssoServer: false,
  loginUrl: '/api/auth/login',
  logoutUrl: '/api/auth/logout',
  getUserInfoUrl: '/api/auth/__ajaxGetUserInfo', // client
};

/**
 * 通过插件提供的 initAuth 方法生成各种认证相关配置
 */
const authThings = initAuth(authOptions);

export default authThings;
