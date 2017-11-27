import API from '../common/apiutils';

export const getModules = API.createFetchJson({
  url: '/perm/perm/list',
  method: API.METHODS.GET,
});

export const getRoles = API.createFetchJson({
  url: '/perm/role/list',
  method: API.METHODS.GET,
});
