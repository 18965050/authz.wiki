import API from '../common/apiutils';

export const getRoleList = API.createFetchJson({
  url: '/role/role/pageList',
  method: API.METHODS.GET,
});

export const validateRole = API.createFetchJson({
  url: '/role/role/validate',
  method: API.METHODS.GET,
});

export const enableRole = API.createFetchJson({
  url: '/role/role/enable',
  method: API.METHODS.POST,
});

export const disableRole = API.createFetchJson({
  url: '/role/role/disable',
  method: API.METHODS.POST,
});

export const addRole = API.createBiJsonFetch({
  url: '/role/role/add',
  method: API.METHODS.POST,
});

export const updateRole = API.createBiJsonFetch({
  url: '/role/role/update',
  method: API.METHODS.POST,
});

export const getOrgnzList = API.createFetchJson({
  url: '/role/validOrgansCascade/get',
  method: API.METHODS.GET,
});

export const getRoleUsers = API.createFetchJson({
  url: `/role/roleUsers/get`,
  method: API.METHODS.GET,
});

export const roleRelateUsers = API.createBiJsonFetch({
  url: `/role/roleUser/relate`,
  method: API.METHODS.POST,
});

export const getPermswWithModulesList = API.createFetchJson({
  url: '/role/validModulesCascade/get',
  method: API.METHODS.GET,
});

export const getRolePerms = API.createFetchJson({
  url: `/role/rolePerms/get`,
  method: API.METHODS.GET,
});

export const rolePermsRelate = API.createBiJsonFetch({
  url: `/role/rolePerm/relate`,
  method: API.METHODS.POST,
});

export const batchRolePermRelate = API.createBiJsonFetch({
  url: `/role/rolePerm/batchRelate`,
  method: API.METHODS.POST,
});

