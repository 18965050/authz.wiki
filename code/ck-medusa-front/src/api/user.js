import API from '../common/apiutils';

export const getUserList = API.createFetchJson({
  url: '/user/user/pageList',
  method: API.METHODS.GET,
});

export const getSelectedRoleList = API.createFetchJson({
  url: '/user/role/list',
  method: API.METHODS.GET,
});

export const getPermTree = API.createFetchJson({
  url: '/user/perm/tree',
  method: API.METHODS.GET,
});

export const setUserStatus = API.createBiJsonFetch({
  url: '/user/status',
  method: API.METHODS.PUT,
});

export const saveUser = API.createBiJsonFetch({
  url: '/user/save',
  method: API.METHODS.POST,
});

export const bindRoles = API.createBiJsonFetch({
  url: '/user/bindRoles',
  method: API.METHODS.PUT,
});
